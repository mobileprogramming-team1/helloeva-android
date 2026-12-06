package com.helloeva.app

import android.app.Application
import android.content.Context
import com.helloeva.app.data.local.TokenManager
import com.helloeva.app.data.remote.AuthInterceptor
import com.helloeva.app.data.remote.HelloEvaApiService
import com.helloeva.app.data.repository.AuthRepository
import com.helloeva.app.data.repository.ConversationRepository
import com.helloeva.app.data.repository.FakeAuthRepository
import com.helloeva.app.data.repository.FakeConversationRepository
import com.helloeva.app.data.repository.RemoteAuthRepository
import com.helloeva.app.data.repository.RemoteConversationRepository
import com.kakao.sdk.common.KakaoSdk
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Manual dependency injection: one place that builds the app's objects. */
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)

    // Deployed backend Base URL
    var baseUrl: String = "https://8-230-12-129.sslip.io/"

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // Grading an answer (speech-to-text + feedback) and creating a conversation (15 questions
            // with audio) can take well over OkHttp's 10 s default; giving up early made the app show
            // "전송 실패" for answers the server had saved.
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    val apiService: HelloEvaApiService? by lazy {
        if (baseUrl.isNotBlank()) {
            val json = Json { ignoreUnknownKeys = true }
            Retrofit.Builder()
                .baseUrl(baseUrl.ensureTrailingSlash())
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(HelloEvaApiService::class.java)
        } else {
            null
        }
    }

    val authRepository: AuthRepository by lazy {
        apiService?.let { RemoteAuthRepository(it, tokenManager) }
            ?: FakeAuthRepository(tokenManager)
    }

    val conversationRepository: ConversationRepository by lazy {
        apiService?.let { RemoteConversationRepository(it) }
            ?: FakeConversationRepository()
    }
}

private fun String.ensureTrailingSlash(): String {
    return if (endsWith("/")) this else "$this/"
}

class HelloEvaApp : Application() {
    lateinit var container: AppContainer
        private set

    companion object {
        const val TEST_JWT_TOKEN = "eyJhbGciOiAiSFM1MTIifQ.eyJzdWIiOiAiMiIsICJpYXQiOiAxNzk1Nzc1NTk0LCAiZXhwIjogMTc5ODM2NzU5NH0.sDM-ipmndactzYOwxdEj91qbayfY_Woa4I_TjiFJOBR4Uc7L2ne-229l0Qu_c6e4QDTb6y2au9g0Pn2jVkGfPQ"
    }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Initialize Kakao SDK (Make sure kakao_native_app_key is defined in strings.xml)
        val kakaoAppKey = runCatching {
            resources.getString(resources.getIdentifier("kakao_native_app_key", "string", packageName))
        }.getOrNull() ?: ""

        if (kakaoAppKey.isNotBlank()) {
            KakaoSdk.init(this, kakaoAppKey)
        }
    }
}
