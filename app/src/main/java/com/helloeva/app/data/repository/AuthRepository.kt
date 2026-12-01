package com.helloeva.app.data.repository

import com.helloeva.app.data.model.LoginResult
import com.helloeva.app.data.model.UserProfile

interface AuthRepository {
    suspend fun loginWithKakao(kakaoAccessToken: String): LoginResult
    suspend fun getMe(): UserProfile
    suspend fun logout()
    suspend fun withdraw()
    suspend fun isLoggedIn(): Boolean
}
