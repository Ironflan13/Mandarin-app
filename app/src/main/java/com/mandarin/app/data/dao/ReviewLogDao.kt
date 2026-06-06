package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mandarin.app.data.entity.ReviewLogEntity

@Dao
interface ReviewLogDao {

    @Insert
    suspend fun insert(log: ReviewLogEntity): Long

    /**
     * Total reviews logged for [userId].
     * The FSRS optimizer should run once this exceeds ~1 000 to fit per-user weights.
     */
    @Query("""
        SELECT COUNT(*) FROM review_log rl
        JOIN review_state rs ON rs.id = rl.review_state_id
        WHERE rs.user_id = :userId
    """)
    suspend fun getTotalReviewCount(userId: Long): Int

    /**
     * Count of distinct items that received their first-ever review today.
     * Used to enforce [UserEntity.dailyNewTarget].
     * Uses state_before = 'NEW' to identify first reviews reliably.
     */
    @Query("""
        SELECT COUNT(DISTINCT rl.review_state_id)
        FROM review_log rl
        JOIN review_state rs ON rs.id = rl.review_state_id
        WHERE rs.user_id = :userId
          AND rl.state_before = 'NEW'
          AND rl.reviewed_at >= :dayStartMs
    """)
    suspend fun countNewIntroducedToday(userId: Long, dayStartMs: Long): Int
}
