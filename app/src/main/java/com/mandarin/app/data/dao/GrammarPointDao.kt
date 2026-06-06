package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mandarin.app.data.entity.GrammarPointEntity

@Dao
interface GrammarPointDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(grammarPoints: List<GrammarPointEntity>): List<Long>

    @Query("SELECT * FROM grammar_point WHERE id = :id")
    suspend fun getById(id: Long): GrammarPointEntity?

    @Query("SELECT * FROM grammar_point WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<GrammarPointEntity>
}
