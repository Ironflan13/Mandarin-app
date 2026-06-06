package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mandarin.app.data.entity.SentenceEntity

@Dao
interface SentenceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(sentences: List<SentenceEntity>): List<Long>

    @Query("SELECT * FROM sentence WHERE id = :id")
    suspend fun getById(id: Long): SentenceEntity?

    @Query("SELECT * FROM sentence WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<SentenceEntity>
}
