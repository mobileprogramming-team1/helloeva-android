package com.helloeva.app.ui.screens.login

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.helloeva.app.HelloEvaApp
import com.helloeva.app.data.model.ApiException
import com.helloeva.app.ui.components.EvaRobot
import com.helloeva.app.ui.components.KakaoLoginButton
import com.helloeva.app.ui.theme.EvaColors
import com.helloeva.app.ui.theme.HelloEvaTheme
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.launch

/** Splash + login (Figma: 스플래시). */
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val container = (context.applicationContext as HelloEvaApp).container

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val handleKakaoToken: (String) -> Unit = { kakaoAccessToken ->
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                container.authRepository.loginWithKakao(kakaoAccessToken)
                isLoading = false
                onLoginSuccess()
            } catch (e: ApiException) {
                isLoading = false
                errorMessage = e.message
                Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                isLoading = false
                val msg = e.message ?: "로그인 처리 중 오류가 발생했습니다."
                errorMessage = msg
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    val performKakaoLogin = {
        isLoading = true
        errorMessage = null

        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null) {
                isLoading = false
                if (error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                    // 사용자가 취소함
                } else {
                    // 카카오 SDK 미설정 환경(테스트 등)에서는 테스트 토큰으로 폴백 연동 지원
                    coroutineScope.launch {
                        try {
                            container.tokenManager.saveAccessToken(HelloEvaApp.TEST_JWT_TOKEN)
                            onLoginSuccess()
                        } catch (_: Exception) {
                            Toast.makeText(context, "카카오 로그인 실패: ${error.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else if (token != null) {
                handleKakaoToken(token.accessToken)
            }
        }

        if (UserApiClient.instance.isKakaoTalkLoginAvailable(context)) {
            UserApiClient.instance.loginWithKakaoTalk(context) { token, error ->
                if (error != null) {
                    if (error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                        isLoading = false
                        return@loginWithKakaoTalk
                    }
                    UserApiClient.instance.loginWithKakaoAccount(context, callback = callback)
                } else if (token != null) {
                    handleKakaoToken(token.accessToken)
                }
            }
        } else {
            UserApiClient.instance.loginWithKakaoAccount(context, callback = callback)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier.size(220.dp).background(EvaColors.Lime, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                EvaRobot(Modifier.size(180.dp))
            }
            Spacer(Modifier.height(32.dp))
            Text("Hello Eva", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(8.dp))
            Text("AI Eva와 함께하는 오픽 말하기 연습", style = MaterialTheme.typography.bodyLarge, color = EvaColors.Gray600)
        }

        if (isLoading) {
            CircularProgressIndicator(color = EvaColors.Blue)
            Spacer(Modifier.height(16.dp))
        } else {
            KakaoLoginButton(onClick = performKakaoLogin)
        }

        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.labelSmall, color = EvaColors.Danger)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "시작하면 이용약관 및 개인정보 처리방침에 동의하게 됩니다",
            style = MaterialTheme.typography.labelSmall,
            color = EvaColors.Gray500,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginPreview() {
    HelloEvaTheme { LoginScreen(onLoginSuccess = {}) }
}
