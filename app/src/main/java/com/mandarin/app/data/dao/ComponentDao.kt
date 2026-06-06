package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mandarin.app.data.entity.ComponentEntity

@Dao
interface ComponentDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(components: List<ComponentEntity>): List<Long>

    @Query("SELECT * FROM component WHERE id = :id")
    suspend fun getById(id: Long): ComponentEntity?

    @Query("SELECT * FROM component WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<ComponentEntity>
}
