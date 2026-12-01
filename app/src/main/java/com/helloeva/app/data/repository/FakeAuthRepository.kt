package com.helloeva.app.data.repository

import com.helloeva.app.data.local.TokenManager
import com.helloeva.app.data.model.LoginResult
import com.helloeva.app.data.model.UserProfile

class FakeAuthRepository(
    private val tokenManager: TokenManager? = null,
) : AuthRepository {

    override suspend fun loginWithKakao(kakaoAccessToken: String): LoginResult {
        val fakeToken = "fake_jwt_token_for_testing"
        tokenManager?.saveAccessToken(fakeToken)
        return LoginResult(
            accessToken = fakeToken,
            isNewUser = false,
        )
    }

    override suspend fun getMe(): UserProfile {
        return UserProfile(
            userId = 1L,
            nickname = "테스터",
            provider = "KAKAO",
        )
    }

    override suspend fun logout() {
        tokenManager?.clearAccessToken()
    }

    override suspend fun withdraw() {
        tokenManager?.clearAccessToken()
    }

    override suspend fun isLoggedIn(): Boolean {
        return tokenManager?.getAccessToken() != null
    }
}
