package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sentence",
    indices = [
        Index(value = ["hsk_level"]),
        Index(value = ["difficulty"]),
    ],
)
data class SentenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hanzi: String,
    val pinyin: String,
    @ColumnInfo(name = "spoken_pinyin") val spokenPinyin: String?,
    val translation: String,
    @ColumnInfo(name = "audio_uri") val audioUri: String?,
    @ColumnInfo(name = "hsk_level") val hskLevel: Int,
    /**
     * Finer-grained i+1 ordering within an HSK level.
     * Computed from vocabulary difficulty, grammar complexity, and sentence length.
     */
    val difficulty: Int,
)
