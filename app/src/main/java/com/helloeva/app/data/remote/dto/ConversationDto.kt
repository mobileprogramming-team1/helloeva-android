package com.helloeva.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class BackgroundSurveyDto(
    val job: String? = null,
    val student: String? = null,
    val recentCourse: String? = null,
    val residence: String? = null,
    val leisures: List<String> = emptyList(),
    val hobbies: List<String> = emptyList(),
    val sports: List<String> = emptyList(),
    val travels: List<String> = emptyList(),
)

@Serializable
data class CreateConversationRequest(
    val targetGrade: String,
    val backgroundSurvey: BackgroundSurveyDto,
)

@Serializable
data class CreateConversationResponse(
    val conversationId: Long,
)

@Serializable
data class ConversationSummaryDto(
    val conversationId: Long,
    val round: Int,
    val targetGrade: String,
    val status: String,
    val overallEstimatedGrade: String? = null,
    val createdAt: String,
)

@Serializable
data class ConversationsListResponse(
    val totalCount: Int = 0,
    val items: List<ConversationSummaryDto> = emptyList(),
)

@Serializable
data class AnswerDto(
    val transcript: String,
    val audioUrl: String? = null,
    val durationSeconds: Int = 0,
    val answeredAt: String = "",
)

@Serializable
data class AnswerFeedbackDto(
    val estimatedGrade: String,
    val targetGrade: String,
    val improvementTips: List<String> = emptyList(),
    val recommendedScript: String = "",
    val keyExpressions: List<String> = emptyList(),
)

@Serializable
data class QuestionDetailDto(
    val questionNumber: Int,
    val questionAudioUrl: String? = null,
    val questionAudioDurationSeconds: Int = 0,
    val questionText: String? = null,
    val replayRemaining: Int = 1,
    val answer: AnswerDto? = null,
    val feedback: AnswerFeedbackDto? = null,
)

@Serializable
data class ConversationDetailResponse(
    val conversationId: Long,
    val round: Int,
    val targetGrade: String,
    val status: String,
    val totalQuestionCount: Int = 15,
    val currentQuestionNumber: Int? = null,
    val overallEstimatedGrade: String? = null,
    val createdAt: String,
    val questions: List<QuestionDetailDto> = emptyList(),
)

@Serializable
data class ReplayResponse(
    val questionNumber: Int,
    val replayRemaining: Int,
    val questionAudioUrl: String,
)

@Serializable
data class SubmitAnswerResponse(
    val questionNumber: Int,
    val questionText: String,
    val answer: AnswerDto,
    val feedback: AnswerFeedbackDto,
    val currentQuestionNumber: Int? = null,
)

@Serializable
data class AreaScoresDto(
    val fluency: Int = 0,
    val vocabulary: Int = 0,
    val grammar: Int = 0,
    val organization: Int = 0,
)

@Serializable
data class OverallFeedbackResponse(
    val conversationId: Long,
    val totalQuestionCount: Int = 15,
    val overallEstimatedGrade: String,
    val targetGrade: String,
    val areaScores: AreaScoresDto,
    val strengths: List<String> = emptyList(),
    val weaknesses: List<String> = emptyList(),
    val recommendedStudies: List<String> = emptyList(),
    val frequentExpressions: List<String> = emptyList(),
    val closingMessage: String = "",
)
