package com.mandarin.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mandarin.app.data.entity.CharacterEntity

@Dao
interface CharacterDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(characters: List<CharacterEntity>): List<Long>

    @Query("SELECT * FROM `character` WHERE id = :id")
    suspend fun getById(id: Long): CharacterEntity?

    @Query("SELECT * FROM `character` WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<CharacterEntity>

    @Query("SELECT * FROM `character` WHERE glyph = :glyph LIMIT 1")
    suspend fun getByGlyph(glyph: String): CharacterEntity?
}
