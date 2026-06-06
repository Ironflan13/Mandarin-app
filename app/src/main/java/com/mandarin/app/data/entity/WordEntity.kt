package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "word",
    indices = [
        Index(value = ["hanzi"]),
        Index(value = ["hsk_level"]),
    ],
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hanzi: String,
    /** Citation-tone pinyin. */
    val pinyin: String,
    /**
     * Sandhi-adjusted pinyin, populated only when the spoken tones differ
     * from citation tones (third-tone sandhi, 不, 一 rules).
     */
    @ColumnInfo(name = "spoken_pinyin") val spokenPinyin: String?,
    val meaning: String,
    @ColumnInfo(name = "part_of_speech") val partOfSpeech: PartOfSpeech,
    /** URI to a bundled asset or downloaded audio file; TTS is the runtime fallback. */
    @ColumnInfo(name = "audio_uri") val audioUri: String?,
    @ColumnInfo(name = "hsk_level") val hskLevel: Int,
)
