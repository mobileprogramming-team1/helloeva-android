package com.helloeva.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.helloeva.app.ui.components.EvaTopBar
import com.helloeva.app.ui.theme.EvaColors
import com.helloeva.app.ui.theme.HelloEvaTheme

/** A heading and its paragraph on an info page. */
data class InfoSection(val heading: String, val body: String)

/** Text pages opened from Settings: 공지사항, 이용약관, 개인정보 처리방침. */
enum class InfoPage(val title: String, val sections: List<InfoSection>) {
    NOTICE(
        "공지사항",
        listOf(
            InfoSection(
                "Hello Eva 1.0.0 출시",
                "AI 면접관 Eva와 OPIc 모의고사를 연습해 보세요. 목표 등급과 배경 설문을 고르면 " +
                    "15문항으로 된 모의고사가 만들어지고, 답변마다 피드백과 마지막에 종합 피드백을 받을 수 있어요.",
            ),
            InfoSection(
                "이용 안내",
                "답변은 문항당 최대 2분까지 녹음되고, 질문 다시 듣기는 서버에서 정한 횟수만큼 가능해요. " +
                    "진행 중인 대화는 홈에서 이어서 할 수 있어요.",
            ),
        ),
    ),
    TERMS(
        "이용약관",
        listOf(
            InfoSection(
                "제1조 (목적)",
                "이 약관은 Hello Eva(이하 \"서비스\")를 이용할 때 서비스와 이용자 사이의 권리, 의무와 책임을 정합니다.",
            ),
            InfoSection(
                "제2조 (서비스 내용)",
                "서비스는 OPIc 형식의 영어 말하기 모의고사와 AI가 만든 답변 피드백을 제공합니다. " +
                    "피드백과 예상 등급은 학습을 돕기 위한 참고 자료이며, 실제 OPIc 시험 결과를 보장하지 않습니다.",
            ),
            InfoSection(
                "제3조 (회원가입과 탈퇴)",
                "이용자는 카카오 계정으로 가입할 수 있고, 설정 화면에서 언제든지 탈퇴할 수 있습니다. " +
                    "탈퇴하면 대화 기록과 피드백이 삭제되며 복구할 수 없습니다.",
            ),
            InfoSection(
                "제4조 (이용자의 의무)",
                "이용자는 다른 사람의 계정을 사용하거나 서비스 운영을 방해하는 행위를 해서는 안 됩니다.",
            ),
            InfoSection(
                "제5조 (서비스 변경과 중단)",
                "서비스는 대학 수업 프로젝트로 운영되며, 점검이나 운영 사정에 따라 내용이 바뀌거나 중단될 수 있습니다.",
            ),
        ),
    ),
    PRIVACY(
        "개인정보 처리방침",
        listOf(
            InfoSection(
                "1. 수집하는 정보",
                "카카오 로그인 시 회원 식별 정보와 닉네임, 그리고 서비스 이용 중 만들어지는 답변 녹음, " +
                    "답변 텍스트, 피드백, 배경 설문 응답을 수집합니다.",
            ),
            InfoSection(
                "2. 이용 목적",
                "회원 식별과 로그인 유지, 모의고사 문항 생성, 답변 분석과 피드백 제공에만 사용합니다.",
            ),
            InfoSection(
                "3. 처리 위탁",
                "답변 음성의 텍스트 변환, 질문 음성 생성, 피드백 생성을 위해 녹음과 답변 내용이 " +
                    "OpenAI API로 전송됩니다.",
            ),
            InfoSection(
                "4. 보관 기간과 파기",
                "회원 정보와 대화 기록은 탈퇴할 때까지 보관하며, 탈퇴하면 지체 없이 삭제합니다.",
            ),
            InfoSection(
                "5. 이용자의 권리",
                "이용자는 언제든지 회원탈퇴로 개인정보 삭제를 요청할 수 있습니다.",
            ),
        ),
    ),
}

@Composable
fun InfoScreen(page: InfoPage, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
        EvaTopBar(onBack = onBack)
        Spacer(Modifier.height(8.dp))
        Text(page.title, style = MaterialTheme.typography.headlineLarge)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            page.sections.forEach { section ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(section.heading, style = MaterialTheme.typography.titleMedium)
                    Text(section.body, style = MaterialTheme.typography.bodyMedium, color = EvaColors.Gray700)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun InfoPreview() {
    HelloEvaTheme { InfoScreen(InfoPage.PRIVACY, onBack = {}) }
}
