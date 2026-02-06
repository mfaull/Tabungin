package com.example.tabungin

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditGoalActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_goal)

        val btnEdit = findViewById<Button>(R.id.btn_edit)
        val btnCancel = findViewById<Button>(R.id.btn_cancel)

        btnEdit.setOnClickListener {
            // Logika update database goals disini (mirip edit profil)
            Toast.makeText(this, "Fitur Edit Goals Berhasil", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }
}