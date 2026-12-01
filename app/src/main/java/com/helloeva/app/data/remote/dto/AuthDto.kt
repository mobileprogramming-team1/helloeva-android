package com.helloeva.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val kakaoAccessToken: String,
)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val isNewUser: Boolean,
)

@Serializable
data class UserMeResponse(
    val userId: Long,
    val nickname: String,
    val provider: String = "KAKAO",
)
