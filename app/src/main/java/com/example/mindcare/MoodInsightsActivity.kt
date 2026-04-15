package com.example.mindcare

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mindcare.data.AppDatabase
import com.example.mindcare.data.JournalEntry
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*

class MoodInsightsActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mood_insights)

        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            finish()
        }

        database = AppDatabase.getDatabase(this)
        loadMoodInsights()
    }

    private fun loadMoodInsights() {
        lifecycleScope.launch {
            val entries = database.journalDao().getAllEntries().first()
            updateUI(entries)
            updateFactorInsights(entries)
        }
    }

    private fun updateUI(entries: List<JournalEntry>) {
        val totalLogs = entries.size
        val moodCounts = entries.groupingBy { it.mood.lowercase() }.eachCount()
        val chartContainer = findViewById<LinearLayout>(R.id.llMoodChart)
        chartContainer.removeAllViews()

        data class MoodData(val keys: List<String>, val label: String, val icon: Int, val color: Int)
        val moodList = listOf(
            MoodData(listOf("great", "excellent"), "Great", R.drawable.ic_mood_very_happy, R.color.mood_5),
            MoodData(listOf("good", "happy"), "Good", R.drawable.ic_mood_happy, R.color.mood_4),
            MoodData(listOf("neutral", "okay"), "Neutral", R.drawable.ic_mood_neutral, R.color.mood_3),
            MoodData(listOf("bad", "sad"), "Bad", R.drawable.ic_mood_sad, R.color.mood_2),
            MoodData(listOf("terrible", "awful", "anxious"), "Terrible", R.drawable.ic_mood_awful, R.color.mood_1)
        )

        moodList.forEach { moodData ->
            val count = moodData.keys.sumOf { moodCounts[it] ?: 0 }
            val percentage = if (totalLogs > 0) (count * 100 / totalLogs) else 0
            
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_mood_bar, chartContainer, false)
            itemView.findViewById<TextView>(R.id.tvPercentage).text = "$percentage%"
            itemView.findViewById<TextView>(R.id.tvMoodLabel).text = moodData.label
            
            val iconView = itemView.findViewById<ImageView>(R.id.ivMoodIcon)
            iconView.setImageResource(moodData.icon)
            iconView.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, moodData.color))
            iconView.visibility = if (percentage > 0) View.VISIBLE else View.INVISIBLE
            
            val bar = itemView.findViewById<View>(R.id.vBar)
            bar.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, moodData.color))
            
            val params = bar.layoutParams as LinearLayout.LayoutParams
            val maxHeightPx = (140 * resources.displayMetrics.density).toInt()
            params.height = (maxHeightPx * (percentage / 100f)).toInt().coerceAtLeast(10)
            bar.layoutParams = params

            chartContainer.addView(itemView)
        }

        // AI Summary Logic
        val dominantCategory = moodList.maxByOrNull { moodData -> 
            moodData.keys.sumOf { moodCounts[it] ?: 0 }
        }
        
        val insightText = when {
            totalLogs == 0 -> "Start logging your moods to see personalized wellness insights here."
            dominantCategory?.label == "Great" || dominantCategory?.label == "Good" -> 
                "You're doing amazing! Your emotional health is stable. Keep doing what makes you happy."
            dominantCategory?.label == "Neutral" -> 
                "You're in a steady state. Trying a new hobby or a quick walk could boost your mood today."
            else -> "It seems like a tough period. Remember, it's okay not to be okay. Try the breathing tool or reach out to a friend."
        }
        findViewById<TextView>(R.id.tvInsightsDescription).text = insightText
    }

    private fun updateFactorInsights(entries: List<JournalEntry>) {
        val container = findViewById<LinearLayout>(R.id.llFactorInsights)
        val noDataView = findViewById<View>(R.id.tvNoFactorData)
        
        // Map factors to their associated moods
        val factorMoodMap = mutableMapOf<String, MutableList<String>>()
        
        entries.forEach { entry ->
            if (entry.tags.isNotEmpty()) {
                val tags = entry.tags.split(",")
                tags.forEach { tag ->
                    val list = factorMoodMap.getOrPut(tag) { mutableListOf() }
                    list.add(entry.mood.lowercase())
                }
            }
        }

        if (factorMoodMap.isEmpty()) {
            noDataView.visibility = View.VISIBLE
            return
        }

        noDataView.visibility = View.GONE
        container.removeAllViews()
        container.addView(noDataView) // Keep it there but hidden for future reference if needed, though we clear it next

        container.removeAllViews()

        // Analyze each factor
        factorMoodMap.forEach { (factor, moods) ->
            val dominantMood = moods.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: "unknown"
            val count = moods.size
            val percentage = (moods.count { it == dominantMood } * 100 / count)

            val rowView = LayoutInflater.from(this).inflate(R.layout.item_mood_insight_row, container, false)
            rowView.findViewById<TextView>(R.id.tvFactorName).text = factor
            rowView.findViewById<TextView>(R.id.tvFactorImpact).text = "Associated with '$dominantMood' ($percentage% of logs)"
            
            val iconView = rowView.findViewById<ImageView>(R.id.ivFactorIcon)
            val iconRes = when(factor.lowercase()) {
                "work" -> R.drawable.ic_tool_assessments
                "social" -> R.drawable.ic_mood_happy
                "sleep" -> R.drawable.ic_tool_tips
                "food" -> R.drawable.ic_mood_neutral
                else -> R.drawable.ic_tool_mindfulness
            }
            iconView.setImageResource(iconRes)

            container.addView(rowView)
        }
    }
}
