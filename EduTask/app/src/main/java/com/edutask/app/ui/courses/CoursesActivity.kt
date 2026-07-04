package com.edutask.app.ui.courses

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.Course
import com.edutask.app.databinding.ActivityCoursesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class CoursesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCoursesBinding

    private val viewModel: CoursesViewModel by viewModels {
        CoursesViewModelFactory((application as EduTaskApplication).courseRepository)
    }

    private lateinit var adapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCoursesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        setupFab()
        observeCourses()
    }

    private fun setupRecyclerView() {
        adapter = CourseAdapter(
            onItemClick = { course ->
                startActivity(Intent(this, AddEditCourseActivity::class.java).apply {
                    putExtra(AddEditCourseActivity.EXTRA_COURSE_ID, course.id)
                })
            },
            onItemLongClick = { course -> showDeleteDialog(course) }
        )
        binding.recyclerCourses.apply {
            layoutManager = GridLayoutManager(this@CoursesActivity, 2)
            this.adapter = this@CoursesActivity.adapter
        }
    }

    private fun setupFab() {
        binding.fabAddCourse.setOnClickListener {
            startActivity(Intent(this, AddEditCourseActivity::class.java))
        }
    }

    private fun observeCourses() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.courses.collect { courses ->
                    adapter.submitList(courses)
                    binding.emptyStateLayout.visibility = if (courses.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                    binding.recyclerCourses.visibility = if (courses.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
                }
            }
        }
    }

    private fun showDeleteDialog(course: Course) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Mata Kuliah?")
            .setMessage("\"${course.name}\" beserta semua tugasnya akan dihapus permanen.")
            .setPositiveButton(getString(R.string.btn_confirm)) { _, _ -> viewModel.deleteCourse(course) }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
