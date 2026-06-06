package com.mandarin.app.data.repository

import androidx.room.withTransaction
import com.mandarin.app.data.db.AppDatabase
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.PrerequisiteEntity
import com.mandarin.app.data.entity.ReviewLogEntity
import com.mandarin.app.data.entity.ReviewStateEntity
import com.mandarin.fsrs.Card
import com.mandarin.fsrs.CardState
import com.mandarin.fsrs.Fsrs
import com.mandarin.fsrs.FsrsParameters
import com.mandarin.fsrs.Rating
import java.time.LocalDate
import java.time.ZoneId

/**
 * The core learning loop.
 *
 * Responsibilities:
 *   1. [buildSession] — assemble a mixed review queue respecting the daily new-item cap,
 *      prerequisite gating, and interleaving by type.
 *   2. [submitReview] — apply FSRS scheduling and record the log entry atomically.
 *
 * Three-layer rule: this class knows about Room and the FSRS scheduler, but has no
 * knowledge of Compose or the UI. Keep it that way.
 */
class ReviewQueueRepository(private val db: AppDatabase) {

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Builds a review session for [userId].
     *
     * Returns a mixed list of due reviews plus new introductions (up to the daily cap),
     * interleaved by learnable type so the session feels varied rather than blocked.
     *
     * LEARNING-state cards that are due back within the same session (e.g. 5-minute
     * relearning step) are included so the learner completes the full learning cycle.
     */
    suspend fun buildSession(
        userId: Long,
        nowMs: Long = System.currentTimeMillis(),
        reviewLimit: Int = 200,
    ): List<ReviewableItem> {
        // 1. Due reviews (LEARNING / REVIEW / RELEARNING past their due time)
        val dueStates = db.reviewStateDao().getDueReviews(userId, nowMs, reviewLimit)

        // 2. New items within today's budget, prerequisites satisfied
        val user = db.userDao().getById(userId) ?: return emptyList()
        val cap = user.dailyReviewCap
        val effectiveReviewLimit = if (cap != null) minOf(reviewLimit, cap - dueStates.size) else reviewLimit
        val remainingNew = (user.dailyNewTarget - countNewIntroducedToday(userId)).coerceAtLeast(0)

        val newStates = if (remainingNew > 0) {
            val candidates = db.reviewStateDao().getNewItems(userId, remainingNew * 3)
            filterByPrerequisites(userId, candidates).take(remainingNew)
        } else {
            emptyList()
        }

        // 3. Fetch content and interleave
        val allStates = dueStates.take(effectiveReviewLimit.coerceAtLeast(0)) + newStates
        return interleave(resolveContent(allStates))
    }

    /**
     * Records the learner's response and updates the FSRS scheduling state atomically.
     *
     * @param reviewStateId  PK of the [ReviewStateEntity] being answered.
     * @param rating         The learner's self-rated recall quality.
     * @param responseMs     Time from card display to rating tap (ms) — used as a
     *                       difficulty signal by the FSRS optimizer.
     */
    suspend fun submitReview(
        reviewStateId: Long,
        rating: Rating,
        responseMs: Int,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        db.withTransaction {
            val stateEntity = db.reviewStateDao().getById(reviewStateId) ?: return@withTransaction
            val fsrs = loadFsrs(stateEntity.userId)
            val stateBefore = stateEntity.state

            val result = fsrs.schedule(stateEntity.toCard(), rating, reviewedAt = nowMs)

            db.reviewStateDao().upsert(result.card.toEntity(stateEntity))
            db.reviewLogDao().insert(
                ReviewLogEntity(
                    reviewStateId = reviewStateId,
                    rating = rating,
                    reviewedAt = nowMs,
                    stateBefore = stateBefore,
                    elapsedDays = result.elapsedDays,
                    scheduledDays = result.card.scheduledDays,
                    responseMs = responseMs,
                )
            )
        }
    }

    /**
     * Creates a [ReviewStateEntity] (state = NEW) for [learnableId] if one does not
     * already exist. Call this when new content is seeded or downloaded.
     */
    suspend fun ensureReviewState(
        userId: Long,
        type: LearnableType,
        learnableId: Long,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val seed = ReviewStateEntity(
            userId = userId,
            learnableType = type,
            learnableId = learnableId,
            stability = 0.0,
            difficulty = 0.0,
            state = CardState.NEW,
            due = nowMs,
            lastReview = null,
            reps = 0,
            lapses = 0,
            elapsedDays = 0,
            scheduledDays = 0,
        )
        db.reviewStateDao().insertIfAbsent(listOf(seed))
    }

    // -------------------------------------------------------------------------
    // Queue stats (home screen)
    // -------------------------------------------------------------------------

    suspend fun getDueCount(userId: Long, nowMs: Long = System.currentTimeMillis()): Int =
        db.reviewStateDao().getDueCount(userId, nowMs)

    suspend fun getNewCount(userId: Long): Int =
        db.reviewStateDao().getNewCount(userId)

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    /**
     * Filters [candidates] to those whose prerequisites are all in [CardState.REVIEW].
     *
     * Prerequisites are batched by type (≤5 DB queries regardless of candidate count)
     * then evaluated in Kotlin.
     */
    private suspend fun filterByPrerequisites(
        userId: Long,
        candidates: List<ReviewStateEntity>,
    ): List<ReviewStateEntity> {
        if (candidates.isEmpty()) return emptyList()

        // Collect all prerequisite edges, grouped by learnable type
        val candidatesByType: Map<LearnableType, List<ReviewStateEntity>> =
            candidates.groupBy { it.learnableType }

        val allPrereqs = mutableListOf<PrerequisiteEntity>()
        for ((type, group) in candidatesByType) {
            val ids = group.map { it.learnableId }
            allPrereqs += db.prerequisiteDao().getPrerequisitesBatch(type, ids)
        }

        if (allPrereqs.isEmpty()) return candidates // nothing gated

        // Fetch the current states of all referenced prerequisites (batched by type)
        val prereqsByType: Map<LearnableType, List<PrerequisiteEntity>> =
            allPrereqs.groupBy { it.requiresType }

        val prereqStateMap = mutableMapOf<Pair<LearnableType, Long>, CardState?>()
        for ((type, edges) in prereqsByType) {
            val ids = edges.map { it.requiresId }.distinct()
            db.reviewStateDao().getByLearnableIds(userId, type, ids).forEach { rs ->
                prereqStateMap[Pair(type, rs.learnableId)] = rs.state
            }
        }

        // Group edges by the item they gate for O(1) lookup
        val prereqsByItem: Map<Pair<LearnableType, Long>, List<PrerequisiteEntity>> =
            allPrereqs.groupBy { Pair(it.learnableType, it.learnableId) }

        return candidates.filter { candidate ->
            val key = Pair(candidate.learnableType, candidate.learnableId)
            prereqsByItem[key]?.all { prereq ->
                prereqStateMap[Pair(prereq.requiresType, prereq.requiresId)] == CardState.REVIEW
            } ?: true // no prerequisites → ready
        }
    }

    /**
     * Resolves the content entity for each [ReviewStateEntity] via batch lookups.
     * Items whose content row is missing are silently dropped.
     */
    private suspend fun resolveContent(states: List<ReviewStateEntity>): List<ReviewableItem> {
        val byType = states.groupBy { it.learnableType }
        val items = mutableListOf<ReviewableItem>()

        byType[LearnableType.COMPONENT]?.let { group ->
            val map = db.componentDao().getByIds(group.map { it.learnableId }).associateBy { it.id }
            group.forEach { rs -> map[rs.learnableId]?.let { items += ReviewableItem.Component(rs, it) } }
        }
        byType[LearnableType.CHARACTER]?.let { group ->
            val map = db.characterDao().getByIds(group.map { it.learnableId }).associateBy { it.id }
            group.forEach { rs -> map[rs.learnableId]?.let { items += ReviewableItem.Character(rs, it) } }
        }
        byType[LearnableType.WORD]?.let { group ->
            val map = db.wordDao().getByIds(group.map { it.learnableId }).associateBy { it.id }
            group.forEach { rs -> map[rs.learnableId]?.let { items += ReviewableItem.Word(rs, it) } }
        }
        byType[LearnableType.SENTENCE]?.let { group ->
            val map = db.sentenceDao().getByIds(group.map { it.learnableId }).associateBy { it.id }
            group.forEach { rs -> map[rs.learnableId]?.let { items += ReviewableItem.Sentence(rs, it) } }
        }
        byType[LearnableType.GRAMMAR]?.let { group ->
            val map = db.grammarPointDao().getByIds(group.map { it.learnableId }).associateBy { it.id }
            group.forEach { rs -> map[rs.learnableId]?.let { items += ReviewableItem.Grammar(rs, it) } }
        }

        return items
    }

    /**
     * Interleaves items by subtype so no two consecutive cards are the same learnable kind.
     *
     * Round-robins across type buckets: Component → Character → Word → Sentence → Grammar
     * → Component → … Buckets that run out are skipped.
     */
    private fun interleave(items: List<ReviewableItem>): List<ReviewableItem> {
        if (items.size <= 1) return items
        // Stable ordering by subtype class so the rotation is predictable
        val buckets: List<ArrayDeque<ReviewableItem>> = listOf(
            ReviewableItem.Component::class,
            ReviewableItem.Character::class,
            ReviewableItem.Word::class,
            ReviewableItem.Sentence::class,
            ReviewableItem.Grammar::class,
        ).map { klass ->
            ArrayDeque(items.filter { it::class == klass })
        }
        val result = ArrayList<ReviewableItem>(items.size)
        while (buckets.any { it.isNotEmpty() }) {
            for (bucket in buckets) {
                if (bucket.isNotEmpty()) result += bucket.removeFirst()
            }
        }
        return result
    }

    private suspend fun countNewIntroducedToday(userId: Long): Int =
        db.reviewLogDao().countNewIntroducedToday(userId, todayStartMs())

    /**
     * Loads per-user FSRS weights if available, falls back to global defaults,
     * falls back to compiled-in defaults if the DB has no params row at all.
     */
    private suspend fun loadFsrs(userId: Long): Fsrs {
        val entity = db.fsrsParamsDao().getForUser(userId)
            ?: db.fsrsParamsDao().getGlobalDefault()
        return if (entity != null) {
            Fsrs(FsrsParameters(
                w = entity.weights.toDoubleArray(),
                retentionTarget = entity.retentionTarget,
            ))
        } else {
            Fsrs()
        }
    }

    private fun todayStartMs(): Long =
        LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
}
