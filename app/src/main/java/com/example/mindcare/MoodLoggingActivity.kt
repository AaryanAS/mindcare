package com.example.mindcare

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import com.example.mindcare.data.AppDatabase
import com.example.mindcare.data.JournalEntry
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MoodLoggingActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mood_logging)

        val mainView = findViewById<View>(R.id.main)
        val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
        val nsvMain = findViewById<NestedScrollView>(R.id.nsvMain)
        val toolbarMood = findViewById<MaterialToolbar>(R.id.toolbarMood)
        val llFooter = findViewById<View>(R.id.llFooter)

        // FIX: Account for both System Bars AND Keyboard (IME) insets
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            
            // Apply top padding for status bar
            appBarLayout?.updatePadding(top = systemBars.top)
            
            // Apply bottom padding based on keyboard height or system navigation
            val bottomPadding = if (ime.bottom > 0) ime.bottom else systemBars.bottom
            v.updatePadding(bottom = bottomPadding)
            
            insets
        }

        nsvMain?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
            val threshold = 40
            if (scrollY > threshold) {
                appBarLayout?.setBackgroundColor(ContextCompat.getColor(this, R.color.brand_primary))
                toolbarMood?.setTitleTextColor(Color.WHITE)
                toolbarMood?.setNavigationIconTint(Color.WHITE)
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
            } else {
                appBarLayout?.setBackgroundColor(Color.TRANSPARENT)
                toolbarMood?.setTitleTextColor(ContextCompat.getColor(this, R.color.text_main))
                toolbarMood?.setNavigationIconTint(ContextCompat.getColor(this, R.color.text_main))
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
            }
        })

        database = AppDatabase.getDatabase(this)

        val mood = intent.getStringExtra("MOOD") ?: "Neutral"
        val tvSelectedMood = findViewById<TextView>(R.id.tvSelectedMood)
        val ivMoodLarge = findViewById<ImageView>(R.id.ivMoodLarge)
        val vMoodGlow = findViewById<View>(R.id.vMoodGlow)
        val cvMoodLarge = findViewById<MaterialCardView>(R.id.cvMoodLarge)
        val etNote = findViewById<TextInputEditText>(R.id.etMoodNote)
        val btnSave = findViewById<Button>(R.id.btnSaveMood)
        val cgFactors = findViewById<ChipGroup>(R.id.cgFactors)

        toolbarMood.setNavigationOnClickListener { finish() }

        tvSelectedMood.text = mood
        setupMoodIcon(mood, ivMoodLarge, vMoodGlow, cvMoodLarge, btnSave)

        btnSave.setOnClickListener {
            val note = etNote.text?.toString() ?: ""
            
            val selectedTags = mutableListOf<String>()
            for (i in 0 until cgFactors.childCount) {
                val chip = cgFactors.getChildAt(i) as? Chip
                if (chip?.isChecked == true) {
                    selectedTags.add(chip.text.toString())
                }
            }
            val tagsString = selectedTags.joinToString(",")

            val entry = JournalEntry(
                date = System.currentTimeMillis(),
                mood = mood,
                note = note,
                tags = tagsString
            )

            lifecycleScope.launch {
                try {
                    database.journalDao().insert(entry)
                    Toast.makeText(this@MoodLoggingActivity, "Reflection Saved", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@MoodLoggingActivity, "Error saving", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupMoodIcon(mood: String, imageView: ImageView, glowView: View, cardView: MaterialCardView, saveButton: Button) {
        val (iconRes, colorRes) = when (mood.lowercase()) {
            "great", "excellent" -> R.drawable.ic_mood_very_happy to R.color.mood_5
            "good", "happy", "okay" -> R.drawable.ic_mood_happy to R.color.mood_4
            "neutral", "stressed" -> R.drawable.ic_mood_neutral to R.color.mood_3
            "bad", "sad" -> R.drawable.ic_mood_sad to R.color.mood_2
            "terrible", "anxious", "awful" -> R.drawable.ic_mood_awful to R.color.mood_1
            else -> R.drawable.ic_mood_neutral to R.color.mood_3
        }

        val color = ContextCompat.getColor(this, colorRes)
        imageView.setImageResource(iconRes)
        imageView.setColorFilter(Color.BLACK) 
        glowView.backgroundTintList = ColorStateList.valueOf(color)
        saveButton.backgroundTintList = ColorStateList.valueOf(color)
        saveButton.setTextColor(Color.WHITE)
        cardView.strokeColor = ContextCompat.getColor(this, R.color.mood_chip_stroke)
        cardView.strokeWidth = (2 * resources.displayMetrics.density).toInt()
    }
}
