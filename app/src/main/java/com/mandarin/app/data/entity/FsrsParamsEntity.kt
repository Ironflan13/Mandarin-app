package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * FSRS parameter vector for a user (or the global default when [userId] is null).
 *
 * Every user starts on the global default weights. Once they accumulate ~1 000
 * ReviewLog entries run the FSRS optimizer to produce a per-user row here.
 */
@Entity(
    tableName = "fsrs_params",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["user_id"])],
)
data class FsrsParamsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Null for the global default row. */
    @ColumnInfo(name = "user_id") val userId: Long?,
    /** JSON-encoded DoubleArray of 19 FSRS-5 weights. */
    val weights: List<Double>,
    @ColumnInfo(name = "retention_target") val retentionTarget: Double,
)
