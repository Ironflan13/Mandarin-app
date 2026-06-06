package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "current_hsk_level") val currentHskLevel: Int,
    /** Cap on new items introduced per day. */
    @ColumnInfo(name = "daily_new_target") val dailyNewTarget: Int,
    /** Optional ceiling on reviews per day (null = unlimited). */
    @ColumnInfo(name = "daily_review_cap") val dailyReviewCap: Int?,
)
