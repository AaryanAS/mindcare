package com.example.mindcare

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcare.databinding.ActivityOnboardingBinding
import com.example.mindcare.databinding.ItemOnboardingBinding
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sharedPref = getSharedPreferences("mindcare_prefs", MODE_PRIVATE)
        if (sharedPref.getBoolean("onboarding_completed", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val items = listOf(
            OnboardingItem(
                "Track Your Mood",
                "Understand your emotions and patterns through simple, daily check-ins.",
                R.drawable.med,
                null
            ),
            OnboardingItem(
                "Find Your Calm",
                "Explore guided meditations and breathing exercises for a peace of mind.",
                R.drawable.onaboarding,
                null
            ),
            OnboardingItem(
                "Grow Every Day",
                "Receive tailored insights and personalized tips to improve your wellbeing.",
                R.drawable.onaboarding2,
                null
            )
        )

        val adapter = OnboardingAdapter(items)
        binding.viewPager.adapter = adapter

        // Setup Page Indicators
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == items.size - 1) {
                    binding.btnNext.text = "Get Started"
                } else {
                    binding.btnNext.text = "Continue"
                }
            }
        })

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < items.size - 1) {
                binding.viewPager.currentItem += 1
            } else {
                completeOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener {
            completeOnboarding()
        }
    }

    private fun completeOnboarding() {
        val sharedPref = getSharedPreferences("mindcare_prefs", MODE_PRIVATE)
        sharedPref.edit { putBoolean("onboarding_completed", true) }
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    data class OnboardingItem(val title: String, val description: String, val imageRes: Int, val lottieRes: Int?)

    class OnboardingAdapter(private val items: List<OnboardingItem>) :
        RecyclerView.Adapter<OnboardingAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemOnboardingBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemOnboardingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvTitle.text = item.title
            holder.binding.tvDescription.text = item.description
            holder.binding.ivIllustration.setImageResource(item.imageRes)
            
            // Apply scale type to ensure crop works with rounded corners
            holder.binding.ivIllustration.scaleType = ImageView.ScaleType.CENTER_CROP
            
            // Reduced opacity for "Find Your Calm" (position 1)
            if (position == 1) {
                holder.binding.ivIllustration.alpha = 0.6f
            } else {
                holder.binding.ivIllustration.alpha = 1.0f
            }

            item.lottieRes?.let {
                holder.binding.lottieAnimation.visibility = View.VISIBLE
                holder.binding.lottieAnimation.setAnimation(it)
                holder.binding.ivIllustration.visibility = View.GONE
            } ?: run {
                holder.binding.lottieAnimation.visibility = View.GONE
                holder.binding.ivIllustration.visibility = View.VISIBLE
            }
        }

        override fun getItemCount() = items.size
    }
}