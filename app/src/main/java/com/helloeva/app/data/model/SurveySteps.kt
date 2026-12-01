package com.helloeva.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SurveyOption(
    val code: String,
    val name: String,
)

@Serializable
data class SurveyStep(
    val id: String,
    val category: String,
    val question: String,
    val multiSelect: Boolean,
    val minSelect: Int = 1,
    val options: List<SurveyOption>,
)

@Serializable
data class SurveySteps(
    val minTotalSelections: Int = 12,
    val steps: List<SurveyStep>,
)
