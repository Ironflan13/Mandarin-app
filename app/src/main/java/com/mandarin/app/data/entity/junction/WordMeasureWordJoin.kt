package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.WordEntity

/**
 * Associates a noun with its valid measure words / classifiers.
 *
 * A noun can take multiple classifiers depending on context (e.g. 题 takes both
 * 道 and 个), so this is a junction table rather than a single FK on [WordEntity].
 * [isDefault] marks the most common classifier to show on first introduction.
 */
@Entity(
    tableName = "word_measure_word",
    primaryKeys = ["word_id", "measure_word_id"],
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["measure_word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["word_id"]),
        Index(value = ["measure_word_id"]),
    ],
)
data class WordMeasureWordJoin(
    @ColumnInfo(name = "word_id") val wordId: Long,
    @ColumnInfo(name = "measure_word_id") val measureWordId: Long,
    @ColumnInfo(name = "is_default") val isDefault: Boolean,
)
