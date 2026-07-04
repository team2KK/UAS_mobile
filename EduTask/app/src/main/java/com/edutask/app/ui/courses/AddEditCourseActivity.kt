package com.edutask.app.ui.courses

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.Course
import com.edutask.app.databinding.ActivityAddEditCourseBinding
import kotlinx.coroutines.launch

class AddEditCourseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditCourseBinding

    private val courseRepo by lazy { (application as EduTaskApplication).courseRepository }
    private var selectedColorHex = "#4F46E5"
    private var editCourseId: Long = -1L

    private val courseColors = listOf(
        "#4F46E5", "#06B6D4", "#10B981", "#F59E0B",
        "#F43F5E", "#8B5CF6", "#F97316", "#EC4899",
        "#14B8A6", "#0EA5E9", "#84CC16", "#D946EF"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditCourseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editCourseId = intent.getLongExtra(EXTRA_COURSE_ID, -1L)
        binding.toolbar.title = if (editCourseId != -1L) getString(R.string.title_edit_course) else getString(R.string.title_add_course)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupDropdowns()
        setupColorPicker()
        setupSaveButton()
        setupLivePreview()

        if (editCourseId != -1L) loadCourseForEdit()
    }

    private fun setupDropdowns() {
        val semesters = (1..8).map { "Semester $it" }
        binding.actvSemester.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, semesters))

        val sks = (1..6).map { "$it SKS" }
        binding.actvSks.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sks))
    }

    private fun setupColorPicker() {
        courseColors.forEach { colorHex ->
            val view = FrameLayout(this).apply {
                layoutParams = android.widget.GridLayout.LayoutParams().apply {
                    width = resources.getDimensionPixelSize(R.dimen.spacing_xl)
                    height = resources.getDimensionPixelSize(R.dimen.spacing_xl)
                    setMargins(8, 8, 8, 8)
                }
                setBackgroundColor(Color.parseColor(colorHex))
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(Color.parseColor(colorHex))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { selectColor(colorHex) }
            }
            binding.colorPickerGrid.addView(view)
        }
    }

    private fun selectColor(colorHex: String) {
        selectedColorHex = colorHex
        updatePreviewCard()
    }

    private fun setupLivePreview() {
        binding.etName.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { updatePreviewCard() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        binding.etCode.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { updatePreviewCard() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun updatePreviewCard() {
        val name = binding.etName.text?.toString() ?: "Nama Mata Kuliah"
        val code = binding.etCode.text?.toString() ?: "Kode MK"
        binding.tvPreviewName.text = name.ifBlank { "Nama Mata Kuliah" }
        binding.tvPreviewCode.text = code.ifBlank { "Kode MK" }
        binding.cardPreview.setCardBackgroundColor(Color.parseColor(selectedColorHex))
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim()
            if (name.isNullOrBlank()) {
                binding.tilName.error = "Nama mata kuliah tidak boleh kosong"
                return@setOnClickListener
            }
            binding.tilName.error = null

            val semesterText = binding.actvSemester.text.toString()
            val semester = semesterText.filter { it.isDigit() }.toIntOrNull() ?: 1
            val sksText = binding.actvSks.text.toString()
            val sks = sksText.filter { it.isDigit() }.toIntOrNull() ?: 3

            val course = Course(
                id = if (editCourseId != -1L) editCourseId else 0,
                name = name,
                code = binding.etCode.text?.toString()?.trim() ?: "",
                lecturer = binding.etLecturer.text?.toString()?.trim() ?: "",
                colorHex = selectedColorHex,
                semester = semester,
                sks = sks
            )

            lifecycleScope.launch {
                if (editCourseId != -1L) courseRepo.update(course)
                else courseRepo.insert(course)
                finish()
            }
        }
    }

    private fun loadCourseForEdit() {
        lifecycleScope.launch {
            val course = courseRepo.getCourseById(editCourseId) ?: return@launch
            binding.etName.setText(course.name)
            binding.etCode.setText(course.code)
            binding.etLecturer.setText(course.lecturer)
            binding.actvSemester.setText("Semester ${course.semester}", false)
            binding.actvSks.setText("${course.sks} SKS", false)
            selectedColorHex = course.colorHex
            updatePreviewCard()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_COURSE_ID = "extra_course_id"
    }
}
