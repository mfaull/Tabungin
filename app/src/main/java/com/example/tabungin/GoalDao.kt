package com.example.tabungin

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    // Ambil 1 goal berdasarkan ID (Untuk Fitur Edit)
    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getGoalById(id: Int): GoalEntity?

    // UPDATE: Ambil SEMUA goal yang belum selesai, urut dari yang paling baru
    // Hapus 'LIMIT 1' agar semua data muncul
    @Query("SELECT * FROM goals WHERE isCompleted = 0 ORDER BY id DESC")
    fun getAllActiveGoals(): Flow<List<GoalEntity>>

    // Statistik Profil
    @Query("SELECT COUNT(*) FROM goals")
    fun getTotalGoalsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM goals WHERE savedAmount >= targetAmount")
    fun getCompletedGoalsCount(): Flow<Int>

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoalById(id: Int)
}