package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mandarin.app.data.entity.LearnableType
import com.mandarin.app.data.entity.PrerequisiteEntity

@Dao
interface PrerequisiteDao {

    /**
     * All prerequisites required before [learnableId] of [type] can be introduced.
     */
    @Query("""
        SELECT * FROM prerequisite
        WHERE learnable_type = :type AND learnable_id = :learnableId
    """)
    suspend fun getPrerequisites(type: LearnableType, learnableId: Long): List<PrerequisiteEntity>

    /**
     * Batch fetch: all prerequisite edges for a given type and a set of ids.
     * Used to check prerequisite completion for a batch of NEW candidates without N queries.
     */
    @Query("""
        SELECT * FROM prerequisite
        WHERE learnable_type = :type AND learnable_id IN (:ids)
    """)
    suspend fun getPrerequisitesBatch(type: LearnableType, ids: List<Long>): List<PrerequisiteEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(prerequisites: List<PrerequisiteEntity>)
}
