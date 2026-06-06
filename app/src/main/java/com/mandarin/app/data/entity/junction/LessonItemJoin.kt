package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.LessonEntity

/** Links a lesson to any learnable entity (polymorphic, same pattern as ReviewState). */
@Entity(
    tableName = "lesson_item",
    primaryKeys = ["lesson_id", "learnable_type", "learnable_id"],
    foreignKeys = [
        ForeignKey(
            entity = LessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lesson_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["lesson_id"])],
)
data class LessonItemJoin(
    @ColumnInfo(name = "lesson_id") val lessonId: Long,
    @ColumnInfo(name = "learnable_type") val learnableType: LearnableType,
    @ColumnInfo(name = "learnable_id") val learnableId: Long,
    /** Display order within the lesson (UI hint only; engine ignores this). */
    val position: Int,
)
