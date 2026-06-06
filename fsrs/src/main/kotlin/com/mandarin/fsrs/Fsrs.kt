package com.mandarin.fsrs

import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * FSRS-5 scheduler.
 *
 * Stateless: call [schedule] with the current [Card] and a [Rating], get back a
 * [SchedulingResult] carrying the updated [Card]. Persist the result; this class
 * holds no mutable state.
 *
 * Retention math: R(t, S) = (1 + FACTOR * t/S)^DECAY
 * where DECAY = -0.5, FACTOR = 19/81.
 *
 * Key property: when retentionTarget = 0.9, intervalDays(S) = round(S) exactly.
 */
class Fsrs(val params: FsrsParameters = FsrsParameters()) {

    fun schedule(
        card: Card,
        rating: Rating,
        reviewedAt: Long = System.currentTimeMillis(),
    ): SchedulingResult {
        val elapsedDays = card.lastReview
            ?.let { ((reviewedAt - it).toDouble() / MS_PER_DAY).toInt().coerceAtLeast(0) }
            ?: 0
        return when (card.state) {
            CardState.NEW -> scheduleNew(card, rating, reviewedAt)
            CardState.LEARNING, CardState.RELEARNING -> scheduleLearning(card, rating, reviewedAt, elapsedDays)
            CardState.REVIEW -> scheduleReview(card, rating, reviewedAt, elapsedDays)
        }
    }

    // -------------------------------------------------------------------------
    // State-specific scheduling
    // -------------------------------------------------------------------------

    private fun scheduleNew(card: Card, rating: Rating, now: Long): SchedulingResult {
        val s = initStability(rating.value)
        val d = initDifficulty(rating.value)
        val updated = when (rating) {
            Rating.EASY -> {
                val interval = intervalDays(s)
                card.copy(
                    stability = s, difficulty = d, state = CardState.REVIEW,
                    due = now + interval.toMs(), lastReview = now,
                    reps = 1, elapsedDays = 0, scheduledDays = interval,
                )
            }
            else -> {
                val delayMs = when (rating) {
                    Rating.AGAIN -> 1L * MS_PER_MIN
                    Rating.HARD  -> 5L * MS_PER_MIN
                    else         -> 10L * MS_PER_MIN  // GOOD
                }
                card.copy(
                    stability = s, difficulty = d, state = CardState.LEARNING,
                    due = now + delayMs, lastReview = now,
                    reps = 1, elapsedDays = 0, scheduledDays = 0,
                )
            }
        }
        return SchedulingResult(updated, elapsedDays = 0)
    }

    private fun scheduleLearning(card: Card, rating: Rating, now: Long, elapsedDays: Int): SchedulingResult {
        val d = updateDifficulty(card.difficulty, rating.value)
        val s = shortTermStability(card.stability, rating.value)
        val updated = when (rating) {
            Rating.GOOD, Rating.EASY -> {
                val interval = intervalDays(s).coerceAtLeast(1)
                card.copy(
                    stability = s, difficulty = d, state = CardState.REVIEW,
                    due = now + interval.toMs(), lastReview = now,
                    reps = card.reps + 1, elapsedDays = elapsedDays, scheduledDays = interval,
                )
            }
            else -> {
                val delayMs = if (rating == Rating.AGAIN) 5L * MS_PER_MIN else 10L * MS_PER_MIN
                card.copy(
                    stability = s, difficulty = d,
                    due = now + delayMs, lastReview = now,
                    reps = card.reps + 1, elapsedDays = elapsedDays, scheduledDays = 0,
                )
            }
        }
        return SchedulingResult(updated, elapsedDays)
    }

    private fun scheduleReview(card: Card, rating: Rating, now: Long, elapsedDays: Int): SchedulingResult {
        val r = retrievability(elapsedDays.coerceAtLeast(1).toDouble(), card.stability)
        val d = updateDifficulty(card.difficulty, rating.value)
        val updated = when (rating) {
            Rating.AGAIN -> {
                val s = forgetStability(d, card.stability, r)
                card.copy(
                    stability = s, difficulty = d, state = CardState.RELEARNING,
                    due = now + 5L * MS_PER_MIN, lastReview = now,
                    reps = card.reps + 1, lapses = card.lapses + 1,
                    elapsedDays = elapsedDays, scheduledDays = 0,
                )
            }
            else -> {
                val s = recallStability(d, card.stability, r, rating.value)
                val interval = intervalDays(s).coerceAtLeast(1)
                card.copy(
                    stability = s, difficulty = d, state = CardState.REVIEW,
                    due = now + interval.toMs(), lastReview = now,
                    reps = card.reps + 1, elapsedDays = elapsedDays, scheduledDays = interval,
                )
            }
        }
        return SchedulingResult(updated, elapsedDays)
    }

    // -------------------------------------------------------------------------
    // FSRS-5 core formulas (internal for unit testing)
    // -------------------------------------------------------------------------

    /** S₀(g) = w[g-1] */
    internal fun initStability(g: Int): Double = params.w[g - 1]

    /** D₀(g) = w[4] - exp(w[5] * (g-1)) + 1, clamped to [1, 10] */
    internal fun initDifficulty(g: Int): Double =
        (params.w[4] - exp(params.w[5] * (g - 1)) + 1.0).coerceIn(1.0, 10.0)

    /** R(t, S) = (1 + FACTOR * t/S)^DECAY */
    internal fun retrievability(elapsedDays: Double, stability: Double): Double =
        (1.0 + FACTOR * elapsedDays / stability).pow(DECAY)

    /**
     * D′ = w[7]*D₀(4) + (1-w[7])*(D - w[6]*(g-3)), clamped to [1, 10].
     * Mean-reverts toward D₀(4) ≈ easy baseline, nudged by rating delta.
     */
    internal fun updateDifficulty(d: Double, g: Int): Double =
        (params.w[7] * initDifficulty(4) + (1.0 - params.w[7]) * (d - params.w[6] * (g - 3)))
            .coerceIn(1.0, 10.0)

    /**
     * Stability after successful recall.
     * S′ = S * (exp(w[8]) * (11-D) * S^(-w[9]) * (exp(w[10]*(1-R)) - 1) * hardPenalty * easyBonus + 1)
     */
    internal fun recallStability(d: Double, s: Double, r: Double, g: Int): Double {
        val hardPenalty = if (g == 2) params.w[15] else 1.0
        val easyBonus   = if (g == 4) params.w[16] else 1.0
        return s * (
            exp(params.w[8]) *
            (11.0 - d) *
            s.pow(-params.w[9]) *
            (exp(params.w[10] * (1.0 - r)) - 1.0) *
            hardPenalty * easyBonus + 1.0
        )
    }

    /**
     * Stability after forgetting (Again in Review state).
     * S′ = w[11] * D^(-w[12]) * ((S+1)^w[13] - 1) * exp(w[14]*(1-R))
     */
    internal fun forgetStability(d: Double, s: Double, r: Double): Double =
        params.w[11] * d.pow(-params.w[12]) * ((s + 1.0).pow(params.w[13]) - 1.0) * exp(params.w[14] * (1.0 - r))

    /**
     * Short-term stability update used during Learning/Relearning steps.
     * S′ = S * exp(w[17] * (g - 3 + w[18]))
     */
    internal fun shortTermStability(s: Double, g: Int): Double =
        s * exp(params.w[17] * (g - 3.0 + params.w[18]))

    /**
     * Days until retrievability drops to [FsrsParameters.retentionTarget].
     * Solving R(t,S)=r: t = S/FACTOR * (r^(1/DECAY) - 1)
     * When r=0.9: t = S exactly (elegant FSRS property).
     */
    internal fun intervalDays(stability: Double): Int {
        val r = params.retentionTarget
        return (stability / FACTOR * (r.pow(1.0 / DECAY) - 1.0)).roundToInt().coerceAtLeast(1)
    }

    companion object {
        const val DECAY = -0.5
        const val FACTOR = 19.0 / 81.0
        private const val MS_PER_DAY = 86_400_000L
        private const val MS_PER_MIN = 60_000L
    }

    private fun Int.toMs(): Long = this * MS_PER_DAY
}
