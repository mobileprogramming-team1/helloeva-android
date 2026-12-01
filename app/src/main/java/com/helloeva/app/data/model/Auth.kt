package com.helloeva.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResult(
    val accessToken: String,
    val isNewUser: Boolean,
)

@Serializable
data class UserProfile(
    val userId: Long,
    val nickname: String,
    val provider: String = "KAKAO",
)
