package com.mandarin.fsrs

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.roundToInt

class FsrsTest {

    private val fsrs = Fsrs()

    // -------------------------------------------------------------------------
    // New card
    // -------------------------------------------------------------------------

    @Test
    fun newCardAgainGoesToLearning() {
        val result = fsrs.schedule(Card.new(), Rating.AGAIN, reviewedAt = 0L)
        assertEquals(CardState.LEARNING, result.card.state)
        // ~1 min delay
        assertTrue(result.card.due in 30_000L..120_000L)
        assertEquals(1, result.card.reps)
        assertEquals(0, result.card.lapses)
    }

    @Test
    fun newCardHardGoesToLearning() {
        val result = fsrs.schedule(Card.new(), Rating.HARD, reviewedAt = 0L)
        assertEquals(CardState.LEARNING, result.card.state)
        // ~5 min delay
        assertTrue(result.card.due in 4 * 60_000L..6 * 60_000L)
    }

    @Test
    fun newCardGoodGoesToLearning() {
        val result = fsrs.schedule(Card.new(), Rating.GOOD, reviewedAt = 0L)
        assertEquals(CardState.LEARNING, result.card.state)
        // ~10 min delay
        assertTrue(result.card.due in 9 * 60_000L..11 * 60_000L)
    }

    @Test
    fun newCardEasyGoesDirectlyToReview() {
        val result = fsrs.schedule(Card.new(), Rating.EASY, reviewedAt = 0L)
        assertEquals(CardState.REVIEW, result.card.state)
        assertTrue("Interval should be at least 1 day", result.card.scheduledDays >= 1)
        // Easy initial stability is w[3] = 15.47, so interval ≈ 15 days
        assertTrue(result.card.scheduledDays >= 10)
    }

    @Test
    fun newCardInitialisesStabilityFromWeights() {
        for (rating in Rating.entries) {
            val result = fsrs.schedule(Card.new(), rating, reviewedAt = 0L)
            assertEquals(
                "Stability for $rating should match w[${rating.value - 1}]",
                fsrs.params.w[rating.value - 1],
                result.card.stability,
                1e-9,
            )
        }
    }

    @Test
    fun newCardDifficultyInRange() {
        for (rating in Rating.entries) {
            val result = fsrs.schedule(Card.new(), rating, reviewedAt = 0L)
            assertTrue(
                "Difficulty for $rating should be in [1,10]",
                result.card.difficulty in 1.0..10.0,
            )
        }
    }

    // -------------------------------------------------------------------------
    // Review card
    // -------------------------------------------------------------------------

    @Test
    fun reviewGoodIncreasesStability() {
        val card = reviewCard(stability = 10.0)
        val result = fsrs.schedule(card, Rating.GOOD, reviewedAt = 0L)
        assertEquals(CardState.REVIEW, result.card.state)
        assertTrue(
            "Stability should increase after Good recall",
            result.card.stability > card.stability,
        )
    }

    @Test
    fun reviewEasyIncreasesStabilityMoreThanGood() {
        val card = reviewCard(stability = 10.0)
        val goodS  = fsrs.schedule(card, Rating.GOOD, reviewedAt = 0L).card.stability
        val easyS  = fsrs.schedule(card, Rating.EASY, reviewedAt = 0L).card.stability
        assertTrue("Easy should produce higher stability than Good", easyS > goodS)
    }

    @Test
    fun reviewHardIncreasesStabilityLessThanGood() {
        val card = reviewCard(stability = 10.0)
        val hardS = fsrs.schedule(card, Rating.HARD, reviewedAt = 0L).card.stability
        val goodS = fsrs.schedule(card, Rating.GOOD, reviewedAt = 0L).card.stability
        assertTrue("Hard should produce lower stability than Good", hardS < goodS)
    }

    @Test
    fun reviewAgainCreatesRelearningWithLapse() {
        val card = reviewCard(stability = 10.0)
        val result = fsrs.schedule(card, Rating.AGAIN, reviewedAt = 0L)
        assertEquals(CardState.RELEARNING, result.card.state)
        assertEquals(card.lapses + 1, result.card.lapses)
        assertTrue(
            "Forget stability should be less than original",
            result.card.stability < card.stability,
        )
        // Due in ~5 minutes
        assertTrue(result.card.due in 4 * 60_000L..6 * 60_000L)
    }

    // -------------------------------------------------------------------------
    // Core formula unit tests
    // -------------------------------------------------------------------------

    @Test
    fun retrievabilityAtZeroIsOne() {
        assertEquals(1.0, fsrs.retrievability(0.0, 10.0), 1e-9)
    }

    @Test
    fun retrievabilityDecreasesWithTime() {
        val r10 = fsrs.retrievability(10.0, 10.0)
        val r20 = fsrs.retrievability(20.0, 10.0)
        assertTrue("Retrievability should decrease over time", r20 < r10)
    }

    @Test
    fun retrievabilityAtStabilityEqualsRetentionTarget() {
        // When t == S, R should equal retentionTarget (0.9 by default)
        val s = 20.0
        val r = fsrs.retrievability(s, s)
        assertEquals(fsrs.params.retentionTarget, r, 1e-6)
    }

    @Test
    fun intervalDaysEqualsStabilityAtDefaultRetention() {
        // When retentionTarget = 0.9, intervalDays(S) = round(S)
        val stability = 20.0
        assertEquals(stability.roundToInt(), fsrs.intervalDays(stability))
    }

    @Test
    fun intervalDaysAtLeastOne() {
        assertEquals(1, fsrs.intervalDays(0.01))
    }

    @Test
    fun initDifficultyBoundedForAllRatings() {
        for (g in 1..4) {
            val d = fsrs.initDifficulty(g)
            assertTrue("D for g=$g should be in [1,10]: was $d", d in 1.0..10.0)
        }
    }

    @Test
    fun initDifficultyDecreasesWithHigherRating() {
        // Higher rating (easier recall) → lower difficulty
        val dAgain = fsrs.initDifficulty(1)
        val dEasy  = fsrs.initDifficulty(4)
        assertTrue("Again should produce higher difficulty than Easy", dAgain > dEasy)
    }

    @Test
    fun shortTermStabilityIncreasesForGood() {
        val s = 5.0
        assertTrue(fsrs.shortTermStability(s, 3) > s)
    }

    @Test
    fun shortTermStabilityDecreasesForAgain() {
        val s = 5.0
        assertTrue(fsrs.shortTermStability(s, 1) < s)
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun reviewCard(stability: Double, difficulty: Double = 5.0): Card = Card(
        stability = stability,
        difficulty = difficulty,
        state = CardState.REVIEW,
        due = 0L,
        lastReview = -10L * 86_400_000L, // 10 days ago
        reps = 5,
        lapses = 0,
        elapsedDays = 10,
        scheduledDays = 10,
    )
}
