package com.personalrideassistant.domain.model

data class EvaluationReason(
    val code: String,
    val message: String,
    val passed: Boolean,
)

data class RideEvaluation(
    val outcome: RideOutcome,
    val reasons: List<EvaluationReason>,
    val requiresDriverConfirmation: Boolean,
)
