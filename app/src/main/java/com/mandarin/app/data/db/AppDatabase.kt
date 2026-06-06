package com.mandarin.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mandarin.app.data.dao.CharacterDao
import com.mandarin.app.data.dao.ComponentDao
import com.mandarin.app.data.dao.FsrsParamsDao
import com.mandarin.app.data.dao.GrammarPointDao
import com.mandarin.app.data.dao.PrerequisiteDao
import com.mandarin.app.data.dao.ReviewLogDao
import com.mandarin.app.data.dao.ReviewStateDao
import com.mandarin.app.data.dao.SentenceDao
import com.mandarin.app.data.dao.UserDao
import com.mandarin.app.data.dao.WordDao
import com.mandarin.app.data.entity.CharacterEntity
import com.mandarin.app.data.entity.ComponentEntity
import com.mandarin.app.data.entity.FsrsParamsEntity
import com.mandarin.app.data.entity.GrammarPointEntity
import com.mandarin.app.data.entity.LessonEntity
import com.mandarin.app.data.entity.PrerequisiteEntity
import com.mandarin.app.data.entity.ReviewLogEntity
import com.mandarin.app.data.entity.ReviewStateEntity
import com.mandarin.app.data.entity.SentenceEntity
import com.mandarin.app.data.entity.UserEntity
import com.mandarin.app.data.entity.UserSettingEntity
import com.mandarin.app.data.entity.WordEntity
import com.mandarin.app.data.entity.junction.CharacterComponentJoin
import com.mandarin.app.data.entity.junction.LessonItemJoin
import com.mandarin.app.data.entity.junction.SentenceGrammarJoin
import com.mandarin.app.data.entity.junction.SentenceWordJoin
import com.mandarin.app.data.entity.junction.WordCharacterJoin
import com.mandarin.app.data.entity.junction.WordMeasureWordJoin

@Database(
    entities = [
        // Content
        ComponentEntity::class,
        CharacterEntity::class,
        WordEntity::class,
        SentenceEntity::class,
        GrammarPointEntity::class,
        LessonEntity::class,
        // Junctions
        CharacterComponentJoin::class,
        WordCharacterJoin::class,
        WordMeasureWordJoin::class,
        SentenceWordJoin::class,
        SentenceGrammarJoin::class,
        LessonItemJoin::class,
        PrerequisiteEntity::class,
        // Scheduling
        ReviewStateEntity::class,
        ReviewLogEntity::class,
        FsrsParamsEntity::class,
        // Learner
        UserEntity::class,
        UserSettingEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // --- Scheduling ---
    abstract fun reviewStateDao(): ReviewStateDao
    abstract fun reviewLogDao(): ReviewLogDao
    abstract fun fsrsParamsDao(): FsrsParamsDao

    // --- Content ---
    abstract fun componentDao(): ComponentDao
    abstract fun characterDao(): CharacterDao
    abstract fun wordDao(): WordDao
    abstract fun sentenceDao(): SentenceDao
    abstract fun grammarPointDao(): GrammarPointDao

    // --- Graph & learner ---
    abstract fun prerequisiteDao(): PrerequisiteDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mandarin.db",
                ).build().also { INSTANCE = it }
            }
    }
}
