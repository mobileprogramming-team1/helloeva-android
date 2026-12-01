package com.helloeva.app.data.remote

import com.helloeva.app.data.local.TokenManager
import com.helloeva.app.data.model.ApiException
import com.helloeva.app.data.model.FieldError
import com.helloeva.app.data.remote.dto.ServerErrorResponse
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager,
) : Interceptor {

    private val json = Json { ignoreUnknownKeys = true }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = runBlocking { tokenManager.getAccessToken() }
        val newRequest = if (!token.isNullOrEmpty() && originalRequest.header("Authorization") == null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(newRequest)

        if (!response.isSuccessful) {
            val responseCode = response.code

            if (responseCode == 401) {
                runBlocking { tokenManager.clearAccessToken() }
            }

            val errorBody = response.body?.string()
            if (!errorBody.isNullOrBlank()) {
                try {
                    val serverError = json.decodeFromString<ServerErrorResponse>(errorBody)
                    val fieldErrors = serverError.errors?.map {
                        FieldError(field = it.field, message = it.message)
                    }
                    throw ApiException(
                        status = serverError.status,
                        code = serverError.code,
                        message = serverError.message,
                        errors = fieldErrors,
                    )
                } catch (e: ApiException) {
                    throw e
                } catch (e: Exception) {
                    throw ApiException(
                        status = responseCode,
                        code = null,
                        message = response.message.ifBlank { "요청 처리 중 오류가 발생했습니다. (HTTP $responseCode)" },
                    )
                }
            } else {
                throw ApiException(
                    status = responseCode,
                    code = null,
                    message = "요청 처리 중 오류가 발생했습니다. (HTTP $responseCode)",
                )
            }
        }

        return response
    }
}

private fun String?.orEmpty(): String = this ?: ""
