package com.edutask.app.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.edutask.app.databinding.ActivitySplashBinding
import com.edutask.app.ui.main.MainActivity
import com.edutask.app.ui.onboarding.OnboardingActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animateAndNavigate()
    }

    private fun animateAndNavigate() {
        binding.contentLayout.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(700)
            .withEndAction {
                binding.root.postDelayed({ navigateNext() }, 1000)
            }
            .start()
    }

    private fun navigateNext() {
        val prefs = getSharedPreferences("edutask_prefs", MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("is_first_launch", true)

        val destination = if (isFirstLaunch) {
            OnboardingActivity::class.java
        } else {
            MainActivity::class.java
        }

        startActivity(Intent(this, destination))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
