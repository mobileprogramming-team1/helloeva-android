package com.helloeva.app.data.repository

import com.helloeva.app.data.model.AnswerDetail
import com.helloeva.app.data.model.ApiException
import com.helloeva.app.data.model.AnswerFeedback
import com.helloeva.app.data.model.AnswerResult
import com.helloeva.app.data.model.AreaScores
import com.helloeva.app.data.model.Conversation
import com.helloeva.app.data.model.ConversationDetail
import com.helloeva.app.data.model.ConversationHistory
import com.helloeva.app.data.model.ConversationStatus
import com.helloeva.app.data.model.FinalFeedback
import com.helloeva.app.data.model.Grade
import com.helloeva.app.data.model.QUESTIONS_PER_TEST
import com.helloeva.app.data.model.Question
import com.helloeva.app.data.model.QuestionDetail
import com.helloeva.app.data.model.ReplayResult
import com.helloeva.app.data.model.SurveyOption
import com.helloeva.app.data.model.SurveyStep
import com.helloeva.app.data.model.SurveySteps
import com.helloeva.app.data.model.Turn
import java.time.LocalDateTime
import java.time.OffsetDateTime
import com.helloeva.app.data.remote.HelloEvaApiService
import com.helloeva.app.data.remote.dto.AnswerFeedbackDto
import com.helloeva.app.data.remote.dto.BackgroundSurveyDto
import com.helloeva.app.data.remote.dto.ConversationDetailResponse
import com.helloeva.app.data.remote.dto.ConversationSummaryDto
import com.helloeva.app.data.remote.dto.CreateConversationRequest
import com.helloeva.app.data.remote.dto.OverallFeedbackResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import kotlinx.coroutines.CancellationException
import java.io.File

class RemoteConversationRepository(
    private val apiService: HelloEvaApiService,
) : ConversationRepository {

    override suspend fun getConversations(): List<Conversation> {
        return getConversations(status = null)
    }

    override suspend fun getConversations(status: String?): List<Conversation> {
        val response = apiService.getConversations(status = status)
        return response.items.map { it.toDomain() }
    }

    override suspend fun getSurveySteps(): SurveySteps {
        val response = apiService.getBackgroundSurveySteps()
        return SurveySteps(
            minTotalSelections = response.minTotalSelections,
            steps = response.steps.map { step ->
                SurveyStep(
                    id = step.key,
                    category = step.title,
                    question = step.question,
                    multiSelect = step.selectionType == "MULTIPLE",
                    minSelect = step.minSelections,
                    options = step.options.map { SurveyOption(code = it.code, name = it.label) },
                )
            },
        )
    }

    override suspend fun createConversation(
        targetGrade: Grade,
        survey: Map<String, Set<String>>,
    ): Conversation {
        // The survey screen keeps the on-screen labels; the server wants each option's code.
        val serverSteps = getSurveySteps().steps.associateBy { it.id }
        fun codes(serverKey: String, pageId: String): List<String> =
            survey[pageId].orEmpty().map { picked ->
                serverSteps[serverKey]?.options
                    ?.firstOrNull { it.name == picked || it.code == picked }?.code
                    ?: throw IllegalStateException("설문 선택지를 찾지 못했어요: $picked")
            }
        val surveyDto = BackgroundSurveyDto(
            job = codes("job", "job").firstOrNull(),
            student = codes("student", "student").firstOrNull(),
            recentCourse = codes("recentCourse", "course").firstOrNull(),
            residence = codes("residence", "housing").firstOrNull(),
            leisures = codes("leisures", "leisure"),
            hobbies = codes("hobbies", "hobby"),
            sports = codes("sports", "sport"),
            travels = codes("travels", "travel"),
        )
        val request = CreateConversationRequest(
            targetGrade = targetGrade.name,
            backgroundSurvey = surveyDto,
        )
        val response = apiService.createConversation(request)
        return getConversationDetail(response.conversationId).toConversationSummary()
    }

    override suspend fun getConversationDetail(conversationId: Long): ConversationDetail {
        val response = apiService.getConversationDetail(conversationId)
        return response.toDomain()
    }

    override suspend fun replayQuestion(conversationId: Long, questionNumber: Int): ReplayResult {
        val response = apiService.replayQuestion(conversationId, questionNumber)
        return ReplayResult(
            questionNumber = response.questionNumber,
            replayRemaining = response.replayRemaining,
            questionAudioUrl = response.questionAudioUrl,
        )
    }

    override suspend fun submitAnswer(
        conversationId: Long,
        index: Int,
        audio: File?,
    ): AnswerResult {
        val part = audio?.let { file ->
            val requestFile = file.asRequestBody("audio/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("audio", file.name, requestFile)
        }
        val response = try {
            apiService.submitAnswer(conversationId, index, part)
        } catch (e: ApiException) {
            // An earlier try reached the server but the reply was lost (e.g. a timeout):
            // the answer is saved, so show what the server has instead of failing.
            if (e.code == "QUESTION_ALREADY_ANSWERED") savedAnswer(conversationId, index)?.let { return it }
            throw e
        }
        return AnswerResult(
            questionText = response.questionText,
            answerText = response.answer.transcript,
            feedback = response.feedback.toDomain(),
        )
    }

    /** The saved answer and feedback for a question, or null if the server has no feedback for it yet. */
    private suspend fun savedAnswer(conversationId: Long, index: Int): AnswerResult? {
        val q = getConversationDetail(conversationId).questions.firstOrNull { it.questionNumber == index } ?: return null
        val feedback = q.feedback ?: return null
        return AnswerResult(
            questionText = q.questionText ?: "",
            answerText = q.answer?.transcript ?: "",
            feedback = feedback,
        )
    }

    override suspend fun getQuestion(conversationId: Long, index: Int): Question {
        val detail = getConversationDetail(conversationId)
        val q = detail.questions.firstOrNull { it.questionNumber == index }
            ?: throw IllegalArgumentException("Question $index not found")
        return Question(
            index = q.questionNumber,
            text = q.questionText ?: "",
            audioUrl = q.questionAudioUrl,
            durationSeconds = q.questionAudioDurationSeconds,
            replayRemaining = q.replayRemaining,
        )
    }

    override suspend fun getHistory(conversationId: Long): ConversationHistory {
        val detail = getConversationDetail(conversationId)
        val summary = detail.toConversationSummary()
        val turns = detail.questions.filter { it.answer != null && it.feedback != null }.map { q ->
            Turn(
                index = q.questionNumber,
                questionText = q.questionText ?: "",
                answerText = q.answer!!.transcript,
                feedback = q.feedback!!,
            )
        }
        val finalFeedback = if (detail.status == ConversationStatus.COMPLETED) {
            try {
                getOverallFeedback(conversationId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        } else null
        return ConversationHistory(
            conversation = summary,
            turns = turns,
            finalFeedback = finalFeedback,
        )
    }

    override suspend fun createOverallFeedback(conversationId: Long): FinalFeedback {
        val response = apiService.createOverallFeedback(conversationId)
        return response.toDomain()
    }

    override suspend fun getOverallFeedback(conversationId: Long): FinalFeedback {
        val response = apiService.getOverallFeedback(conversationId)
        return response.toDomain()
    }

    /** After question 15. POST is safe to repeat: it returns the existing feedback if there is one. */
    override suspend fun getFinalFeedback(conversationId: Long): FinalFeedback {
        return createOverallFeedback(conversationId)
    }

    /** Server timestamp ("2026-11-27T19:55:45.996362+09:00") -> "2026년 11월 27일". Unknown formats are shown as they are. */
    private fun formatDisplayDate(raw: String): String {
        val date = runCatching { OffsetDateTime.parse(raw).toLocalDate() }
            .recoverCatching { LocalDateTime.parse(raw).toLocalDate() }
            .getOrNull() ?: return raw
        return "${date.year}년 ${date.monthValue}월 ${date.dayOfMonth}일"
    }

    private fun ConversationSummaryDto.toDomain(): Conversation {
        return Conversation(
            id = conversationId,
            round = round,
            targetGrade = parseGrade(targetGrade),
            createdAt = formatDisplayDate(createdAt),
            status = parseStatus(status),
            resultGrade = overallEstimatedGrade?.let { parseGrade(it) },
            currentQuestion = 1,
        )
    }

    private fun ConversationDetailResponse.toDomain(): ConversationDetail {
        return ConversationDetail(
            id = conversationId,
            round = round,
            targetGrade = parseGrade(targetGrade),
            status = parseStatus(status),
            totalQuestionCount = totalQuestionCount,
            currentQuestionNumber = currentQuestionNumber,
            overallEstimatedGrade = overallEstimatedGrade?.let { parseGrade(it) },
            createdAt = createdAt,
            questions = questions.map { q ->
                QuestionDetail(
                    questionNumber = q.questionNumber,
                    questionAudioUrl = q.questionAudioUrl,
                    questionAudioDurationSeconds = q.questionAudioDurationSeconds,
                    questionText = q.questionText,
                    replayRemaining = q.replayRemaining,
                    answer = q.answer?.let { a ->
                        AnswerDetail(
                            transcript = a.transcript,
                            audioUrl = a.audioUrl,
                            durationSeconds = a.durationSeconds,
                            answeredAt = a.answeredAt,
                        )
                    },
                    feedback = q.feedback?.toDomain(),
                )
            },
        )
    }

    private fun ConversationDetail.toConversationSummary(): Conversation {
        return Conversation(
            id = id,
            round = round,
            targetGrade = targetGrade,
            createdAt = formatDisplayDate(createdAt),
            status = status,
            resultGrade = overallEstimatedGrade,
            currentQuestion = currentQuestionNumber ?: (QUESTIONS_PER_TEST + 1), // null = all answered
        )
    }

    private fun AnswerFeedbackDto.toDomain(): AnswerFeedback {
        return AnswerFeedback(
            expectedGrade = parseGrade(estimatedGrade),
            targetGrade = parseGrade(targetGrade),
            developTips = improvementTips,
            recommendedScript = recommendedScript,
            keywords = keyExpressions,
        )
    }

    private fun OverallFeedbackResponse.toDomain(): FinalFeedback {
        return FinalFeedback(
            overallGrade = parseGrade(overallEstimatedGrade),
            targetGrade = parseGrade(targetGrade),
            scores = AreaScores(
                fluency = areaScores.fluency,
                vocabulary = areaScores.vocabulary,
                grammar = areaScores.grammar,
                structure = areaScores.organization,
            ),
            strengths = strengths,
            improvements = weaknesses,
            recommendations = recommendedStudies,
            frequentExpressions = frequentExpressions,
            closingMessage = closingMessage,
        )
    }

    private fun parseGrade(value: String): Grade {
        return try {
            Grade.valueOf(value)
        } catch (_: Exception) {
            Grade.IM2
        }
    }

    private fun parseStatus(value: String): ConversationStatus {
        return try {
            ConversationStatus.valueOf(value)
        } catch (_: Exception) {
            ConversationStatus.IN_PROGRESS
        }
    }
}
