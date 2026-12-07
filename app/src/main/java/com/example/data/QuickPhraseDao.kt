package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickPhraseDao {
    @Query("SELECT * FROM quick_phrases ORDER BY id ASC")
    fun getAllPhrases(): Flow<List<QuickPhrase>>

    @Query("SELECT * FROM quick_phrases WHERE category = :category ORDER BY id ASC")
    fun getPhrasesByCategory(category: String): Flow<List<QuickPhrase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhrase(phrase: QuickPhrase): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(phrases: List<QuickPhrase>)

    @Delete
    suspend fun deletePhrase(phrase: QuickPhrase)

    @Query("DELETE FROM quick_phrases WHERE isCustom = 1")
    suspend fun deleteCustomPhrases()

    @Query("DELETE FROM quick_phrases")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM quick_phrases")
    suspend fun getCount(): Int
}
