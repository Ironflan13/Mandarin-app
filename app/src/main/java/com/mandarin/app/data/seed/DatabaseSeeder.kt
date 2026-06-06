package com.mandarin.app.data.seed

import androidx.room.withTransaction
import com.mandarin.app.data.db.AppDatabase
import com.mandarin.app.data.entity.FsrsParamsEntity
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.PrerequisiteEntity
import com.mandarin.app.data.entity.UserEntity
import com.mandarin.app.data.entity.UserSettingEntity
import com.mandarin.app.data.entity.PinyinFadeMode
import com.mandarin.app.data.entity.ComponentRole
import com.mandarin.app.data.entity.junction.CharacterComponentJoin
import com.mandarin.app.data.entity.junction.SentenceWordJoin
import com.mandarin.app.data.entity.junction.WordCharacterJoin
import com.mandarin.app.data.repository.ReviewQueueRepository
import com.mandarin.fsrs.FsrsParameters

/**
 * Seeds the database on first launch with the HSK 1 starter pack.
 *
 * Call [seedIfEmpty] from Application.onCreate (or a startup WorkManager task).
 * It is a no-op after the first run.
 *
 * Seeding order:
 *   1. User + settings
 *   2. Components → characters → words → sentences → grammar
 *   3. Junction tables (character-component, word-character, sentence-word)
 *   4. Prerequisite edges (enforces i+1 gating)
 *   5. ReviewState rows (one NEW row per learnable, per user)
 *   6. Default FsrsParams
 */
object DatabaseSeeder {

    const val DEFAULT_USER_ID = 1L

    suspend fun seedIfEmpty(db: AppDatabase) {
        if (db.userDao().getById(DEFAULT_USER_ID) != null) return
        db.withTransaction { seed(db) }
    }

    private suspend fun seed(db: AppDatabase) {
        // --- 1. User ---
        val userId = db.userDao().insert(
            UserEntity(
                id = DEFAULT_USER_ID,
                currentHskLevel = 1,
                dailyNewTarget = 10,
                dailyReviewCap = null,
            )
        )
        db.userDao().upsertSettings(
            UserSettingEntity(
                userId = userId,
                pinyinFade = PinyinFadeMode.FADE_ON_MASTERY,
                showTranslation = true,
                audioAutoplay = true,
                handwritingInput = false,
            )
        )

        // --- 2. Components ---
        val componentIds = db.componentDao().insertAll(SeedData.components)
        // Map: glyph → assigned id
        val compByGlyph = SeedData.components.zip(componentIds).associate { (e, id) -> e.glyph to id }

        // --- 3. Characters ---
        val characterIds = db.characterDao().insertAll(SeedData.characters)
        val charByGlyph = SeedData.characters.zip(characterIds).associate { (e, id) -> e.glyph to id }

        // --- 4. Character → component joins (and the corresponding prerequisites) ---
        val charComponentJoins = mutableListOf<CharacterComponentJoin>()
        val charPrereqs = mutableListOf<PrerequisiteEntity>()

        fun linkCharToComp(charGlyph: String, compGlyph: String, pos: Int, role: ComponentRole) {
            val charId = charByGlyph[charGlyph] ?: return
            val compId = compByGlyph[compGlyph] ?: return
            charComponentJoins += CharacterComponentJoin(charId, compId, pos, role)
            charPrereqs += PrerequisiteEntity(
                learnableType = LearnableType.CHARACTER,
                learnableId = charId,
                requiresType = LearnableType.COMPONENT,
                requiresId = compId,
            )
        }

        linkCharToComp("水", "氵", 0, ComponentRole.SEMANTIC)
        linkCharToComp("木", "木", 0, ComponentRole.SEMANTIC)    // 木 is its own radical
        linkCharToComp("人", "亻", 0, ComponentRole.SEMANTIC)
        linkCharToComp("口", "口", 0, ComponentRole.SEMANTIC)    // 口 is its own radical
        linkCharToComp("日", "日", 0, ComponentRole.SEMANTIC)    // 日 is its own radical

        if (charComponentJoins.isNotEmpty()) {
            // Insert joins (Room has no batch insert for junctions via DAO; use direct insert)
            charComponentJoins.forEach { join ->
                try { db.openHelper.writableDatabase.execSQL(
                    "INSERT OR IGNORE INTO character_component(character_id,component_id,position,role) VALUES(?,?,?,?)",
                    arrayOf(join.characterId, join.componentId, join.position, join.role.name)
                ) } catch (_: Exception) {}
            }
        }

        // --- 5. Words ---
        val wordIds = db.wordDao().insertAll(SeedData.words)
        val wordByHanzi = SeedData.words.zip(wordIds).associate { (e, id) -> e.hanzi to id }

        // --- 6. Word → character joins (and prerequisites) ---
        val wordPrereqs = mutableListOf<PrerequisiteEntity>()

        fun linkWordToChars(wordHanzi: String, vararg charGlyphs: String) {
            val wordId = wordByHanzi[wordHanzi] ?: return
            charGlyphs.forEachIndexed { pos, glyph ->
                val charId = charByGlyph[glyph] ?: return@forEachIndexed
                db.openHelper.writableDatabase.execSQL(
                    "INSERT OR IGNORE INTO word_character(word_id,character_id,position) VALUES(?,?,?)",
                    arrayOf(wordId, charId, pos)
                )
                if (charByGlyph.containsKey(glyph)) {
                    wordPrereqs += PrerequisiteEntity(
                        learnableType = LearnableType.WORD,
                        learnableId = wordId,
                        requiresType = LearnableType.CHARACTER,
                        requiresId = charId,
                    )
                }
            }
        }

        linkWordToChars("水", "水")
        linkWordToChars("人", "人")
        linkWordToChars("大", "大")
        linkWordToChars("小", "小")
        linkWordToChars("好", "好")
        linkWordToChars("中国", "中", "国")
        linkWordToChars("日本", "日")          // 本 not in seed, so only 日 gates this
        linkWordToChars("人口", "人", "口")
        linkWordToChars("你好", "好")          // 你 not in seed, only 好 gates this
        linkWordToChars("大小", "大", "小")

        // --- 7. Sentences ---
        val sentenceIds = db.sentenceDao().insertAll(SeedData.sentences)
        val sentByHanzi = SeedData.sentences.zip(sentenceIds).associate { (e, id) -> e.hanzi to id }

        val sentPrereqs = mutableListOf<PrerequisiteEntity>()

        fun linkSentToWords(sentHanzi: String, vararg wordHanzis: String) {
            val sentId = sentByHanzi[sentHanzi] ?: return
            wordHanzis.forEach { wHanzi ->
                val wordId = wordByHanzi[wHanzi] ?: return@forEach
                db.openHelper.writableDatabase.execSQL(
                    "INSERT OR IGNORE INTO sentence_word(sentence_id,word_id) VALUES(?,?)",
                    arrayOf(sentId, wordId)
                )
                sentPrereqs += PrerequisiteEntity(
                    learnableType = LearnableType.SENTENCE,
                    learnableId = sentId,
                    requiresType = LearnableType.WORD,
                    requiresId = wordId,
                )
            }
        }

        linkSentToWords("你好！", "你好")
        linkSentToWords("我是中国人。", "中国", "人")
        linkSentToWords("水很好喝。", "水", "好")
        linkSentToWords("中国很大，日本不大。", "中国", "日本", "大")
        linkSentToWords("他是好人。", "好", "人")

        // --- 8. Grammar ---
        db.grammarPointDao().insertAll(SeedData.grammarPoints)

        // --- 9. All prerequisite edges ---
        db.prerequisiteDao().insertAll(charPrereqs + wordPrereqs + sentPrereqs)

        // --- 10. ReviewState rows (one NEW per learnable, per user) ---
        val repository = ReviewQueueRepository(db)
        val nowMs = System.currentTimeMillis()

        componentIds.forEach { id ->
            repository.ensureReviewState(userId, LearnableType.COMPONENT, id, nowMs)
        }
        characterIds.forEach { id ->
            repository.ensureReviewState(userId, LearnableType.CHARACTER, id, nowMs)
        }
        wordIds.forEach { id ->
            repository.ensureReviewState(userId, LearnableType.WORD, id, nowMs)
        }
        sentenceIds.forEach { id ->
            repository.ensureReviewState(userId, LearnableType.SENTENCE, id, nowMs)
        }

        // --- 11. Default FsrsParams ---
        db.fsrsParamsDao().insertDefault(
            FsrsParamsEntity(
                userId = null, // global default
                weights = FsrsParameters.DEFAULT_WEIGHTS.toList(),
                retentionTarget = 0.9,
            )
        )
    }
}
