package com.mandarin.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "component",
    indices = [Index(value = ["glyph"], unique = true)],
)
data class ComponentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val glyph: String,
    val meaning: String,
    val pinyin: String?,
    val type: ComponentType,
    val mnemonic: String?,
)
