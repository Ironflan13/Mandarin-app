package com.mandarin.app.data.entity.junction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mandarin.app.data.entity.CharacterEntity
import com.mandarin.app.data.entity.ComponentEntity
import com.mandarin.app.data.entity.ComponentRole

@Entity(
    tableName = "character_component",
    primaryKeys = ["character_id", "component_id"],
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["character_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ComponentEntity::class,
            parentColumns = ["id"],
            childColumns = ["component_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["character_id"]),
        Index(value = ["component_id"]),
    ],
)
data class CharacterComponentJoin(
    @ColumnInfo(name = "character_id") val characterId: Long,
    @ColumnInfo(name = "component_id") val componentId: Long,
    /** Visual/structural position within the character (left, right, top, bottom, …). */
    val position: Int,
    /** Whether this component contributes meaning, sound, or is unclassified. */
    val role: ComponentRole,
)
