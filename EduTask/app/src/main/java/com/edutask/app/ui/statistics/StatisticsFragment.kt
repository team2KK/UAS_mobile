package com.edutask.app.ui.statistics

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.databinding.FragmentStatisticsBinding
import com.google.android.material.progressindicator.LinearProgressIndicator

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StatisticsViewModel by viewModels {
        val app = requireActivity().application as EduTaskApplication
        StatisticsViewModelFactory(app.taskRepository, app.courseRepository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeStats()
    }

    private fun observeStats() {
        viewModel.stats.observe(viewLifecycleOwner) { stats ->
            binding.progressCompletion.progress = stats.completionPercent
            binding.tvCompletionPercent.text = "${stats.completionPercent}%"
            binding.tvTotalCount.text = stats.total.toString()
            binding.tvActiveCount.text = stats.active.toString()
            binding.tvCompletedCount.text = stats.completed.toString()
            binding.tvOverdueCount.text = stats.overdue.toString()

            val total = stats.total.coerceAtLeast(1)
            binding.progressHigh.progress = (stats.highCount * 100 / total)
            binding.tvHighCount.text = stats.highCount.toString()
            binding.progressMedium.progress = (stats.mediumCount * 100 / total)
            binding.tvMediumCount.text = stats.mediumCount.toString()
            binding.progressLow.progress = (stats.lowCount * 100 / total)
            binding.tvLowCount.text = stats.lowCount.toString()

            renderCourseStats(stats.courseStats, total)
        }
    }

    private fun renderCourseStats(courseStats: List<CourseStatItem>, totalTasks: Int) {
        binding.courseProgressContainer.removeAllViews()
        if (courseStats.isEmpty()) {
            val empty = TextView(requireContext()).apply {
                text = getString(R.string.label_no_courses)
                setTextColor(resources.getColor(R.color.text_secondary, null))
                textSize = 13f
            }
            binding.courseProgressContainer.addView(empty)
            return
        }

        courseStats.forEach { item ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 0, 0, resources.getDimensionPixelSize(R.dimen.spacing_sm))
            }

            val labelRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
            }

            val courseName = TextView(requireContext()).apply {
                text = item.courseName
                setTextColor(resources.getColor(R.color.text_primary, null))
                textSize = 13f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val countLabel = TextView(requireContext()).apply {
                text = "${item.completed}/${item.total}"
                setTextColor(resources.getColor(R.color.text_secondary, null))
                textSize = 12f
            }

            labelRow.addView(courseName)
            labelRow.addView(countLabel)

            val progress = LinearProgressIndicator(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    resources.getDimensionPixelSize(R.dimen.spacing_sm)
                ).also { it.topMargin = 6 }
                max = item.total.coerceAtLeast(1)
                setProgressCompat(item.completed, false)
                val color = try { Color.parseColor(item.colorHex) } catch (e: Exception) { resources.getColor(R.color.primary, null) }
                setIndicatorColor(color)
                trackCornerRadius = 4
            }

            row.addView(labelRow)
            row.addView(progress)
            binding.courseProgressContainer.addView(row)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
