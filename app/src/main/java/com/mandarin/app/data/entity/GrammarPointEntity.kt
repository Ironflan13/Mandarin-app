package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "grammar_point",
    indices = [Index(value = ["hsk_level"])],
)
data class GrammarPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Structural template, e.g. "Subj + 把 + Obj + Verb + …" */
    val pattern: String,
    val explanation: String,
    @ColumnInfo(name = "hsk_level") val hskLevel: Int,
)
