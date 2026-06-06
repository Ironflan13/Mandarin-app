package com.mandarin.fsrs

/**
 * Pure domain representation of a schedulable item's memory state.
 * Maps 1:1 to ReviewStateEntity but carries no Room/Android dependencies.
 */
data class Card(
    val stability: Double,
    val difficulty: Double,
    val state: CardState,
    /** Epoch millis when this card is next due. */
    val due: Long,
    /** Epoch millis of the last review, or null if never reviewed. */
    val lastReview: Long?,
    val reps: Int,
    val lapses: Int,
    val elapsedDays: Int,
    val scheduledDays: Int,
) {
    companion object {
        fun new(): Card = Card(
            stability = 0.0,
            difficulty = 0.0,
            state = CardState.NEW,
            due = 0L,
            lastReview = null,
            reps = 0,
            lapses = 0,
            elapsedDays = 0,
            scheduledDays = 0,
        )
    }
}
