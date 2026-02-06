package com.example.tabungin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        // Anggap Anda menambahkan tombol back di XML dengan ID btn_back_home
        // Jika belum ada di XML, tambahkan ImageView/Button panah kiri.

        // Contoh sederhana jika ingin klik layar kembali
        val btnBack = findViewById<Button>(R.id.btn_back_manual) // Tambahkan tombol ini di XML About

        btnBack?.setOnClickListener {
            finish() // Kembali ke halaman sebelumnya
        }

        // Navigasi Bawah (Opsional, copy dari Main jika ingin tampil)
        val navHome = findViewById<ImageView>(R.id.nav_home)
        navHome?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
    }
}