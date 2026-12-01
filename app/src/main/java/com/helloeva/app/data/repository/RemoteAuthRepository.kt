package com.helloeva.app.data.repository

import com.helloeva.app.data.local.TokenManager
import com.helloeva.app.data.model.LoginResult
import com.helloeva.app.data.model.UserProfile
import com.helloeva.app.data.remote.HelloEvaApiService
import com.helloeva.app.data.remote.dto.LoginRequest

class RemoteAuthRepository(
    private val apiService: HelloEvaApiService,
    private val tokenManager: TokenManager,
) : AuthRepository {

    override suspend fun loginWithKakao(kakaoAccessToken: String): LoginResult {
        val response = apiService.login(LoginRequest(kakaoAccessToken = kakaoAccessToken))
        tokenManager.saveAccessToken(response.accessToken)
        return LoginResult(
            accessToken = response.accessToken,
            isNewUser = response.isNewUser,
        )
    }

    override suspend fun getMe(): UserProfile {
        val response = apiService.getMe()
        return UserProfile(
            userId = response.userId,
            nickname = response.nickname,
            provider = response.provider,
        )
    }

    override suspend fun logout() {
        try {
            apiService.logout()
        } finally {
            tokenManager.clearAccessToken()
        }
    }

    override suspend fun withdraw() {
        try {
            apiService.withdraw()
        } finally {
            tokenManager.clearAccessToken()
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return !tokenManager.getAccessToken().isNullOrEmpty()
    }
}
