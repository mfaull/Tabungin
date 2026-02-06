package com.example.tabungin

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class UserEntity(
    // Ubah ke autoGenerate = true agar bisa simpan banyak user (Miftah, Budi, dll)
    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,

    val name: String,
    val email: String,

    // TAMBAHAN WAJIB: Kolom password
    val password: String
)