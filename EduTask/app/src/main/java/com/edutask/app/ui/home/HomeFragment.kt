package com.edutask.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.databinding.FragmentHomeBinding
import com.edutask.app.ui.tasks.AddEditTaskActivity
import com.edutask.app.ui.tasks.TaskDetailActivity
import com.edutask.app.util.DateUtils
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory((requireActivity().application as EduTaskApplication).taskRepository)
    }

    private lateinit var upcomingAdapter: UpcomingTaskAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGreeting()
        setupUpcomingList()
        observeViewModel()
    }

    private fun setupGreeting() {
        val prefs = requireActivity().getSharedPreferences("edutask_prefs", android.content.Context.MODE_PRIVATE)
        val name = prefs.getString("user_name", "Mahasiswa") ?: "Mahasiswa"

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> getString(R.string.greeting_morning)
            hour < 17 -> getString(R.string.greeting_afternoon)
            else -> getString(R.string.greeting_evening)
        }
        binding.tvUserName.text = name
        binding.tvDate.text = DateUtils.formatDate(DateUtils.nowIso())
    }

    private fun setupUpcomingList() {
        upcomingAdapter = UpcomingTaskAdapter { taskWithCourse ->
            val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskWithCourse.task.id)
            }
            startActivity(intent)
        }

        binding.upcomingDeadlineContainer.addView(
            androidx.recyclerview.widget.RecyclerView(requireContext()).apply {
                adapter = upcomingAdapter
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            }
        )
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.todayDeadlines.collect { tasks ->
                        upcomingAdapter.submitList(tasks)
                        binding.tvNoDeadlines.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                launch {
                    viewModel.recentTasks.collect { tasks ->
                        val recent = tasks.take(3)
                        binding.recentTasksContainer.removeAllViews()
                        if (recent.isEmpty()) return@collect
                        val inflater = LayoutInflater.from(requireContext())
                        recent.forEach { item ->
                            val itemView = com.edutask.app.databinding.ItemTaskCardBinding.inflate(inflater, binding.recentTasksContainer, false)
                            itemView.tvTitle.text = item.task.title
                            itemView.tvDeadlineFull.text = DateUtils.formatDateTime(item.task.deadline)
                            itemView.tvDeadlineRelative.text = DateUtils.getCountdownLabel(item.task.deadline)
                            itemView.root.setOnClickListener {
                                val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                                    putExtra(TaskDetailActivity.EXTRA_TASK_ID, item.task.id)
                                }
                                startActivity(intent)
                            }
                            binding.recentTasksContainer.addView(itemView.root)
                        }
                    }
                }
            }
        }

        viewModel.statsState.observe(viewLifecycleOwner) { stats ->
            binding.progressRing.progress = stats.completionPercent
            binding.tvProgressPercent.text = "${stats.completionPercent}%"
            binding.tvTaskSummary.text = getString(R.string.task_count_label, stats.completed, stats.total)
        }

        binding.btnSeeAll.setOnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                R.id.bottomNav
            )?.selectedItemId = R.id.tasksFragment
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
