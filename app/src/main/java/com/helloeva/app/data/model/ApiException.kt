package com.helloeva.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FieldError(
    val field: String,
    val message: String,
)

class ApiException(
    val status: Int,
    val code: String?,
    override val message: String,
    val errors: List<FieldError>? = null,
) : Exception(message)
