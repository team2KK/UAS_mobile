package com.edutask.app.ui.courses

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.edutask.app.data.model.Course
import com.edutask.app.databinding.ItemCourseCardBinding
import com.edutask.app.util.toInitials

class CourseAdapter(
    private val onItemClick: (Course) -> Unit,
    private val onItemLongClick: (Course) -> Unit
) : ListAdapter<Course, CourseAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemCourseCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(course: Course) {
            val color = try { Color.parseColor(course.colorHex) } catch (e: Exception) { Color.parseColor("#4F46E5") }

            binding.colorHeader.setBackgroundColor(color)
            binding.tvCourseName.text = course.name
            binding.tvCourseCode.text = course.code.ifBlank { "—" }
            binding.tvLecturer.text = course.lecturer.ifBlank { "Dosen belum diisi" }
            binding.tvCourseInitial.text = course.name.toInitials()
            binding.chipTaskCount.text = "0 tugas"

            binding.root.setOnClickListener { onItemClick(course) }
            binding.root.setOnLongClickListener { onItemLongClick(course); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCourseCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    private class DiffCallback : DiffUtil.ItemCallback<Course>() {
        override fun areItemsTheSame(a: Course, b: Course) = a.id == b.id
        override fun areContentsTheSame(a: Course, b: Course) = a == b
    }
}
