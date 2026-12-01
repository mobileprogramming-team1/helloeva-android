package com.helloeva.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FieldErrorDto(
    val field: String,
    val message: String,
)

@Serializable
data class ServerErrorResponse(
    val status: Int,
    val code: String? = null,
    val message: String,
    val errors: List<FieldErrorDto>? = null,
)
