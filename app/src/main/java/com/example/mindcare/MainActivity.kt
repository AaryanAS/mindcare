package com.example.mindcare

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcare.data.AppDatabase
import com.example.mindcare.data.JournalEntry
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var adapter: JournalAdapter

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
            setContentView(R.layout.activity_main)

            val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
            val nsvMain = findViewById<NestedScrollView>(R.id.nsvMain)
            val mainView = findViewById<View>(R.id.main)
            
            if (mainView != null) {
                ViewCompat.setOnApplyWindowInsetsListener(mainView) { _, insets ->
                    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    appBarLayout?.updatePadding(top = systemBars.top)
                    mainView.updatePadding(bottom = systemBars.bottom)
                    insets
                }
            }

            updateGreeting()

            nsvMain?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
                if (scrollY > 20) {
                    appBarLayout?.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
                    appBarLayout?.elevation = 2f
                    WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
                } else {
                    appBarLayout?.setBackgroundColor(Color.TRANSPARENT)
                    appBarLayout?.elevation = 0f
                }
            })

            database = AppDatabase.getDatabase(this)
            setupRecyclerView()
            observeReflections()
            setupMoodSelection()
            setupFeatureCards()
            
            findViewById<TextView>(R.id.btnViewReport)?.setOnClickListener {
                performClickHaptic()
                startActivity(Intent(this, MoodInsightsActivity::class.java))
            }

            findViewById<TextView>(R.id.tvViewAll)?.setOnClickListener {
                performClickHaptic()
                startActivity(Intent(this, MoodInsightsActivity::class.java))
            }

        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }

    private fun performClickHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(15, 40))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(15)
        }
    }

    private fun updateGreeting() {
        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        
        val greetingRes = when (hour) {
            in 0..11 -> R.string.greeting_morning
            in 12..16 -> R.string.greeting_afternoon
            in 17..20 -> R.string.greeting_evening
            else -> R.string.greeting_night
        }
        
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        val displayName = if (user == null || user.isAnonymous) {
            "Guest"
        } else {
            // Try to get name from Firestore if it's a registered user
            // For now, we'll use a placeholder or the email prefix if display name is null
            user.displayName ?: user.email?.substringBefore("@") ?: "User"
        }
        
        tvGreeting?.text = getString(greetingRes, displayName)
        
        // If it's a registered user, we could fetch the name from Firestore
        if (user != null && !user.isAnonymous) {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val name = document.getString("name")
                        if (!name.isNullOrEmpty()) {
                            tvGreeting?.text = getString(greetingRes, name)
                        }
                    }
                }
        }
    }

    private fun setupRecyclerView() {
        val rvReflections = findViewById<RecyclerView>(R.id.rvReflections)
        adapter = JournalAdapter()
        rvReflections.layoutManager = LinearLayoutManager(this)
        rvReflections.adapter = adapter
    }

    private fun observeReflections() {
        lifecycleScope.launch {
            database.journalDao().getAllEntries().collectLatest { entries ->
                adapter.submitList(entries)
                updateDailyInsight(entries)
                calculateAndDisplayStreak(entries)
            }
        }
    }

    private fun calculateAndDisplayStreak(entries: List<JournalEntry>) {
        // Streaks removed
    }

    private fun updateDailyInsight(entries: List<JournalEntry>) {
        val cardInsight = findViewById<MaterialCardView>(R.id.cardWeeklyInsight)
        if (entries.isEmpty()) {
            cardInsight?.visibility = View.GONE
            return
        }

        cardInsight?.visibility = View.VISIBLE
        val lastEntry = entries.first()
        val tvWeeklyStat = findViewById<TextView>(R.id.tvWeeklyStat)
        val ivHeroIcon = findViewById<ImageView>(R.id.ivHeroIcon)

        when (lastEntry.mood.lowercase()) {
            "great", "excellent" -> {
                tvWeeklyStat?.text = getString(R.string.insight_excellent)
                ivHeroIcon?.setImageResource(R.drawable.ic_mood_very_happy)
            }
            "bad", "terrible", "anxious", "awful" -> {
                tvWeeklyStat?.text = getString(R.string.insight_bad)
                ivHeroIcon?.setImageResource(R.drawable.ic_mood_sad)
            }
            else -> {
                tvWeeklyStat?.text = getString(R.string.insight_neutral)
                ivHeroIcon?.setImageResource(R.drawable.ic_mood_neutral)
            }
        }
    }

    private fun setupFeatureCards() {
        findViewById<View>(R.id.cardMindfulness)?.setOnClickListener {
            performClickHaptic()
            startActivity(Intent(this, MindfulnessActivity::class.java))
        }
        
        findViewById<View>(R.id.cardDailyTips)?.setOnClickListener {
            performClickHaptic()
            startActivity(Intent(this, AwarenessActivity::class.java))
        }
        
        findViewById<View>(R.id.cardAssessments)?.setOnClickListener {
            performClickHaptic()
            startActivity(Intent(this, AssessmentActivity::class.java))
        }
        
        findViewById<View>(R.id.cardEmergency)?.setOnClickListener {
            performClickHaptic()
            startActivity(Intent(this, EmergencyActivity::class.java))
        }
    }

    private fun setupMoodSelection() {
        setupMoodItem(findViewById(R.id.moodExcellent), R.color.mood_5, "Great", R.drawable.ic_mood_very_happy)
        setupMoodItem(findViewById(R.id.moodGood), R.color.mood_4, "Good", R.drawable.ic_mood_happy)
        setupMoodItem(findViewById(R.id.moodNeutral), R.color.mood_3, "Okay", R.drawable.ic_mood_neutral)
        setupMoodItem(findViewById(R.id.moodBad), R.color.mood_2, "Bad", R.drawable.ic_mood_sad)
        setupMoodItem(findViewById(R.id.moodTerrible), R.color.mood_1, "Awful", R.drawable.ic_mood_awful)
    }

    private fun setupMoodItem(view: View, colorRes: Int, mood: String, iconRes: Int) {
        val icon = view.findViewById<ImageView>(R.id.ivMoodIcon)
        val label = view.findViewById<TextView>(R.id.tvMoodLabel)
        val glow = view.findViewById<View>(R.id.vMoodGlow)
        val card = view.findViewById<MaterialCardView>(R.id.cvMoodCircle)
        
        val color = ContextCompat.getColor(this, colorRes)
        
        icon?.setImageResource(iconRes)
        icon?.imageTintList = ColorStateList.valueOf(color)
        
        // Soft aura glow effect
        glow?.backgroundTintList = ColorStateList.valueOf(color)
        glow?.alpha = 0.15f

        label?.text = mood
        
        view.setOnClickListener { 
            performClickHaptic()
            
            // Selection Animation
            view.animate().scaleX(1.15f).scaleY(1.15f).setDuration(150).withEndAction {
                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
            }.start()
            
            glow?.animate()?.alpha(0.6f)?.setDuration(150)?.withEndAction {
                glow.animate().alpha(0.15f).setDuration(150).start()
            }?.start()

            val intent = Intent(this, MoodLoggingActivity::class.java)
            intent.putExtra("MOOD", mood)
            startActivity(intent)
        }
    }
}
