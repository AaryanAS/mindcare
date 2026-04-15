package com.example.mindcare

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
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
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.card.MaterialCardView

class MindfulnessActivity : AppCompatActivity() {

    private lateinit var categoryCards: List<MaterialCardView>
    private lateinit var activityCards: List<MaterialCardView>
    private lateinit var categoryBackgrounds: List<View>
    private lateinit var activityBackgrounds: List<View>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContentView(R.layout.activity_mindfulness)

        val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
        val nsvMain = findViewById<NestedScrollView>(R.id.nsvMain)
        val tvHeaderTitle = findViewById<TextView>(R.id.tvHeaderTitle)
        val btnMenu = findViewById<ImageView>(R.id.btnMenu)
        val btnBack = findViewById<MaterialCardView>(R.id.btnBack)
        val ivBack = findViewById<ImageView>(R.id.ivBack)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            appBarLayout.updatePadding(top = systemBars.top)
            insets
        }

        nsvMain?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
            val threshold = 40 
            if (scrollY > threshold) {
                appBarLayout?.setBackgroundColor(ContextCompat.getColor(this, R.color.lavender_primary))
                tvHeaderTitle?.setTextColor(Color.WHITE)
                btnMenu?.imageTintList = ColorStateList.valueOf(Color.WHITE)
                
                btnBack?.setCardBackgroundColor(ColorStateList.valueOf(Color.WHITE))
                btnBack?.strokeWidth = 0
                ivBack?.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.lavender_primary))
                
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
            } else {
                appBarLayout?.setBackgroundColor(Color.TRANSPARENT)
                tvHeaderTitle?.setTextColor(ContextCompat.getColor(this, R.color.text_main))
                btnMenu?.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_main))
                
                btnBack?.setCardBackgroundColor(ColorStateList.valueOf(Color.WHITE))
                btnBack?.strokeWidth = (1.5 * resources.displayMetrics.density).toInt()
                btnBack?.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.outline)))
                ivBack?.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.lavender_primary))
                
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
            }
        })

        categoryCards = listOf(
            findViewById(R.id.cardMeditation),
            findViewById(R.id.cardBreathing),
            findViewById(R.id.cardStress),
            findViewById(R.id.cardSleep)
        )

        categoryBackgrounds = listOf(
            findViewById(R.id.bgMeditation),
            findViewById(R.id.bgBreathing),
            findViewById(R.id.bgStress),
            findViewById(R.id.bgSleep)
        )

        activityCards = listOf(
            findViewById(R.id.activity1),
            findViewById(R.id.activity2),
            findViewById(R.id.activity3)
        )

        activityBackgrounds = listOf(
            findViewById(R.id.bgAct1),
            findViewById(R.id.bgAct2),
            findViewById(R.id.bgAct3)
        )

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        setupCategorySelection()
        
        // Apply initial design shadows to activity cards
        activityCards.forEach { card ->
            card.elevation = 6f
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                card.outlineSpotShadowColor = Color.parseColor("#1A000000")
                card.outlineAmbientShadowColor = Color.parseColor("#1A000000")
            }
        }
        
        selectCategory("Meditation")
    }

    private fun setupCategorySelection() {
        findViewById<MaterialCardView>(R.id.cardMeditation).setOnClickListener { selectCategory("Meditation") }
        findViewById<MaterialCardView>(R.id.cardBreathing).setOnClickListener { selectCategory("Breathing") }
        findViewById<MaterialCardView>(R.id.cardStress).setOnClickListener { selectCategory("Stress") }
        findViewById<MaterialCardView>(R.id.cardSleep).setOnClickListener { selectCategory("Sleep") }
    }

    private fun selectCategory(category: String) {
        val glowColorRes = when(category) {
            "Meditation" -> R.color.accent_purple
            "Breathing" -> R.color.mint_deep
            "Stress" -> R.color.accent_red
            "Sleep" -> R.color.mood_bad
            else -> R.color.brand_primary
        }
        val glowColor = ContextCompat.getColor(this, glowColorRes)
        
        categoryCards.forEachIndexed { index, card ->
            card.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .translationZ(2f)
                .setDuration(300)
                .start()
            
            categoryBackgrounds[index].setBackgroundResource(R.drawable.bg_glass_card_refined)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                card.outlineSpotShadowColor = Color.parseColor("#1A000000")
                card.outlineAmbientShadowColor = Color.parseColor("#1A000000")
            }
        }

        val selectedIndex = when(category) {
            "Meditation" -> 0
            "Breathing" -> 1
            "Stress" -> 2
            "Sleep" -> 3
            else -> -1
        }
        
        if (selectedIndex != -1) {
            val card = categoryCards[selectedIndex]
            val bgView = categoryBackgrounds[selectedIndex]
            
            card.animate()
                .scaleX(1.04f)
                .scaleY(1.04f)
                .translationZ(32f) // High translationZ for soft, large glow shadow
                .setDuration(350)
                .start()
            
            // Set the premium selection background
            val premiumBg = ContextCompat.getDrawable(this, R.drawable.bg_category_selected) as LayerDrawable
            val glowLayer = premiumBg.findDrawableByLayerId(R.id.selected_accent_glow)
            glowLayer?.setTint(glowColor)
            bgView.background = premiumBg
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Colored glow effect
                card.outlineSpotShadowColor = glowColor
                card.outlineAmbientShadowColor = glowColor
            }
        }

        findViewById<TextView>(R.id.tvSectionTitle).text = getString(R.string.category_activities_title, category)
        updateActivityList(category)
    }

    private fun updateActivityList(category: String) {
        when (category) {
            "Meditation" -> {
                setActivityCard(0, "Zen Morning", "10 min • Focus & Clarity", R.drawable.guided_med, R.color.lavender_light, MeditationActivity::class.java)
                hideActivityCard(1)
                hideActivityCard(2)
            }
            "Breathing" -> {
                setActivityCard(0, "Box Breathing", "5 min • 4-4-4-4 Technique", R.drawable.breathing, R.color.mint_light, BreathingActivity::class.java)
                setActivityCard(1, "Deep Calm", "8 min • Inhale-Hold-Exhale", R.drawable.breathing, R.color.mint_light, MindfulBreathingActivity::class.java)
                hideActivityCard(2)
            }
            "Stress" -> {
                setActivityCard(0, "Grounding & Relief", "Quick techniques", R.drawable.stress_rel, R.color.wellness_cream, StressReliefActivity::class.java)
                hideActivityCard(1)
                hideActivityCard(2)
            }
            "Sleep" -> {
                setActivityCard(0, "Sleep Hygiene", "5 min • Better habits tips", R.drawable.sleep, R.color.wellness_blue, SleepTipsActivity::class.java)
                hideActivityCard(1)
                hideActivityCard(2)
            }
        }
    }

    private fun hideActivityCard(index: Int) {
        if (index < activityCards.size) {
            activityCards[index].visibility = View.GONE
        }
    }

    private fun setActivityCard(index: Int, title: String, desc: String, iconRes: Int, bgRes: Int, destination: Class<*>) {
        if (index >= activityCards.size) return
        val card = activityCards[index]
        card.visibility = View.VISIBLE
        
        val tvTitle = card.findViewById<TextView>(when(index) {
            0 -> R.id.tvAct1Title
            1 -> R.id.tvAct2Title
            else -> R.id.tvAct3Title
        })
        val tvDesc = card.findViewById<TextView>(when(index) {
            0 -> R.id.tvAct1Desc
            1 -> R.id.tvAct2Desc
            else -> R.id.tvAct3Desc
        })
        val ivIcon = card.findViewById<ImageView>(when(index) {
            0 -> R.id.ivActivity1
            1 -> R.id.ivActivity2
            else -> R.id.ivActivity3
        })

        tvTitle.text = title
        tvDesc.text = desc
        ivIcon.setImageResource(iconRes)

        val containerId = when(index) {
            0 -> R.id.ivActivity1Container
            1 -> R.id.ivActivity2Container
            else -> R.id.ivActivity3Container
        }
        findViewById<MaterialCardView>(containerId)?.setCardBackgroundColor(ContextCompat.getColor(this, bgRes))
        
        card.setOnClickListener {
            startActivity(Intent(this, destination))
        }
    }
}
