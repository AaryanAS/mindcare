package com.example.mindcare

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MindfulBreathingActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var isSessionActive = false
    private val handler = Handler(Looper.getMainLooper())
    
    private lateinit var vBreathingCircle: View
    private lateinit var tvStatus: TextView
    private lateinit var btnStart: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
            setContentView(R.layout.activity_mindful_breathing)

            val rootLayout = findViewById<View>(R.id.root_layout)
            if (rootLayout != null) {
                ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
                    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                    insets
                }
            }

            val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            toolbar?.setNavigationOnClickListener { finish() }

            vBreathingCircle = findViewById(R.id.vBreathingCircle)
            tvStatus = findViewById(R.id.tvStatus)
            btnStart = findViewById(R.id.btnStart)

            setupMediaPlayer()

            btnStart.setOnClickListener {
                if (isSessionActive) {
                    stopSession()
                } else {
                    startSession()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error starting session", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupMediaPlayer() {
        try {
            val resId = resources.getIdentifier("meditation_audio", "raw", packageName)
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(this, resId)
                mediaPlayer?.isLooping = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startSession() {
        if (mediaPlayer == null) {
            Toast.makeText(this, "Audio file not found in res/raw", Toast.LENGTH_SHORT).show()
        }
        
        isSessionActive = true
        btnStart.text = "Stop Session"
        mediaPlayer?.start()
        startInhale()
    }

    private fun stopSession() {
        isSessionActive = false
        btnStart.text = "Start Session"
        mediaPlayer?.pause()
        mediaPlayer?.seekTo(0)
        vBreathingCircle.clearAnimation()
        tvStatus.text = "Session Stopped"
    }

    private fun startInhale() {
        if (!isSessionActive) return
        tvStatus.text = "Inhale..."
        val inhale = ScaleAnimation(
            1f, 3f, 1f, 3f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 4000
            fillAfter = true
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {}
                override fun onAnimationEnd(animation: Animation?) { startHoldIn() }
                override fun onAnimationRepeat(animation: Animation?) {}
            })
        }
        vBreathingCircle.startAnimation(inhale)
    }

    private fun startHoldIn() {
        if (!isSessionActive) return
        tvStatus.text = "Hold..."
        handler.postDelayed({ startExhale() }, 4000)
    }

    private fun startExhale() {
        if (!isSessionActive) return
        tvStatus.text = "Exhale..."
        val exhale = ScaleAnimation(
            3f, 1f, 3f, 1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 4000
            fillAfter = true
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {}
                override fun onAnimationEnd(animation: Animation?) { startHoldOut() }
                override fun onAnimationRepeat(animation: Animation?) {}
            })
        }
        vBreathingCircle.startAnimation(exhale)
    }

    private fun startHoldOut() {
        if (!isSessionActive) return
        tvStatus.text = "Hold..."
        handler.postDelayed({ startInhale() }, 4000)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        handler.removeCallbacksAndMessages(null)
    }
}