package com.example.tabungin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var rvGoals: RecyclerView
    private lateinit var goalAdapter: GoalAdapter
    private lateinit var tvEmptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)

        // Init UI
        val tvGreeting = findViewById<TextView>(R.id.tv_greeting_name)
        val tvDateHeader = findViewById<TextView>(R.id.tv_current_date)
        val btnAbout = findViewById<ImageView>(R.id.btn_about) // Pastikan ID ini ada di XML main
        rvGoals = findViewById(R.id.rv_goals)
        tvEmptyState = findViewById(R.id.tv_empty_state)

        // Setup RecyclerView
        goalAdapter = GoalAdapter(
            goals = ArrayList(),
            onCheckInClick = { goal -> handleCheckIn(goal) },
            onEditClick = { goal ->
                val intent = Intent(this, AddGoalActivity::class.java)
                intent.putExtra("GOAL_ID", goal.id)
                startActivity(intent)
            },
            onDeleteClick = { goal -> handleDelete(goal) }
        )
        rvGoals.layoutManager = LinearLayoutManager(this)
        rvGoals.adapter = goalAdapter

        // Set Tanggal Header
        val dateFormatId = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        tvDateHeader.text = dateFormatId.format(Date())

        // --- BAGIAN INI DIPERBAIKI (Load User Data) ---
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val loggedInEmail = sharedPref.getString("logged_in_email", null)

        if (loggedInEmail != null) {
            lifecycleScope.launch {
                // Ambil data user berdasarkan email login
                db.userDao().getUserByEmail(loggedInEmail).collect { user ->
                    tvGreeting.text = if (user != null) "Hi ${user.name}" else "Hi User"
                }
            }
        } else {
            tvGreeting.text = "Hi Tamu"
        }
        // ---------------------------------------------

        // Load ALL Goals
        lifecycleScope.launch {
            db.goalDao().getAllActiveGoals().collect { listGoals ->
                if (listGoals.isEmpty()) {
                    rvGoals.visibility = View.GONE
                    tvEmptyState.visibility = View.VISIBLE
                } else {
                    rvGoals.visibility = View.VISIBLE
                    tvEmptyState.visibility = View.GONE
                    goalAdapter.updateData(listGoals)
                }
            }
        }

        setupNavigation()
    }

    private fun handleCheckIn(goal: GoalEntity) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Update saldo
        val newAmount = goal.savedAmount + goal.dailyNominal
        val updatedGoal = goal.copy(
            savedAmount = newAmount,
            lastCheckInDate = todayStr
        )

        lifecycleScope.launch {
            db.goalDao().updateGoal(updatedGoal)
            Toast.makeText(this@MainActivity, "Yey! Nabung ${goal.dailyNominal} berhasil!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleDelete(goal: GoalEntity) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Goal")
            .setMessage("Yakin ingin menghapus goal '${goal.title}'?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    db.goalDao().deleteGoalById(goal.id)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupNavigation() {
        val navAdd = findViewById<ImageView>(R.id.nav_add)
        val navUser = findViewById<ImageView>(R.id.nav_user)

        // Cek dulu apakah btn_about ada di XML agar tidak error null pointer
        val btnAbout = findViewById<ImageView>(R.id.btn_about)
        btnAbout?.setOnClickListener { startActivity(Intent(this, AboutActivity::class.java)) }

        navAdd.setOnClickListener { startActivity(Intent(this, AddGoalActivity::class.java)) }
        navUser.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
    }
}