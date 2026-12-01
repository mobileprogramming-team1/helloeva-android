package com.helloeva.app.data.model

import kotlinx.serialization.Serializable
import java.io.IOException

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
) : IOException(message) // OkHttp only passes IOExceptions from an interceptor back to the caller; anything else crashes the app
