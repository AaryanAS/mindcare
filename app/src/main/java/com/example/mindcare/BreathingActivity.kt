package com.example.mindcare

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class BreathingActivity : AppCompatActivity() {

    private var isBreathingActive = false
    private val handler = Handler(Looper.getMainLooper())
    
    private lateinit var cvBreathingCircle: MaterialCardView
    private lateinit var vBreathingCircle: View
    private lateinit var tvStatus: TextView
    private lateinit var tvPhaseLabel: TextView
    private lateinit var btnStart: MaterialButton
    
    private lateinit var tvInhale: TextView
    private lateinit var tvHold1: TextView
    private lateinit var tvExhale: TextView
    private lateinit var tvHold2: TextView

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_breathing)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        cvBreathingCircle = findViewById(R.id.cvBreathingCircle)
        vBreathingCircle = findViewById(R.id.vBreathingCircle)
        tvStatus = findViewById(R.id.tvStatus)
        tvPhaseLabel = findViewById(R.id.tvPhaseLabel)
        btnStart = findViewById(R.id.btnStart)
        
        tvInhale = findViewById(R.id.tvInhale)
        tvHold1 = findViewById(R.id.tvHold1)
        tvExhale = findViewById(R.id.tvExhale)
        tvHold2 = findViewById(R.id.tvHold2)

        btnStart.setOnClickListener {
            if (isBreathingActive) {
                stopBreathing()
            } else {
                startBreathing()
            }
        }
    }

    private fun startBreathing() {
        isBreathingActive = true
        btnStart.text = "Stop Session"
        tvStatus.text = "Focus on your breath"
        startBoxCycle()
    }

    private fun stopBreathing() {
        isBreathingActive = false
        btnStart.text = "Start Session"
        tvStatus.text = "Ready to start?"
        tvPhaseLabel.text = ""
        cvBreathingCircle.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(500).start()
        resetIndicators()
        handler.removeCallbacksAndMessages(null)
        vibrator.cancel()
    }

    private fun startBoxCycle() {
        if (!isBreathingActive) return
        inhalePhase()
    }

    private fun inhalePhase() {
        if (!isBreathingActive) return
        updateIndicators(tvInhale)
        tvPhaseLabel.text = "Inhale"
        
        // Gentle "Tick" at start of inhale
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        
        val scaleUp = ObjectAnimator.ofPropertyValuesHolder(
            cvBreathingCircle,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.5f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.5f)
        )
        
        AnimatorSet().apply {
            playTogether(scaleUp)
            duration = 4000
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    holdPhase1()
                }
            })
            start()
        }
    }

    private fun holdPhase1() {
        if (!isBreathingActive) return
        updateIndicators(tvHold1)
        tvPhaseLabel.text = "Hold"
        
        // Steady "Pulse" every second during hold
        for (i in 0..3) {
            handler.postDelayed({
                if (isBreathingActive) {
                    vibrator.vibrate(VibrationEffect.createOneShot(20, 50))
                }
            }, (i * 1000).toLong())
        }
        
        handler.postDelayed({
            exhalePhase()
        }, 4000)
    }

    private fun exhalePhase() {
        if (!isBreathingActive) return
        updateIndicators(tvExhale)
        tvPhaseLabel.text = "Exhale"

        // Double "Tick" to signal exhale
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        
        val scaleDown = ObjectAnimator.ofPropertyValuesHolder(
            cvBreathingCircle,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1.5f, 1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.5f, 1f)
        )
        
        AnimatorSet().apply {
            playTogether(scaleDown)
            duration = 4000
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    holdPhase2()
                }
            })
            start()
        }
    }

    private fun holdPhase2() {
        if (!isBreathingActive) return
        updateIndicators(tvHold2)
        tvPhaseLabel.text = "Hold"
        
        for (i in 0..3) {
            handler.postDelayed({
                if (isBreathingActive) {
                    vibrator.vibrate(VibrationEffect.createOneShot(20, 50))
                }
            }, (i * 1000).toLong())
        }
        
        handler.postDelayed({
            inhalePhase()
        }, 4000)
    }

    private fun updateIndicators(activeView: TextView) {
        val activeColor = getColor(R.color.brand_primary)
        val inactiveColor = getColor(R.color.text_muted)
        
        tvInhale.setTextColor(if (activeView == tvInhale) activeColor else inactiveColor)
        tvHold1.setTextColor(if (activeView == tvHold1) activeColor else inactiveColor)
        tvExhale.setTextColor(if (activeView == tvExhale) activeColor else inactiveColor)
        tvHold2.setTextColor(if (activeView == tvHold2) activeColor else inactiveColor)
    }

    private fun resetIndicators() {
        val inactiveColor = getColor(R.color.text_muted)
        tvInhale.setTextColor(inactiveColor)
        tvHold1.setTextColor(inactiveColor)
        tvExhale.setTextColor(inactiveColor)
        tvHold2.setTextColor(inactiveColor)
    }

    override fun onDestroy() {
        super.onDestroy()
        isBreathingActive = false
        handler.removeCallbacksAndMessages(null)
        vibrator.cancel()
    }
}
