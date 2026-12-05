package com.helloeva.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.helloeva.app.data.model.UserProfile
import com.helloeva.app.data.repository.AuthRepository
import com.helloeva.app.ui.appContainer
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val profile: UserProfile? = null,
    val profileFailed: Boolean = false,
    val showWithdrawDialog: Boolean = false,
    /** Logout or withdraw in progress: rows are disabled. */
    val busy: Boolean = false,
)

class SettingsViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(profileFailed = false) }
            runCatching { authRepository.getMe() }
                .onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }
                .onFailure { _uiState.update { it.copy(profileFailed = true) } }
        }
    }

    /**
     * The token is cleared even when the server call fails, so the user always ends up
     * logged out. [onDone] gets a message to show when the server call failed.
     */
    fun logout(onDone: (message: String?) -> Unit) = signOut(onDone, failureMessage = null) {
        authRepository.logout()
    }

    fun openWithdrawDialog() = _uiState.update { it.copy(showWithdrawDialog = true) }

    fun dismissWithdrawDialog() = _uiState.update { it.copy(showWithdrawDialog = false) }

    fun withdraw(onDone: (message: String?) -> Unit) {
        _uiState.update { it.copy(showWithdrawDialog = false) }
        signOut(onDone, failureMessage = "회원탈퇴에 실패했어요. 다시 로그인한 뒤 시도해 주세요.") {
            authRepository.withdraw()
        }
    }

    private fun signOut(onDone: (String?) -> Unit, failureMessage: String?, call: suspend () -> Unit) {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true) }
            val result = runCatching { call() }
            // Forget the Kakao session too, so the next login can pick another account.
            runCatching { UserApiClient.instance.logout { } }
            _uiState.update { it.copy(busy = false) }
            onDone(if (result.isFailure) failureMessage else null)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SettingsViewModel(appContainer().authRepository) }
        }
    }
}
