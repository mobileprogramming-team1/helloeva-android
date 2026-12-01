package com.helloeva.app.data.remote

import com.helloeva.app.data.remote.dto.ConversationDetailResponse
import com.helloeva.app.data.remote.dto.ConversationsListResponse
import com.helloeva.app.data.remote.dto.CreateConversationRequest
import com.helloeva.app.data.remote.dto.CreateConversationResponse
import com.helloeva.app.data.remote.dto.LoginRequest
import com.helloeva.app.data.remote.dto.LoginResponse
import com.helloeva.app.data.remote.dto.OverallFeedbackResponse
import com.helloeva.app.data.remote.dto.ReplayResponse
import com.helloeva.app.data.remote.dto.SubmitAnswerResponse
import com.helloeva.app.data.remote.dto.SurveyStepsResponse
import com.helloeva.app.data.remote.dto.UserMeResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface HelloEvaApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    @POST("auth/withdraw")
    suspend fun withdraw(): Response<Unit>

    @GET("users/me")
    suspend fun getMe(): UserMeResponse

    @GET("background-survey-steps")
    suspend fun getBackgroundSurveySteps(): SurveyStepsResponse

    @POST("conversations")
    suspend fun createConversation(@Body request: CreateConversationRequest): CreateConversationResponse

    @GET("conversations")
    suspend fun getConversations(@Query("status") status: String? = null): ConversationsListResponse

    @GET("conversations/{id}")
    suspend fun getConversationDetail(@Path("id") id: Long): ConversationDetailResponse

    @POST("conversations/{id}/questions/{n}/replay")
    suspend fun replayQuestion(
        @Path("id") id: Long,
        @Path("n") questionNumber: Int,
    ): ReplayResponse

    @Multipart
    @POST("conversations/{id}/questions/{n}/answer")
    suspend fun submitAnswer(
        @Path("id") id: Long,
        @Path("n") questionNumber: Int,
        @Part audio: MultipartBody.Part?,
    ): SubmitAnswerResponse

    @POST("conversations/{id}/overall-feedback")
    suspend fun createOverallFeedback(@Path("id") id: Long): OverallFeedbackResponse

    @GET("conversations/{id}/overall-feedback")
    suspend fun getOverallFeedback(@Path("id") id: Long): OverallFeedbackResponse
}
