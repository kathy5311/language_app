package com.languageapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PackDao {
    @Query("SELECT * FROM packs WHERE language = :language ORDER BY id")
    fun observeByLanguage(language: String): Flow<List<PackEntity>>

    @Query("SELECT * FROM packs WHERE language = :language ORDER BY id")
    suspend fun getByLanguage(language: String): List<PackEntity>

    @Query("SELECT * FROM packs WHERE id = :id")
    suspend fun get(id: String): PackEntity?

    @Upsert
    suspend fun upsert(pack: PackEntity)
}

@Dao
interface ReviewStateDao {
    @Query("SELECT * FROM review_states")
    fun observeAll(): Flow<List<ReviewStateEntity>>

    @Query("SELECT * FROM review_states")
    suspend fun getAll(): List<ReviewStateEntity>

    @Query("SELECT * FROM review_states WHERE itemId = :itemId")
    suspend fun get(itemId: String): ReviewStateEntity?

    @Upsert
    suspend fun upsert(state: ReviewStateEntity)
}

@Dao
interface AttemptDao {
    @Insert
    suspend fun insert(attempt: AttemptEntity)

    @Query("SELECT DISTINCT epochDay FROM attempts ORDER BY epochDay DESC")
    fun observeStudyDays(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM attempts WHERE language = :language AND epochDay = :epochDay")
    fun observeCountOn(language: String, epochDay: Long): Flow<Int>
}
