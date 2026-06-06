package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

/**
 * Directed edge in the prerequisite DAG.
 *
 * An item is "ready to introduce" only when all its prerequisites have
 * reached [com.mandarin.fsrs.CardState.REVIEW] (i.e. learned, not just seen).
 *
 * Typical edges:
 *   Component → Character (component must be learned before its character)
 *   Character → Word       (constituent characters before the word)
 *   Word      → Sentence   (key vocabulary before a practice sentence)
 */
@Entity(
    tableName = "prerequisite",
    primaryKeys = ["learnable_type", "learnable_id", "requires_type", "requires_id"],
)
data class PrerequisiteEntity(
    @ColumnInfo(name = "learnable_type") val learnableType: LearnableType,
    @ColumnInfo(name = "learnable_id") val learnableId: Long,
    @ColumnInfo(name = "requires_type") val requiresType: LearnableType,
    @ColumnInfo(name = "requires_id") val requiresId: Long,
)
