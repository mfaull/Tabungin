package com.example.tabungin

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText

    // Variabel penampung data lama (Password & UID) agar tidak hilang saat update
    private var currentPassword = ""
    private var currentUid = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        db = AppDatabase.getDatabase(this)

        etName = findViewById(R.id.et_edit_name)
        etEmail = findViewById(R.id.et_edit_email)
        val btnSave = findViewById<Button>(R.id.btn_save_profile)
        val btnCancel = findViewById<Button>(R.id.btn_cancel)

        // 1. AMBIL EMAIL DARI SESI (SharedPreferences)
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val loggedInEmail = sharedPref.getString("logged_in_email", null)

        if (loggedInEmail != null) {
            lifecycleScope.launch {
                // Gunakan getUserByEmail, ambil data sekali saja (.firstOrNull)
                val user = db.userDao().getUserByEmail(loggedInEmail).firstOrNull()

                if (user != null) {
                    if (etName.text.isEmpty()) etName.setText(user.name)
                    if (etEmail.text.isEmpty()) etEmail.setText(user.email)

                    // Simpan Password dan UID lama ke variabel
                    currentPassword = user.password
                    currentUid = user.uid
                }
            }
        }

        // 2. Tombol Simpan
        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            val newEmail = etEmail.text.toString().trim()

            if (newName.isEmpty() || newEmail.isEmpty()) {
                Toast.makeText(this, "Nama dan Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update UserEntity dengan data baru + password lama
            val updatedUser = UserEntity(
                uid = currentUid, // Pakai UID user yang sedang login
                name = newName,
                email = newEmail,
                password = currentPassword // Masukkan kembali password lama
            )

            lifecycleScope.launch {
                // Gunakan insertUser (yang sifatnya REPLACE)
                db.userDao().insertUser(updatedUser)

                // Update juga sesi login jika email berubah
                sharedPref.edit().putString("logged_in_email", newEmail).apply()

                Toast.makeText(this@EditProfileActivity, "Profil Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        // 3. Tombol Batal
        btnCancel.setOnClickListener {
            finish()
        }
    }
}