package com.helloeva.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ReplayResult(
    val questionNumber: Int,
    val replayRemaining: Int,
    val questionAudioUrl: String,
)

@Serializable
data class ConversationDetail(
    val id: Long,
    val round: Int,
    val targetGrade: Grade,
    val status: ConversationStatus,
    val totalQuestionCount: Int = 15,
    val currentQuestionNumber: Int?,
    val overallEstimatedGrade: Grade? = null,
    val createdAt: String,
    val questions: List<QuestionDetail>,
)

@Serializable
data class QuestionDetail(
    val questionNumber: Int,
    val questionAudioUrl: String?,
    val questionAudioDurationSeconds: Int = 0,
    val questionText: String? = null,
    val replayRemaining: Int = 1,
    val answer: AnswerDetail? = null,
    val feedback: AnswerFeedback? = null,
)

@Serializable
data class AnswerDetail(
    val transcript: String,
    val audioUrl: String?,
    val durationSeconds: Int,
    val answeredAt: String,
)
