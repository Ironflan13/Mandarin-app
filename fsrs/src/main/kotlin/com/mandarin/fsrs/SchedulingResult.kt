package com.mandarin.fsrs

/** The updated card state after a review, ready to be persisted. */
data class SchedulingResult(
    val card: Card,
    val elapsedDays: Int,
)
