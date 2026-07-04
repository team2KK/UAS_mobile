package com.edutask.app.ui.pomodoro

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.edutask.app.R
import com.edutask.app.databinding.ActivityPomodoroBinding

class PomodoroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPomodoroBinding
    private val viewModel: PomodoroViewModel by viewModels()

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPomodoroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE) ?: ""
        if (taskTitle.isNotBlank()) viewModel.setCurrentTask(taskTitle)

        observeState()
        setupControls()
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            val mins = state.secondsLeft / 60
            val secs = state.secondsLeft % 60
            binding.tvTimer.text = String.format("%02d:%02d", mins, secs)

            binding.progressTimer.max = state.totalSeconds
            binding.progressTimer.setProgressCompat(state.secondsLeft, true)

            binding.tvSessionType.text = when (state.sessionType) {
                SessionType.FOCUS -> getString(R.string.label_focus_session)
                SessionType.SHORT_BREAK -> getString(R.string.label_break_session)
            }

            val focusColor = getColor(R.color.pomodoro_focus)
            val breakColor = getColor(R.color.pomodoro_break)
            val indicatorColor = if (state.sessionType == SessionType.FOCUS) focusColor else breakColor
            binding.progressTimer.setIndicatorColor(indicatorColor)

            binding.btnPlayPause.setImageResource(
                if (state.isRunning) android.R.drawable.ic_media_pause
                else android.R.drawable.ic_media_play
            )

            binding.tvCurrentTask.text = state.currentTaskTitle.ifBlank { getString(R.string.label_no_task_selected) }
            binding.tvSessionCount.text = "${state.sessionCount} ${getString(R.string.label_sessions_today)}"
        }
    }

    private fun setupControls() {
        binding.btnPlayPause.setOnClickListener { viewModel.playPause() }
        binding.btnReset.setOnClickListener { viewModel.reset() }
        binding.btnSkip.setOnClickListener { viewModel.skip() }
        binding.btnSelectTask.setOnClickListener { finish() }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
