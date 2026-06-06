package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.GrammarPointEntity
import com.mandarin.app.data.entity.SentenceEntity

@Entity(
    tableName = "sentence_grammar",
    primaryKeys = ["sentence_id", "grammar_point_id"],
    foreignKeys = [
        ForeignKey(
            entity = SentenceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sentence_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = GrammarPointEntity::class,
            parentColumns = ["id"],
            childColumns = ["grammar_point_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["sentence_id"]),
        Index(value = ["grammar_point_id"]),
    ],
)
data class SentenceGrammarJoin(
    @ColumnInfo(name = "sentence_id") val sentenceId: Long,
    @ColumnInfo(name = "grammar_point_id") val grammarPointId: Long,
)
