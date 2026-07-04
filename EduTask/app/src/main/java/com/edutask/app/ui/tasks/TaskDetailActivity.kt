package com.edutask.app.ui.tasks

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.TaskStatus
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.databinding.ActivityTaskDetailBinding
import com.edutask.app.ui.pomodoro.PomodoroActivity
import com.edutask.app.util.DateUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding

    private val taskRepo by lazy { (application as EduTaskApplication).taskRepository }
    private var taskId: Long = -1L
    private var currentTaskWithCourse: TaskWithCourse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId == -1L) { finish(); return }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        loadTaskDetail()
        setupButtons()
    }

    private fun loadTaskDetail() {
        lifecycleScope.launch {
            val taskWithCourse = taskRepo.getTaskWithCourseById(taskId)
            currentTaskWithCourse = taskWithCourse
            if (taskWithCourse == null) { finish(); return@launch }

            val task = taskWithCourse.task
            val course = taskWithCourse.course

            val courseColor = try {
                Color.parseColor(course?.colorHex ?: "#4F46E5")
            } catch (e: Exception) { Color.parseColor("#4F46E5") }

            binding.headerBackground.setBackgroundColor(courseColor)
            binding.tvTaskTitle.text = task.title
            binding.tvCourseName.text = course?.name ?: "—"
            binding.tvDeadline.text = DateUtils.formatDateTime(task.deadline)
            binding.tvCountdown.text = DateUtils.getCountdownLabel(task.deadline)

            binding.chipPriority.text = "${task.priority.emoji()} ${task.priority.label()}"
            binding.chipStatus.text = task.status.label()

            if (task.description.isNotBlank()) {
                binding.tvDescription.text = task.description
            } else {
                binding.tvDescription.text = "Tidak ada deskripsi"
            }

            if (task.notes.isNotBlank()) {
                binding.cardNotes.visibility = android.view.View.VISIBLE
                binding.tvNotes.text = task.notes
            }

            updateCompleteButton(task.status)
        }
    }

    private fun setupButtons() {
        binding.btnComplete.setOnClickListener {
            val currentStatus = currentTaskWithCourse?.task?.status ?: return@setOnClickListener
            lifecycleScope.launch {
                if (currentStatus == TaskStatus.COMPLETED) {
                    taskRepo.markTaskPending(taskId)
                } else {
                    taskRepo.markTaskComplete(taskId)
                }
                loadTaskDetail()
            }
        }

        binding.btnPomodoro.setOnClickListener {
            val intent = Intent(this, PomodoroActivity::class.java).apply {
                putExtra(PomodoroActivity.EXTRA_TASK_ID, taskId)
                putExtra(PomodoroActivity.EXTRA_TASK_TITLE, currentTaskWithCourse?.task?.title)
            }
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_task_confirm_title))
                .setMessage(getString(R.string.delete_task_confirm_msg, currentTaskWithCourse?.task?.title))
                .setPositiveButton(getString(R.string.btn_confirm)) { _, _ ->
                    lifecycleScope.launch {
                        currentTaskWithCourse?.task?.let { taskRepo.deleteTask(it) }
                        finish()
                    }
                }
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show()
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    val intent = Intent(this, AddEditTaskActivity::class.java).apply {
                        putExtra(AddEditTaskActivity.EXTRA_TASK_ID, taskId)
                    }
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    private fun updateCompleteButton(status: TaskStatus) {
        binding.btnComplete.text = if (status == TaskStatus.COMPLETED) {
            getString(R.string.btn_mark_incomplete)
        } else {
            getString(R.string.btn_mark_complete)
        }
    }

    override fun onResume() {
        super.onResume()
        loadTaskDetail()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
