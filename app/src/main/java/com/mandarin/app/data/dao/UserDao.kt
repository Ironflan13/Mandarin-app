package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.mandarin.app.data.entity.UserEntity
import com.mandarin.app.data.entity.UserSettingEntity

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM user WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Upsert
    suspend fun upsertSettings(settings: UserSettingEntity)

    @Query("SELECT * FROM user_setting WHERE user_id = :userId")
    suspend fun getSettings(userId: Long): UserSettingEntity?
}
