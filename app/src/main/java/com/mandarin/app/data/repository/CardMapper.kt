package com.mandarin.app.data.repository

import com.mandarin.app.data.entity.ReviewStateEntity
import com.mandarin.fsrs.Card

/** Maps a Room entity to the pure FSRS domain model for scheduling. */
fun ReviewStateEntity.toCard(): Card = Card(
    stability = stability,
    difficulty = difficulty,
    state = state,
    due = due,
    lastReview = lastReview,
    reps = reps,
    lapses = lapses,
    elapsedDays = elapsedDays,
    scheduledDays = scheduledDays,
)

/**
 * Merges a scheduled [Card] back into an existing [ReviewStateEntity].
 * Identity fields (id, userId, learnableType, learnableId) are preserved from [existing].
 */
fun Card.toEntity(existing: ReviewStateEntity): ReviewStateEntity = existing.copy(
    stability = stability,
    difficulty = difficulty,
    state = state,
    due = due,
    lastReview = lastReview,
    reps = reps,
    lapses = lapses,
    elapsedDays = elapsedDays,
    scheduledDays = scheduledDays,
)
