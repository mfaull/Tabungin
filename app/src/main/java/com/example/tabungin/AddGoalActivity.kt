package com.example.tabungin

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddGoalActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var etTitle: EditText
    private lateinit var etTarget: EditText
    private lateinit var etDate: EditText // Input Tanggal Mulai
    private lateinit var etNotes: EditText
    private lateinit var rgNominal: RadioGroup
    private lateinit var tvEstimatedDate: TextView
    private lateinit var btnSave: Button

    private var selectedNominal: Long = 0
    private var startDateMillis: Long = System.currentTimeMillis() // Default hari ini
    private var calculatedDeadlineString: String = "" // Ini yang disimpan ke DB
    private var goalIdToEdit: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_goal)

        db = AppDatabase.getDatabase(this)

        // Init View
        etTitle = findViewById(R.id.et_goal_title)
        etTarget = findViewById(R.id.et_goal_target)
        etDate = findViewById(R.id.et_goal_date)
        etNotes = findViewById(R.id.et_goal_notes)
        rgNominal = findViewById(R.id.rg_nominal)
        tvEstimatedDate = findViewById(R.id.tv_estimated_date)
        btnSave = findViewById(R.id.btn_save_goal)

        // Set Default Tanggal Mulai ke Hari Ini di UI
        val displayFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        etDate.setText(displayFormat.format(startDateMillis))

        // 1. Logic Pilih Tanggal Mulai
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val cal = Calendar.getInstance()
                cal.set(year, month, day)
                startDateMillis = cal.timeInMillis

                // Update UI Tanggal Mulai
                etDate.setText(displayFormat.format(cal.time))

                // Hitung Ulang Estimasi Selesai
                calculateCompletionDate()
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        // 2. Logic Pilih Nominal
        rgNominal.setOnCheckedChangeListener { _, checkedId ->
            selectedNominal = when (checkedId) {
                R.id.rb_10k -> 10000
                R.id.rb_20k -> 20000
                R.id.rb_50k -> 50000
                else -> 0
            }
            calculateCompletionDate()
        }

        // 3. Logic Input Target
        etTarget.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calculateCompletionDate() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 4. Mode Edit
        goalIdToEdit = intent.getIntExtra("GOAL_ID", 0)
        if (goalIdToEdit != 0) {
            btnSave.text = "Update Goal"
            loadGoalData(goalIdToEdit)
        }

        // 5. Simpan
        btnSave.setOnClickListener {
            saveGoal()
        }
    }

    private fun calculateCompletionDate() {
        val targetStr = etTarget.text.toString()

        if (targetStr.isNotEmpty() && selectedNominal > 0) {
            try {
                val target = targetStr.toLong()

                // Hitung Durasi (Target / Nominal)
                var daysRequired = (target + selectedNominal - 1) / selectedNominal
                if (daysRequired <= 0) daysRequired = 1

                // Hitung Tanggal Selesai = Tanggal Mulai + Durasi
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = startDateMillis // Pakai tanggal yang dipilih user
                calendar.add(Calendar.DAY_OF_YEAR, daysRequired.toInt())

                // Tampilkan Estimasi
                val displayFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                tvEstimatedDate.text = "${displayFormat.format(calendar.time)} (${daysRequired} Hari)"

                // Simpan Format DB
                val dbFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                calculatedDeadlineString = dbFormat.format(calendar.time)

            } catch (e: Exception) {
                tvEstimatedDate.text = "-"
            }
        } else {
            tvEstimatedDate.text = "-"
        }
    }

    private fun loadGoalData(id: Int) {
        lifecycleScope.launch {
            val goal = db.goalDao().getGoalById(id)
            if (goal != null) {
                etTitle.setText(goal.title)
                etTarget.setText(goal.targetAmount.toString())
                etNotes.setText(goal.notes)

                // Load Tanggal Selesai (Disini agak trik, karena kita simpan deadline)
                // Sebaiknya di Edit mode, start date diasumsikan hari ini atau
                // kita hitung balik startdate = deadline - durasi.
                // Untuk simpelnya, saat edit, start date kita set ke hari ini saja agar user hitung ulang.

                when (goal.dailyNominal) {
                    10000L -> rgNominal.check(R.id.rb_10k)
                    20000L -> rgNominal.check(R.id.rb_20k)
                    50000L -> rgNominal.check(R.id.rb_50k)
                }
                calculateCompletionDate()
            }
        }
    }

    private fun saveGoal() {
        val title = etTitle.text.toString()
        val targetStr = etTarget.text.toString()
        val notes = etNotes.text.toString()

        if (title.isEmpty() || targetStr.isEmpty() || selectedNominal == 0L || calculatedDeadlineString.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show()
            return
        }

        val target = targetStr.toLong()

        lifecycleScope.launch {
            if (goalIdToEdit == 0) {
                val newGoal = GoalEntity(
                    title = title,
                    targetAmount = target,
                    dailyNominal = selectedNominal,
                    deadline = calculatedDeadlineString, // Simpan Tanggal Selesai
                    notes = notes,
                    savedAmount = 0
                )
                db.goalDao().insertGoal(newGoal)
            } else {
                val oldGoal = db.goalDao().getGoalById(goalIdToEdit)
                if (oldGoal != null) {
                    val updatedGoal = oldGoal.copy(
                        title = title,
                        targetAmount = target,
                        dailyNominal = selectedNominal,
                        deadline = calculatedDeadlineString,
                        notes = notes
                    )
                    db.goalDao().updateGoal(updatedGoal)
                }
            }
            Toast.makeText(this@AddGoalActivity, "Goal Tersimpan!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}