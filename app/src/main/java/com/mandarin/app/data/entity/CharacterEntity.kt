package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "character",
    indices = [
        Index(value = ["glyph"], unique = true),
        Index(value = ["hsk_level"]),
        Index(value = ["frequency_rank"]),
    ],
)
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val glyph: String,
    /** Citation-tone pinyin, e.g. "hé". */
    val pinyin: String,
    val meaning: String,
    @ColumnInfo(name = "stroke_count") val strokeCount: Int,
    /**
     * Ordered SVG-path strings for each stroke, stored as a JSON array.
     * Decoded by [com.mandarin.app.data.db.Converters.toStringList].
     */
    @ColumnInfo(name = "stroke_order") val strokeOrder: List<String>,
    @ColumnInfo(name = "hsk_level") val hskLevel: Int,
    @ColumnInfo(name = "frequency_rank") val frequencyRank: Int?,
    val mnemonic: String?,
)
