package com.edutask.app.ui.tasks

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.edutask.app.R
import com.edutask.app.data.model.Priority
import com.edutask.app.data.model.TaskStatus
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.databinding.ItemTaskCardBinding
import com.edutask.app.util.DateUtils
import com.edutask.app.util.hexToColor

class TaskAdapter(
    private val onItemClick: (TaskWithCourse) -> Unit
) : ListAdapter<TaskWithCourse, TaskAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemTaskCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TaskWithCourse) {
            val task = item.task
            val course = item.course

            binding.tvTitle.text = task.title
            binding.tvDeadlineFull.text = DateUtils.formatDateTime(task.deadline)
            binding.tvDeadlineRelative.text = DateUtils.getCountdownLabel(task.deadline)

            val priorityColor = when (task.priority) {
                Priority.HIGH -> binding.root.context.getColor(R.color.priority_high)
                Priority.MEDIUM -> binding.root.context.getColor(R.color.priority_medium)
                Priority.LOW -> binding.root.context.getColor(R.color.priority_low)
            }
            binding.priorityBar.setBackgroundColor(priorityColor)

            binding.chipCourse.text = course?.name ?: "—"
            if (course != null) {
                val courseColor = try { Color.parseColor(course.colorHex) } catch (e: Exception) { priorityColor }
                binding.chipCourse.chipBackgroundColor = android.content.res.ColorStateList.valueOf(courseColor)
                binding.chipCourse.setTextColor(Color.WHITE)
            }

            binding.chipPriority.text = "${task.priority.emoji()} ${task.priority.label()}"

            if (task.status == TaskStatus.COMPLETED) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.alpha = 0.5f
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.alpha = 1f
            }

            if (DateUtils.isOverdue(task.deadline) && task.status != TaskStatus.COMPLETED) {
                binding.tvDeadlineRelative.setTextColor(priorityColor)
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaskCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    private class DiffCallback : DiffUtil.ItemCallback<TaskWithCourse>() {
        override fun areItemsTheSame(a: TaskWithCourse, b: TaskWithCourse) = a.task.id == b.task.id
        override fun areContentsTheSame(a: TaskWithCourse, b: TaskWithCourse) = a == b
    }
}
