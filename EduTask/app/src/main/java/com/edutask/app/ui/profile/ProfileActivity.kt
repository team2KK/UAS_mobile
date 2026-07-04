package com.edutask.app.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.edutask.app.R
import com.edutask.app.databinding.ActivityProfileBinding
import com.google.android.material.snackbar.Snackbar

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val viewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory(getSharedPreferences("edutask_prefs", Context.MODE_PRIVATE))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        observeProfile()
        setupSaveButton()
    }

    private fun observeProfile() {
        viewModel.profile.observe(this) { profile ->
            if (binding.etName.text.isNullOrEmpty()) {
                binding.etName.setText(profile.name)
                binding.etNim.setText(profile.nim)
                binding.etUniversity.setText(profile.university)
                binding.etFaculty.setText(profile.faculty)
                binding.switchNotifications.isChecked = profile.notificationsEnabled
            }
            binding.tvProfileName.text = profile.name.ifBlank { getString(R.string.hint_full_name) }
            binding.tvProfileNim.text = profile.nim
        }

        viewModel.saved.observe(this) { saved ->
            if (saved) {
                Snackbar.make(binding.root, getString(R.string.profile_saved), Snackbar.LENGTH_SHORT).show()
                viewModel.resetSaved()
                finish()
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim() ?: ""
            if (name.isBlank()) {
                binding.tilName.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }
            binding.tilName.error = null
            viewModel.saveProfile(
                name = name,
                nim = binding.etNim.text?.toString()?.trim() ?: "",
                university = binding.etUniversity.text?.toString()?.trim() ?: "",
                faculty = binding.etFaculty.text?.toString()?.trim() ?: "",
                notifications = binding.switchNotifications.isChecked
            )
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
