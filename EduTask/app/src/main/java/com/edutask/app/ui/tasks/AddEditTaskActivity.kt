package com.edutask.app.ui.tasks

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.Priority
import com.edutask.app.data.model.Task
import com.edutask.app.data.model.TaskStatus
import com.edutask.app.databinding.ActivityAddEditTaskBinding
import com.edutask.app.notification.ReminderWorker
import com.edutask.app.util.DateUtils
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTaskBinding

    private val taskRepo by lazy { (application as EduTaskApplication).taskRepository }
    private val courseRepo by lazy { (application as EduTaskApplication).courseRepository }

    private var selectedDeadlineMillis: Long = 0L
    private var selectedReminderMillis: Long = 0L
    private var selectedCourseId: Long = -1L
    private var editTaskId: Long = -1L
    private var currentEditTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editTaskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        binding.toolbar.title = if (editTaskId != -1L) getString(R.string.title_edit_task) else getString(R.string.title_add_task)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupCourseDropdown()
        setupDeadlinePicker()
        setupReminderToggle()
        setupReminderTimePicker()
        setupSaveButton()

        if (editTaskId != -1L) loadTaskForEdit()
    }

    private fun setupCourseDropdown() {
        lifecycleScope.launch {
            courseRepo.getAllCourses().collect { courses ->
                val names = courses.map { it.name }.toTypedArray()
                val adapter = android.widget.ArrayAdapter(
                    this@AddEditTaskActivity,
                    android.R.layout.simple_dropdown_item_1line,
                    names
                )
                binding.actvCourse.setAdapter(adapter)
                binding.actvCourse.setOnItemClickListener { _, _, position, _ ->
                    selectedCourseId = courses[position].id
                }
            }
        }
    }

    private fun setupDeadlinePicker() {
        binding.tilDeadline.setEndIconOnClickListener { showDeadlinePicker() }
        binding.etDeadline.setOnClickListener { showDeadlinePicker() }
    }

    private fun showDeadlinePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Pilih Tanggal Deadline")
            .build()

        datePicker.addOnPositiveButtonClickListener { dateMillis ->
            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setTitleText("Pilih Waktu Deadline")
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val totalMillis = combineDateAndTime(dateMillis, timePicker.hour, timePicker.minute)
                selectedDeadlineMillis = totalMillis
                binding.etDeadline.setText(DateUtils.formatDateTime(DateUtils.millisToIso(totalMillis)))
            }

            timePicker.show(supportFragmentManager, "time_picker")
        }

        datePicker.show(supportFragmentManager, "date_picker")
    }

    private fun setupReminderToggle() {
        binding.switchReminder.setOnCheckedChangeListener { _, checked ->
            binding.tilReminderTime.visibility = if (checked) View.VISIBLE else View.GONE
        }
    }

    private fun setupReminderTimePicker() {
        binding.tilReminderTime.setEndIconOnClickListener { showReminderTimePicker() }
        binding.etReminderTime.setOnClickListener { showReminderTimePicker() }
    }

    private fun showReminderTimePicker() {
        if (selectedDeadlineMillis == 0L) {
            binding.tilDeadline.error = getString(R.string.error_deadline_required)
            return
        }
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Pilih Tanggal Reminder")
            .build()

        datePicker.addOnPositiveButtonClickListener { dateMillis ->
            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setTitleText("Pilih Waktu Reminder")
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val totalMillis = combineDateAndTime(dateMillis, timePicker.hour, timePicker.minute)
                selectedReminderMillis = totalMillis
                binding.etReminderTime.setText(DateUtils.formatDateTime(DateUtils.millisToIso(totalMillis)))
            }

            timePicker.show(supportFragmentManager, "reminder_time")
        }

        datePicker.show(supportFragmentManager, "reminder_date")
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            if (validateForm()) saveTask()
        }
    }

    private fun validateForm(): Boolean {
        var valid = true
        if (binding.etTitle.text.isNullOrBlank()) {
            binding.tilTitle.error = getString(R.string.error_title_required)
            valid = false
        } else binding.tilTitle.error = null

        if (selectedCourseId == -1L) {
            binding.tilCourse.error = getString(R.string.error_course_required)
            valid = false
        } else binding.tilCourse.error = null

        if (selectedDeadlineMillis == 0L) {
            binding.tilDeadline.error = getString(R.string.error_deadline_required)
            valid = false
        } else binding.tilDeadline.error = null

        return valid
    }

    private fun saveTask() {
        val priority = when {
            binding.chipHigh.isChecked -> Priority.HIGH
            binding.chipLow.isChecked -> Priority.LOW
            else -> Priority.MEDIUM
        }

        val existingTask = currentEditTask
        val task = Task(
            id = if (editTaskId != -1L) editTaskId else 0,
            title = binding.etTitle.text.toString().trim(),
            description = binding.etDescription.text?.toString()?.trim() ?: "",
            courseId = selectedCourseId,
            deadline = DateUtils.millisToIso(selectedDeadlineMillis),
            priority = priority,
            status = existingTask?.status ?: TaskStatus.PENDING,
            notes = binding.etNotes.text?.toString()?.trim() ?: "",
            createdAt = existingTask?.createdAt ?: ""
        )

        lifecycleScope.launch {
            val taskId = if (editTaskId != -1L) {
                taskRepo.updateTask(task)
                editTaskId
            } else {
                taskRepo.insertTask(task)
            }

            if (binding.switchReminder.isChecked && selectedReminderMillis > 0L) {
                scheduleReminder(taskId, task.title, task.deadline)
            }

            finish()
        }
    }

    private fun scheduleReminder(taskId: Long, title: String, deadline: String) {
        val delay = selectedReminderMillis - System.currentTimeMillis()
        if (delay <= 0) return

        val data = Data.Builder()
            .putLong(ReminderWorker.KEY_TASK_ID, taskId)
            .putString(ReminderWorker.KEY_TASK_TITLE, title)
            .putString(ReminderWorker.KEY_DEADLINE, DateUtils.formatDateTime(deadline))
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("${ReminderWorker.WORK_TAG_PREFIX}$taskId")
            .build()

        WorkManager.getInstance(this).enqueue(request)
    }

    private fun loadTaskForEdit() {
        lifecycleScope.launch {
            val taskWithCourse = taskRepo.getTaskWithCourseById(editTaskId) ?: return@launch
            val task = taskWithCourse.task
            currentEditTask = task

            binding.etTitle.setText(task.title)
            binding.etDescription.setText(task.description)
            binding.etNotes.setText(task.notes)
            binding.actvCourse.setText(taskWithCourse.course?.name ?: "")
            selectedCourseId = task.courseId
            selectedDeadlineMillis = DateUtils.isoToMillis(task.deadline)
            binding.etDeadline.setText(DateUtils.formatDateTime(task.deadline))

            when (task.priority) {
                Priority.HIGH -> binding.chipHigh.isChecked = true
                Priority.LOW -> binding.chipLow.isChecked = true
                else -> binding.chipMedium.isChecked = true
            }
        }
    }

    private fun combineDateAndTime(dateMillis: Long, hour: Int, minute: Int): Long {
        val utcDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateMillis
        }

        return Calendar.getInstance().apply {
            clear()
            set(
                utcDate.get(Calendar.YEAR),
                utcDate.get(Calendar.MONTH),
                utcDate.get(Calendar.DAY_OF_MONTH),
                hour,
                minute,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
