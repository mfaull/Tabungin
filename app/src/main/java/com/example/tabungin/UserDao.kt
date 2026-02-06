package com.example.tabungin

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // Gunakan REPLACE agar jika email sama tidak crash, tapi update data
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Fungsi untuk Login: Cari user berdasarkan email
    @Query("SELECT * FROM user_table WHERE email = :email LIMIT 1")
    fun getUserByEmail(email: String): Flow<UserEntity?>

    // Hapus semua user (Opsional)
    @Query("DELETE FROM user_table")
    suspend fun clearUser()
}