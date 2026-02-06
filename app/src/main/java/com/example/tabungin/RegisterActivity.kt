package com.example.tabungin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Kita TIDAK butuh database di sini, karena belum mau simpan
        val etName = findViewById<EditText>(R.id.et_register_name)
        val etEmail = findViewById<EditText>(R.id.et_register_email)
        val etPassword = findViewById<EditText>(R.id.et_register_password)
        val btnRegister = findViewById<Button>(R.id.btn_register)
        val tvLoginLink = findViewById<TextView>(R.id.tv_login_link)

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 1. GENERATE KODE OTP
            val otpCode = Random.nextInt(1000, 9999).toString()

            // 2. KIRIM DATA KE HALAMAN VERIFIKASI (JANGAN SIMPAN DULU)
            val intent = Intent(this, VerificationActivity::class.java)

            // Masukkan data ke "koper" untuk dibawa ke halaman sebelah
            intent.putExtra("DATA_NAME", name)
            intent.putExtra("DATA_EMAIL", email)
            intent.putExtra("DATA_PASSWORD", password) // Password juga dibawa
            intent.putExtra("DATA_OTP", otpCode)

            startActivity(intent)

            // Tampilkan OTP sebentar agar tau kodenya (Simulasi)
            Toast.makeText(this, "Kode OTP dikirim: $otpCode", Toast.LENGTH_LONG).show()
        }

        tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}