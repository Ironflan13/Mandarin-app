package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.SentenceEntity
import com.mandarin.app.data.entity.WordEntity

@Entity(
    tableName = "sentence_word",
    primaryKeys = ["sentence_id", "word_id"],
    foreignKeys = [
        ForeignKey(
            entity = SentenceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sentence_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["sentence_id"]),
        Index(value = ["word_id"]),
    ],
)
data class SentenceWordJoin(
    @ColumnInfo(name = "sentence_id") val sentenceId: Long,
    @ColumnInfo(name = "word_id") val wordId: Long,
)
