package com.example.mindcare

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mindcare.databinding.ActivityAwarenessBinding

class AwarenessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAwarenessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAwarenessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
}