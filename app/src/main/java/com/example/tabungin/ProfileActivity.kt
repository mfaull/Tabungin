package com.example.tabungin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var imgAvatar: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView

    // Ambil Foto (Simple)
    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imgAvatar.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        db = AppDatabase.getDatabase(this)

        // Init View
        imgAvatar = findViewById(R.id.img_avatar)
        tvName = findViewById(R.id.tv_name)
        tvEmail = findViewById(R.id.tv_email)
        val btnEdit = findViewById<Button>(R.id.btn_edit_profil)

        // Pastikan ID ini ada di XML Anda, atau aplikasi akan crash (NullPointer)
        val tvTotalCount = findViewById<TextView>(R.id.tv_total_count)
        val tvCompletedCount = findViewById<TextView>(R.id.tv_completed_count)
        val btnLogout = findViewById<TextView>(R.id.btn_logout_text)

        // 1. CEK SIAPA YANG LOGIN (SharedPreferences)
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val loggedInEmail = sharedPref.getString("logged_in_email", null)

        if (loggedInEmail == null) {
            // Jika tidak ada sesi, lempar ke Login
            redirectToLogin()
        } else {
            // Jika ada sesi, ambil data user dari DB berdasarkan email
            lifecycleScope.launch {
                db.userDao().getUserByEmail(loggedInEmail).collect { user ->
                    if (user != null) {
                        tvName.text = user.name
                        tvEmail.text = user.email
                    }
                }
            }
        }

        // 2. Statistik Goal (Tetap sama)
        lifecycleScope.launch {
            db.goalDao().getTotalGoalsCount().collect { count ->
                tvTotalCount.text = "$count Goals"
            }
        }
        lifecycleScope.launch {
            db.goalDao().getCompletedGoalsCount().collect { count ->
                tvCompletedCount.text = "$count Terwujud"
            }
        }

        // 3. Logic Tombol
        imgAvatar.setOnClickListener { getContent.launch("image/*") }

        btnEdit.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        btnLogout.setOnClickListener {
            // Hapus Sesi saat Logout
            sharedPref.edit().clear().apply()
            redirectToLogin()
        }

        setupNavigation()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupNavigation() {
        val navHome = findViewById<ImageView>(R.id.nav_home)
        val navAdd = findViewById<ImageView>(R.id.nav_add)

        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        navAdd.setOnClickListener {
            startActivity(Intent(this, AddGoalActivity::class.java))
        }
    }
}