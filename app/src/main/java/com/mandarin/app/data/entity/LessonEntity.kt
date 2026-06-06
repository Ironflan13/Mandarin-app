package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    /**
     * Soft ordering hint for the UI. The review engine ignores this;
     * actual sequencing is driven by mastery data and the prerequisite graph.
     */
    @ColumnInfo(name = "order_hint") val orderHint: Int,
)
