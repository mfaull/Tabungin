package com.example.tabungin

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val targetAmount: Long,
    val savedAmount: Long = 0,  // Di Adapter sebelumnya 'currentAmount', sekarang kita pakai 'savedAmount'
    val dailyNominal: Long,     // Di Adapter sebelumnya 'dailyAmount', sekarang kita pakai 'dailyNominal'
    val deadline: String,
    val notes: String,
    val isCompleted: Boolean = false,
    val lastCheckInDate: String = "",
    val startDate: String? = null // WAJIB ADA untuk logika 5 kotak tanggal
) : Serializable