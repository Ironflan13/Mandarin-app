package com.mandarin.app.data.db

import androidx.room.TypeConverter
import com.mandarin.app.data.entity.ComponentRole
import com.mandarin.app.data.entity.ComponentType
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.PartOfSpeech
import com.mandarin.app.data.entity.PinyinFadeMode
import com.mandarin.fsrs.CardState
import com.mandarin.fsrs.Rating
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {

    private val json = Json

    // --- JSON collections ---

    @TypeConverter fun stringListToJson(value: List<String>): String = json.encodeToString(value)
    @TypeConverter fun jsonToStringList(value: String): List<String> = json.decodeFromString(value)

    @TypeConverter fun doubleListToJson(value: List<Double>): String = json.encodeToString(value)
    @TypeConverter fun jsonToDoubleList(value: String): List<Double> = json.decodeFromString(value)

    // --- App enums ---

    @TypeConverter fun learnableTypeToString(v: LearnableType): String = v.name
    @TypeConverter fun stringToLearnableType(v: String): LearnableType = LearnableType.valueOf(v)

    @TypeConverter fun componentTypeToString(v: ComponentType): String = v.name
    @TypeConverter fun stringToComponentType(v: String): ComponentType = ComponentType.valueOf(v)

    @TypeConverter fun componentRoleToString(v: ComponentRole): String = v.name
    @TypeConverter fun stringToComponentRole(v: String): ComponentRole = ComponentRole.valueOf(v)

    @TypeConverter fun partOfSpeechToString(v: PartOfSpeech): String = v.name
    @TypeConverter fun stringToPartOfSpeech(v: String): PartOfSpeech = PartOfSpeech.valueOf(v)

    @TypeConverter fun pinyinFadeModeToString(v: PinyinFadeMode): String = v.name
    @TypeConverter fun stringToPinyinFadeMode(v: String): PinyinFadeMode = PinyinFadeMode.valueOf(v)

    // --- FSRS enums (from :fsrs module) ---

    @TypeConverter fun cardStateToString(v: CardState): String = v.name
    @TypeConverter fun stringToCardState(v: String): CardState = CardState.valueOf(v)

    @TypeConverter fun ratingToString(v: Rating): String = v.name
    @TypeConverter fun stringToRating(v: String): Rating = Rating.valueOf(v)
}
