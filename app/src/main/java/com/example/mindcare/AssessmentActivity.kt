package com.example.mindcare

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import com.example.mindcare.data.AppDatabase
import com.example.mindcare.data.AssessmentResult
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

class AssessmentActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var tvQuestionCount: TextView
    private lateinit var tvCurrentQuestion: TextView
    private lateinit var rgOptions: RadioGroup
    private lateinit var btnNext: Button
    private lateinit var progressIndicator: LinearProgressIndicator
    
    private lateinit var llQuestionContainer: LinearLayout
    private lateinit var llResultContainer: LinearLayout
    private lateinit var tvRiskLevel: TextView
    private lateinit var tvSuggestion: TextView
    private lateinit var btnResultAction: Button

    private val questions = listOf(
        R.string.q_interest,
        R.string.q_depressed,
        R.string.q_sleep,
        R.string.q_energy,
        R.string.q_appetite,
        R.string.q_failure,
        R.string.q_focus,
        R.string.q_moving,
        R.string.q_nervous,
        R.string.q_worrying,
        R.string.q_too_much_worry,
        R.string.q_trouble_relaxing,
        R.string.q_restless,
        R.string.q_irritable,
        R.string.q_afraid
    )

    private var currentQuestionIndex = 0
    private var totalScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_assessment)

        database = AppDatabase.getDatabase(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
        val nsvAssessment = findViewById<NestedScrollView>(R.id.nsvAssessment)

        ViewCompat.setOnApplyWindowInsetsListener(appBarLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        toolbar.setNavigationOnClickListener { finish() }

        // Dynamic Top Bar Logic
        nsvAssessment?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
            if (scrollY > 20) {
                appBarLayout?.setBackgroundColor(ContextCompat.getColor(this, R.color.brand_primary))
                toolbar?.setTitleTextColor(Color.WHITE)
                toolbar?.setNavigationIconTint(Color.WHITE)
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
            } else {
                appBarLayout?.setBackgroundColor(Color.TRANSPARENT)
                toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.text_main))
                toolbar?.setNavigationIconTint(ContextCompat.getColor(this, R.color.text_main))
                WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
            }
        })

        // Initialize Views
        tvQuestionCount = findViewById(R.id.tvQuestionCount)
        tvCurrentQuestion = findViewById(R.id.tvCurrentQuestion)
        rgOptions = findViewById(R.id.rgOptions)
        btnNext = findViewById(R.id.btnNext)
        progressIndicator = findViewById(R.id.progressAssessment)
        
        llQuestionContainer = findViewById(R.id.llQuestionContainer)
        llResultContainer = findViewById(R.id.llResultContainer)
        tvRiskLevel = findViewById(R.id.tvRiskLevel)
        tvSuggestion = findViewById(R.id.tvSuggestion)
        btnResultAction = findViewById(R.id.btnResultAction)

        displayQuestion()

        btnNext.setOnClickListener {
            val selectedId = rgOptions.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedButton = rgOptions.findViewById<RadioButton>(selectedId)
            val score = rgOptions.indexOfChild(selectedButton)
            totalScore += score

            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
                displayQuestion()
            } else {
                saveAndShowResult()
            }
        }

        btnResultAction.setOnClickListener {
            finish()
        }
    }

    private fun displayQuestion() {
        // Simple fade-out/in animation logic
        llQuestionContainer.animate().alpha(0f).setDuration(150).withEndAction {
            rgOptions.clearCheck()
            val questionResId = questions[currentQuestionIndex]
            tvCurrentQuestion.setText(questionResId)
            
            val progress = ((currentQuestionIndex + 1) * 100) / questions.size
            progressIndicator.setProgress(progress, true)
            
            tvQuestionCount.text = "Question ${currentQuestionIndex + 1} of ${questions.size}"
            
            if (currentQuestionIndex == questions.size - 1) {
                btnNext.text = "See Results"
            } else {
                btnNext.text = "Next Question"
            }
            llQuestionContainer.animate().alpha(1f).setDuration(150).start()
        }.start()
    }

    private fun saveAndShowResult() {
        val riskLevel: String
        val suggestion: String
        val colorRes: Int

        // Scoring thresholds for 15 questions (Max score 45)
        when {
            totalScore <= 10 -> {
                riskLevel = getString(R.string.risk_low)
                suggestion = getString(R.string.suggestion_low)
                colorRes = R.color.mood_excellent
            }
            totalScore <= 20 -> {
                riskLevel = getString(R.string.risk_moderate)
                suggestion = getString(R.string.suggestion_moderate)
                colorRes = R.color.mood_neutral
            }
            totalScore <= 30 -> {
                riskLevel = getString(R.string.risk_high)
                suggestion = getString(R.string.suggestion_high)
                colorRes = R.color.mood_bad
            }
            else -> {
                riskLevel = getString(R.string.risk_very_high)
                suggestion = getString(R.string.suggestion_severe)
                colorRes = R.color.mood_terrible
            }
        }

        val result = AssessmentResult(
            date = System.currentTimeMillis(),
            score = totalScore,
            riskLevel = riskLevel,
            category = "Comprehensive"
        )

        lifecycleScope.launch {
            try {
                database.assessmentDao().insert(result)
                showResultUI(riskLevel, suggestion, colorRes)
            } catch (e: Exception) {
                Toast.makeText(this@AssessmentActivity, "Error saving result", Toast.LENGTH_SHORT).show()
                showResultUI(riskLevel, suggestion, colorRes)
            }
        }
    }

    private fun showResultUI(riskLevel: String, suggestion: String, colorRes: Int) {
        val color = ContextCompat.getColor(this, colorRes)
        
        llQuestionContainer.visibility = View.GONE
        llResultContainer.visibility = View.VISIBLE
        progressIndicator.visibility = View.GONE
        
        tvRiskLevel.text = riskLevel
        tvRiskLevel.setTextColor(color)
        tvSuggestion.text = suggestion
        
        findViewById<View>(R.id.ivResultIcon)?.backgroundTintList = ColorStateList.valueOf(color)
    }
}
