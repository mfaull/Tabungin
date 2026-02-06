package com.example.tabungin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class VerificationActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase // Perlu database di sini

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        db = AppDatabase.getDatabase(this) // Init Database

        // 1. Definisi Komponen
        // Pastikan ID ini sesuai XML Anda (et_otp_code atau et_otp_input)
        val etOtp = findViewById<EditText>(R.id.et_otp_code)
        val btnVerify = findViewById<Button>(R.id.btn_verify)
        val tvSubtitle = findViewById<TextView>(R.id.tv_subtitle)

        // 2. TANGKAP DATA dari RegisterActivity
        val name = intent.getStringExtra("DATA_NAME") ?: ""
        val email = intent.getStringExtra("DATA_EMAIL") ?: ""
        val password = intent.getStringExtra("DATA_PASSWORD") ?: ""
        val correctOtp = intent.getStringExtra("DATA_OTP") ?: ""

        // Tampilkan info email di subtitle
        tvSubtitle.text = "Masukkan kode OTP yang telah kami kirimkan ke $email"

        // Toast pembantu (Cheat sheet OTP)
        Toast.makeText(this, "OTP Anda: $correctOtp", Toast.LENGTH_LONG).show()

        // 3. Logic Tombol Verifikasi
        btnVerify.setOnClickListener {
            val inputOtp = etOtp.text.toString().trim()

            if (inputOtp.isEmpty()) {
                etOtp.error = "Masukkan kode OTP!"
                return@setOnClickListener
            }

            if (inputOtp == correctOtp) {
                // --- OTP BENAR: SAATNYA SIMPAN DATA ---

                val newUser = UserEntity(
                    name = name,
                    email = email,
                    password = password
                )

                lifecycleScope.launch {
                    // A. Simpan User ke Database
                    db.userDao().insertUser(newUser)

                    // B. Simpan Sesi Login (Agar tidak perlu login ulang)
                    val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
                    with(sharedPref.edit()) {
                        putString("logged_in_email", email)
                        apply()
                    }

                    Toast.makeText(this@VerificationActivity, "Akun Berhasil Dibuat!", Toast.LENGTH_SHORT).show()

                    // C. Masuk ke Main Activity
                    val intent = Intent(this@VerificationActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }

            } else {
                etOtp.error = "Kode OTP Salah!"
            }
        }
    }
}