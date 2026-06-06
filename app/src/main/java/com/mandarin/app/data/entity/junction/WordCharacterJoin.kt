package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.CharacterEntity
import com.mandarin.app.data.entity.WordEntity

@Entity(
    tableName = "word_character",
    primaryKeys = ["word_id", "position"],
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["word_id"]),
        Index(value = ["character_id"]),
    ],
)
data class WordCharacterJoin(
    @ColumnInfo(name = "word_id") val wordId: Long,
    @ColumnInfo(name = "character_id") val characterId: Long,
    /** Zero-based index of this character within the word. */
    val position: Int,
)
