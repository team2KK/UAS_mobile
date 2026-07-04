package com.edutask.app.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.databinding.ItemUpcomingDeadlineBinding
import com.edutask.app.util.DateUtils

class UpcomingTaskAdapter(
    private val onItemClick: (TaskWithCourse) -> Unit
) : ListAdapter<TaskWithCourse, UpcomingTaskAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemUpcomingDeadlineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TaskWithCourse) {
            binding.tvTaskTitle.text = item.task.title
            binding.tvCourseName.text = item.course?.name ?: "—"
            binding.tvDeadlineTime.text = DateUtils.getCountdownLabel(item.task.deadline)

            val color = try {
                Color.parseColor(item.course?.colorHex ?: "#4F46E5")
            } catch (e: Exception) {
                Color.parseColor("#4F46E5")
            }
            binding.courseColorBar.setBackgroundColor(color)

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUpcomingDeadlineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class DiffCallback : DiffUtil.ItemCallback<TaskWithCourse>() {
        override fun areItemsTheSame(oldItem: TaskWithCourse, newItem: TaskWithCourse) =
            oldItem.task.id == newItem.task.id
        override fun areContentsTheSame(oldItem: TaskWithCourse, newItem: TaskWithCourse) =
            oldItem == newItem
    }
}
