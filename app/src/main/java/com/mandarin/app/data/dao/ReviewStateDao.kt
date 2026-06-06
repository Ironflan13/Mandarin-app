package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.ReviewStateEntity

@Dao
interface ReviewStateDao {

    // -------------------------------------------------------------------------
    // Review queue reads
    // -------------------------------------------------------------------------

    /**
     * All items past their due date for [userId], ordered soonest-first.
     * Covers LEARNING, REVIEW, and RELEARNING states.
     */
    @Query("""
        SELECT * FROM review_state
        WHERE user_id = :userId AND due <= :nowMs AND state != 'NEW'
        ORDER BY due ASC
        LIMIT :limit
    """)
    suspend fun getDueReviews(userId: Long, nowMs: Long, limit: Int): List<ReviewStateEntity>

    /**
     * NEW items that have not yet been introduced, up to [limit].
     * Prerequisite filtering is done in the repository layer so the SQL stays simple.
     */
    @Query("""
        SELECT * FROM review_state
        WHERE user_id = :userId AND state = 'NEW'
        ORDER BY learnable_type, learnable_id
        LIMIT :limit
    """)
    suspend fun getNewItems(userId: Long, limit: Int): List<ReviewStateEntity>

    /** Count of items currently past their due date. Used for the home-screen queue badge. */
    @Query("SELECT COUNT(*) FROM review_state WHERE user_id = :userId AND due <= :nowMs AND state != 'NEW'")
    suspend fun getDueCount(userId: Long, nowMs: Long): Int

    /** Count of items still waiting to be introduced. */
    @Query("SELECT COUNT(*) FROM review_state WHERE user_id = :userId AND state = 'NEW'")
    suspend fun getNewCount(userId: Long): Int

    /** Earliest future due timestamp among all scheduled (non-NEW) items. Null if none scheduled. */
    @Query("SELECT MIN(due) FROM review_state WHERE user_id = :userId AND state != 'NEW' AND due > :nowMs")
    suspend fun getNextDueMs(userId: Long, nowMs: Long): Long?

    // -------------------------------------------------------------------------
    // Point lookups
    // -------------------------------------------------------------------------

    @Query("SELECT * FROM review_state WHERE id = :id")
    suspend fun getById(id: Long): ReviewStateEntity?

    @Query("""
        SELECT * FROM review_state
        WHERE user_id = :userId AND learnable_type = :type AND learnable_id = :learnableId
    """)
    suspend fun getByLearnable(
        userId: Long,
        type: LearnableType,
        learnableId: Long,
    ): ReviewStateEntity?

    /**
     * Batch lookup of prerequisite states. Fetches all review_state rows for a given type
     * and a set of ids so the repository can check prerequisite completion in Kotlin
     * without N individual queries.
     */
    @Query("""
        SELECT * FROM review_state
        WHERE user_id = :userId AND learnable_type = :type AND learnable_id IN (:ids)
    """)
    suspend fun getByLearnableIds(
        userId: Long,
        type: LearnableType,
        ids: List<Long>,
    ): List<ReviewStateEntity>

    // -------------------------------------------------------------------------
    // Writes
    // -------------------------------------------------------------------------

    /**
     * Insert a new ReviewState row only if one does not already exist for this
     * (user, type, id) triple. Used when seeding content so re-seeding is safe.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(states: List<ReviewStateEntity>)

    /** Persist a scheduling update after a review. */
    @Upsert
    suspend fun upsert(state: ReviewStateEntity)
}
