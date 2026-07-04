package com.edutask.app.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.edutask.app.R
import com.edutask.app.databinding.ActivityOnboardingBinding
import com.edutask.app.ui.main.MainActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val pages = listOf(
        OnboardingPage("📚", "Kelola Tugas Kuliah", "Catat semua tugasmu dalam satu tempat. Atur prioritas dan pantau progres dengan mudah."),
        OnboardingPage("⏰", "Jangan Sampai Terlambat", "Aktifkan reminder otomatis dan terima notifikasi sebelum deadline tugasmu tiba."),
        OnboardingPage("📊", "Pantau Progressmu", "Lihat statistik penyelesaian tugas dan tingkatkan produktivitas belajarmu setiap hari.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupButtons()
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = OnboardingAdapter(pages)
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
                val isLast = position == pages.size - 1
                binding.btnNext.text = if (isLast) getString(R.string.btn_get_started) else getString(R.string.btn_next)
            }
        })
    }

    private fun updateDots(position: Int) {
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3)
        val activeColor = getColor(R.color.primary)
        val inactiveColor = getColor(R.color.outline)
        dots.forEachIndexed { i, dot ->
            dot.backgroundTintList = android.content.res.ColorStateList.valueOf(
                if (i == position) activeColor else inactiveColor
            )
        }
    }

    private fun setupButtons() {
        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                finishOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun finishOnboarding() {
        getSharedPreferences("edutask_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_first_launch", false)
            .apply()

        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
