package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mandarin.fsrs.CardState
import com.mandarin.fsrs.Rating

/** Full review history. The FSRS optimizer reads this to fit per-user weights. */
@Entity(
    tableName = "review_log",
    foreignKeys = [
        ForeignKey(
            entity = ReviewStateEntity::class,
            parentColumns = ["id"],
            childColumns = ["review_state_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["review_state_id"])],
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "review_state_id") val reviewStateId: Long,
    val rating: Rating,
    @ColumnInfo(name = "reviewed_at") val reviewedAt: Long,
    @ColumnInfo(name = "state_before") val stateBefore: CardState,
    @ColumnInfo(name = "elapsed_days") val elapsedDays: Int,
    @ColumnInfo(name = "scheduled_days") val scheduledDays: Int,
    /** Response latency in milliseconds — a supplementary difficulty signal. */
    @ColumnInfo(name = "response_ms") val responseMs: Int,
)
