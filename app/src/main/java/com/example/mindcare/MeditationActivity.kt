package com.example.mindcare

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Locale

class MeditationActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var fabPlayPause: FloatingActionButton
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrentTime: TextView
    private lateinit var tvTotalTime: TextView
    private lateinit var pulseView: View
    private var pulseAnimator: ObjectAnimator? = null
    
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
        }
        window.statusBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        
        setContentView(R.layout.activity_meditation)

        val appBarLayout = findViewById<AppBarLayout>(R.id.appBarLayout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            appBarLayout.updatePadding(top = systemBars.top)
            insets
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        fabPlayPause = findViewById(R.id.fabPlayPause)
        seekBar = findViewById(R.id.meditationSlider)
        tvCurrentTime = findViewById(R.id.tvCurrentTime)
        tvTotalTime = findViewById(R.id.tvTotalTime)
        pulseView = findViewById(R.id.pulseView)

        setupMediaPlayer()
        setupPulseAnimation()

        findViewById<View>(R.id.playButtonContainer).setOnClickListener {
            togglePlayback()
        }

        fabPlayPause.setOnClickListener {
            togglePlayback()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(p0: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.let {
                        val duration = it.duration
                        if (duration > 0) {
                            val msec = (progress.toFloat() / 100 * duration).toInt()
                            tvCurrentTime.text = formatTime(msec)
                        }
                    }
                }
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {}

            override fun onStopTrackingTouch(p0: SeekBar?) {
                mediaPlayer?.let {
                    val duration = it.duration
                    if (duration > 0) {
                        val msec = (seekBar.progress.toFloat() / 100 * duration).toInt()
                        it.seekTo(msec)
                    }
                }
            }
        })

        updateUILoop()
    }

    private fun setupPulseAnimation() {
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
            pulseView,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.8f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.8f),
            PropertyValuesHolder.ofFloat(View.ALPHA, 0.6f, 0f)
        ).apply {
            duration = 2500
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
        }
    }

    private fun startPulse() {
        pulseView.visibility = View.VISIBLE
        pulseAnimator?.start()
    }

    private fun stopPulse() {
        pulseAnimator?.cancel()
        pulseView.alpha = 0f
    }

    private fun togglePlayback() {
        if (mediaPlayer == null) {
            Toast.makeText(this, "Audio file not found", Toast.LENGTH_LONG).show()
            return
        }
        
        if (mediaPlayer?.isPlaying == true) {
            pauseMeditation()
        } else {
            playMeditation()
        }
    }

    private fun setupMediaPlayer() {
        try {
            val resId = resources.getIdentifier("meditation_audio", "raw", packageName)
            if (resId != 0) {
                mediaPlayer = MediaPlayer.create(this, resId)
                mediaPlayer?.let {
                    tvTotalTime.text = formatTime(it.duration)
                    it.setOnCompletionListener {
                        pauseMeditation()
                        seekBar.progress = 0
                        tvCurrentTime.text = "00:00"
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playMeditation() {
        mediaPlayer?.start()
        fabPlayPause.setImageResource(R.drawable.ic_pause)
        startPulse()
    }

    private fun pauseMeditation() {
        mediaPlayer?.pause()
        fabPlayPause.setImageResource(R.drawable.ic_play_arrow)
        stopPulse()
    }

    private fun updateUILoop() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                val currentPos = it.currentPosition
                val duration = it.duration
                
                if (duration > 0) {
                    val progress = (currentPos.toFloat() / duration.toFloat()) * 100
                    seekBar.progress = progress.toInt()
                    tvCurrentTime.text = formatTime(currentPos)
                    tvTotalTime.text = formatTime(duration)
                }
            }
        }
        handler.postDelayed({ updateUILoop() }, 1000)
    }

    private fun formatTime(milliseconds: Int): String {
        val secondsTotal = milliseconds / 1000
        val minutes = secondsTotal / 60
        val seconds = secondsTotal % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        pulseAnimator?.cancel()
        handler.removeCallbacksAndMessages(null)
    }
}