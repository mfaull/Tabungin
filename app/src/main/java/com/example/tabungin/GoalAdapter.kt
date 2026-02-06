package com.example.tabungin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class GoalAdapter(
    private val goals: MutableList<GoalEntity>, // MutableList agar data bisa diubah
    private val onCheckInClick: (GoalEntity) -> Unit,
    private val onEditClick: (GoalEntity) -> Unit,
    private val onDeleteClick: (GoalEntity) -> Unit
) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {

    class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tv_goal_title)
        val tvTarget: TextView = itemView.findViewById(R.id.tv_goal_target)
        val tvDeadline: TextView = itemView.findViewById(R.id.tv_deadline_info)
        val tvSaved: TextView = itemView.findViewById(R.id.tv_saved_amount)
        val tvDaily: TextView = itemView.findViewById(R.id.tv_daily_nominal)
        val btnCheckIn: AppCompatButton = itemView.findViewById(R.id.btn_check_in)
        val btnEdit: AppCompatButton = itemView.findViewById(R.id.btn_edit)
        val btnDelete: AppCompatButton = itemView.findViewById(R.id.btn_delete)

        // LIST 5 KOTAK
        val frames = listOf<FrameLayout>(
            itemView.findViewById(R.id.frame_day_1),
            itemView.findViewById(R.id.frame_day_2),
            itemView.findViewById(R.id.frame_day_3),
            itemView.findViewById(R.id.frame_day_4),
            itemView.findViewById(R.id.frame_day_5)
        )
        // LIST 5 TEXT TANGGAL
        val dateTexts = listOf<TextView>(
            itemView.findViewById(R.id.tv_date_1),
            itemView.findViewById(R.id.tv_date_2),
            itemView.findViewById(R.id.tv_date_3),
            itemView.findViewById(R.id.tv_date_4),
            itemView.findViewById(R.id.tv_date_5)
        )
        // LIST 5 ICON AIR
        val waterIcons = listOf<ImageView>(
            itemView.findViewById(R.id.img_water_1),
            itemView.findViewById(R.id.img_water_2),
            itemView.findViewById(R.id.img_water_3),
            itemView.findViewById(R.id.img_water_4),
            itemView.findViewById(R.id.img_water_5)
        )
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        val context = holder.itemView.context
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0

        // 1. Set Data Utama
        holder.tvTitle.text = goal.title
        holder.tvTarget.text = numberFormat.format(goal.targetAmount)
        holder.tvSaved.text = "Terkumpul: ${numberFormat.format(goal.savedAmount)}"
        holder.tvDaily.text = "Nabung harian: ${numberFormat.format(goal.dailyNominal)}"

        // 2. Hitung Deadline
        val remainingAmount = goal.targetAmount - goal.savedAmount
        if (remainingAmount <= 0) {
            holder.tvDeadline.text = "Status: Terpenuhi! 🎉"
            holder.tvDeadline.setTextColor(ContextCompat.getColor(context, R.color.blue_link))
        } else {
            val daily = if (goal.dailyNominal > 0) goal.dailyNominal else 1L
            val daysNeeded = (remainingAmount / daily).toInt()
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, daysNeeded)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            holder.tvDeadline.text = "Estimasi selesai: ${dateFormat.format(calendar.time)}"
            holder.tvDeadline.setTextColor(ContextCompat.getColor(context, R.color.black_text))
        }

        // 3. LOGIKA 5 KOTAK
        val fullDateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayOnlyFormatter = SimpleDateFormat("dd", Locale.getDefault())
        val todayStr = fullDateFormatter.format(Date())

        // Start Date Logic
        val startDateStr = goal.startDate ?: todayStr
        val calendar = Calendar.getInstance()
        try {
            calendar.time = fullDateFormatter.parse(startDateStr) as Date
        } catch (e: Exception) {
            calendar.time = Date()
        }

        for (i in 0 until 5) {
            val dateInLoop = calendar.time
            val dateInLoopStr = fullDateFormatter.format(dateInLoop)

            holder.dateTexts[i].text = dayOnlyFormatter.format(dateInLoop)
            holder.dateTexts[i].setTypeface(null, android.graphics.Typeface.NORMAL)
            holder.waterIcons[i].visibility = View.GONE // Reset

            if (dateInLoopStr == todayStr) {
                // HARI INI
                if (goal.lastCheckInDate == todayStr) {
                    // SUDAH CHECKIN
                    holder.frames[i].backgroundTintList = ContextCompat.getColorStateList(context, R.color.white_card)
                    holder.waterIcons[i].visibility = View.VISIBLE
                    holder.dateTexts[i].setTextColor(ContextCompat.getColor(context, R.color.blue_link))
                    holder.dateTexts[i].setTypeface(null, android.graphics.Typeface.BOLD)
                } else {
                    // BELUM CHECKIN
                    holder.frames[i].backgroundTintList = ContextCompat.getColorStateList(context, R.color.white_card)
                    holder.dateTexts[i].setTextColor(ContextCompat.getColor(context, R.color.black_text))
                }
            } else if (dateInLoop.before(Date()) && dateInLoopStr != todayStr) {
                // MASA LALU
                holder.frames[i].backgroundTintList = ContextCompat.getColorStateList(context, R.color.grey_item_bg)
                holder.dateTexts[i].setTextColor(ContextCompat.getColor(context, R.color.grey_placeholder))
            } else {
                // MASA DEPAN
                holder.frames[i].backgroundTintList = ContextCompat.getColorStateList(context, R.color.grey_input_background)
                holder.dateTexts[i].setTextColor(ContextCompat.getColor(context, R.color.black_text))
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        // 4. TOMBOL CHECK IN
        if (goal.lastCheckInDate == todayStr) {
            holder.btnCheckIn.text = "Sudah Nabung!"
            holder.btnCheckIn.isEnabled = false
            holder.btnCheckIn.backgroundTintList = ContextCompat.getColorStateList(context, R.color.grey_placeholder)
        } else {
            holder.btnCheckIn.text = "Nabung Hari Ini!"
            holder.btnCheckIn.isEnabled = true
            holder.btnCheckIn.backgroundTintList = ContextCompat.getColorStateList(context, R.color.blue_link)
        }

        holder.btnCheckIn.setOnClickListener { onCheckInClick(goal) }
        holder.btnEdit.setOnClickListener { onEditClick(goal) }
        holder.btnDelete.setOnClickListener { onDeleteClick(goal) }
    }

    override fun getItemCount(): Int = goals.size

    // --- FUNGSI INI YANG SEBELUMNYA HILANG ---
    fun updateData(newGoals: List<GoalEntity>) {
        goals.clear()
        goals.addAll(newGoals)
        notifyDataSetChanged()
    }
}