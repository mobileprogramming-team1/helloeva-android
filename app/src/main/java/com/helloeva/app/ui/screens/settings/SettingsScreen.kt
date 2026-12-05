package com.helloeva.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.helloeva.app.ui.components.EvaIcons
import com.helloeva.app.ui.components.EvaTopBar
import com.helloeva.app.ui.theme.EvaColors
import com.helloeva.app.ui.theme.HelloEvaTheme

/** Settings (Figma: 설정). */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenInfo: (InfoPage) -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val afterSignOut: (String?) -> Unit = { message ->
        if (message != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        onSignedOut()
    }

    SettingsContent(
        state = state,
        onBack = onBack,
        onOpenInfo = onOpenInfo,
        onRetryProfile = viewModel::loadProfile,
        onLogout = { viewModel.logout(afterSignOut) },
        onWithdraw = viewModel::openWithdrawDialog,
    )

    if (state.showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissWithdrawDialog,
            title = { Text("정말 탈퇴할까요?") },
            text = { Text("탈퇴하면 지금까지의 대화와 피드백이 모두 삭제되고 되돌릴 수 없어요.") },
            confirmButton = {
                TextButton(onClick = { viewModel.withdraw(afterSignOut) }) {
                    Text("탈퇴하기", color = EvaColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissWithdrawDialog) { Text("취소") }
            },
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenInfo: (InfoPage) -> Unit,
    onRetryProfile: () -> Unit,
    onLogout: () -> Unit,
    onWithdraw: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EvaTopBar(onBack = onBack)
            Text("설정", style = MaterialTheme.typography.headlineLarge)
        }

        Row(
            Modifier.fillMaxWidth().background(EvaColors.BlueSoft, RoundedCornerShape(20.dp)).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(56.dp).background(EvaColors.Blue, CircleShape), contentAlignment = Alignment.Center) {
                Icon(EvaIcons.Person, contentDescription = null, tint = EvaColors.White, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    state.profile?.nickname ?: if (state.profileFailed) "정보를 불러오지 못했어요" else "불러오는 중…",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "${providerLabel(state.profile?.provider)} 계정으로 로그인 중",
                    style = MaterialTheme.typography.bodySmall,
                    color = EvaColors.Gray700,
                )
            }
            if (state.profileFailed) {
                TextButton(onClick = onRetryProfile) { Text("다시 시도") }
            }
        }

        SettingsGroup("정보") {
            SettingsRow(InfoPage.NOTICE.title, onClick = { onOpenInfo(InfoPage.NOTICE) })
            SettingsRow(InfoPage.TERMS.title, onClick = { onOpenInfo(InfoPage.TERMS) })
            SettingsRow(InfoPage.PRIVACY.title, onClick = { onOpenInfo(InfoPage.PRIVACY) })
            SettingsRow("앱 버전", trailingText = "1.0.0", showDivider = false)
        }
        SettingsGroup("계정") {
            SettingsRow("로그아웃", onClick = onLogout.takeUnless { state.busy })
            SettingsRow(
                "회원탈퇴",
                onClick = onWithdraw.takeUnless { state.busy },
                textColor = EvaColors.Danger,
                showDivider = false,
            )
        }
    }
}

private fun providerLabel(provider: String?): String = when (provider?.uppercase()) {
    null, "KAKAO" -> "카카오"
    "GOOGLE" -> "Google"
    else -> provider
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelMedium, color = EvaColors.Gray500)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(EvaColors.Gray50)) { content() }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    onClick: (() -> Unit)? = null,
    trailingText: String? = null,
    textColor: Color = EvaColors.Ink,
    showDivider: Boolean = true,
) {
    Surface(onClick = { onClick?.invoke() }, enabled = onClick != null, color = Color.Transparent) {
        Column {
            Row(
                Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = textColor)
                if (trailingText != null) {
                    Text(trailingText, style = MaterialTheme.typography.bodyMedium, color = EvaColors.Gray500)
                } else {
                    Icon(EvaIcons.ChevronRight, contentDescription = null, tint = EvaColors.Gray400)
                }
            }
            if (showDivider) HorizontalDivider(color = EvaColors.Gray200)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsPreview() {
    HelloEvaTheme {
        SettingsContent(
            state = SettingsUiState(profile = com.helloeva.app.data.model.UserProfile(1L, "에바", "KAKAO")),
            onBack = {}, onOpenInfo = {}, onRetryProfile = {}, onLogout = {}, onWithdraw = {},
        )
    }
}
