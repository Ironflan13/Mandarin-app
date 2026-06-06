package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mandarin.fsrs.CardState

/**
 * One row per (user, learnable unit). Drives the review queue.
 *
 * Polymorphic on [learnableType] + [learnableId] rather than typed foreign keys —
 * intentional trade-off for a unified FSRS engine over all learnable types.
 * The repository layer validates the (type, id) pairing.
 */
@Entity(
    tableName = "review_state",
    indices = [
        Index(value = ["user_id", "learnable_type", "learnable_id"], unique = true),
        Index(value = ["user_id", "due"]),
    ],
)
data class ReviewStateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "learnable_type") val learnableType: LearnableType,
    @ColumnInfo(name = "learnable_id") val learnableId: Long,
    /** FSRS S — memory strength (days to retain at target probability). */
    val stability: Double,
    /** FSRS D — item difficulty [1, 10]. */
    val difficulty: Double,
    val state: CardState,
    /** Epoch millis when this item next surfaces in the review queue. */
    val due: Long,
    @ColumnInfo(name = "last_review") val lastReview: Long?,
    val reps: Int,
    val lapses: Int,
    @ColumnInfo(name = "elapsed_days") val elapsedDays: Int,
    @ColumnInfo(name = "scheduled_days") val scheduledDays: Int,
)
