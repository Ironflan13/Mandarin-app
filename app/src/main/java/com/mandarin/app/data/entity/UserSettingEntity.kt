package com.mandarin.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "user_setting",
    primaryKeys = ["user_id"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class UserSettingEntity(
    @ColumnInfo(name = "user_id") val userId: Long,
    /**
     * Controls when pinyin is shown during review.
     * ALWAYS: always visible (beginner mode).
     * FADE_ON_MASTERY: hidden once the card enters Review state.
     * OFF: never shown (advanced mode).
     */
    @ColumnInfo(name = "pinyin_fade") val pinyinFade: PinyinFadeMode,
    @ColumnInfo(name = "show_translation") val showTranslation: Boolean,
    @ColumnInfo(name = "audio_autoplay") val audioAutoplay: Boolean,
    @ColumnInfo(name = "handwriting_input") val handwritingInput: Boolean,
)
