package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.mandarin.app.data.entity.FsrsParamsEntity

@Dao
interface FsrsParamsDao {

    /** Per-user weights fitted by the optimizer. Null until ~1 000 reviews logged. */
    @Query("SELECT * FROM fsrs_params WHERE user_id = :userId LIMIT 1")
    suspend fun getForUser(userId: Long): FsrsParamsEntity?

    /** Global default weights used before per-user fitting has enough data. */
    @Query("SELECT * FROM fsrs_params WHERE user_id IS NULL LIMIT 1")
    suspend fun getGlobalDefault(): FsrsParamsEntity?

    @Upsert
    suspend fun upsert(params: FsrsParamsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefault(params: FsrsParamsEntity)
}
