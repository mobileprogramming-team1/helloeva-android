package com.helloeva.app.data.remote.dto

import kotlinx.serialization.Serializable

/** GET /background-survey-steps (field names as the server sends them). */
@Serializable
data class SurveyOptionDto(
    /** Value sent in POST /conversations, e.g. "MOVIES". */
    val code: String,
    /** Text on screen, e.g. "영화 보기". */
    val label: String,
)

@Serializable
data class SurveyStepDto(
    /** Field name in the create request's backgroundSurvey, e.g. "leisures". */
    val key: String,
    val stepNumber: Int = 0,
    val title: String,
    val question: String,
    /** "SINGLE" or "MULTIPLE". */
    val selectionType: String,
    val minSelections: Int = 1,
    val countsTowardTotal: Boolean = false,
    val options: List<SurveyOptionDto>,
)

@Serializable
data class SurveyStepsResponse(
    val minTotalSelections: Int = 12,
    val steps: List<SurveyStepDto>,
)
