package com.helloeva.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SurveyOptionDto(
    val code: String,
    val name: String,
)

@Serializable
data class SurveyStepDto(
    val id: String,
    val category: String,
    val question: String,
    val multiSelect: Boolean,
    val minSelect: Int = 1,
    val options: List<SurveyOptionDto>,
)

@Serializable
data class SurveyStepsResponse(
    val minTotalSelections: Int = 12,
    val steps: List<SurveyStepDto>,
)
