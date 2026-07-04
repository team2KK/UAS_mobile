package com.edutask.app.ui.tasks

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.TaskWithCourse
import com.edutask.app.databinding.FragmentTaskListPageBinding
import com.edutask.app.databinding.FragmentTasksBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    val viewModel: TasksViewModel by viewModels {
        TasksViewModelFactory((requireActivity().application as EduTaskApplication).taskRepository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewPager()
        setupSearch()
        setupFab()
    }

    private fun setupViewPager() {
        val tabs = listOf(
            getString(R.string.tab_all) to viewModel.allTasks,
            getString(R.string.tab_active) to viewModel.activeTasks,
            getString(R.string.tab_completed) to viewModel.completedTasks
        )

        binding.tasksViewPager.adapter = object : androidx.viewpager2.adapter.FragmentStateAdapter(this) {
            override fun getItemCount() = tabs.size
            override fun createFragment(position: Int): Fragment =
                TaskListPageFragment.newInstance(position)
        }

        TabLayoutMediator(binding.tabLayout, binding.tasksViewPager) { tab, position ->
            tab.text = tabs[position].first
        }.attach()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditTaskActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class TaskListPageFragment : Fragment() {

    private var _binding: FragmentTaskListPageBinding? = null
    private val binding get() = _binding!!

    private val pageIndex: Int by lazy { arguments?.getInt(ARG_PAGE_INDEX, 0) ?: 0 }

    private lateinit var adapter: TaskAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTaskListPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeTasks()
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter { taskWithCourse ->
            val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskWithCourse.task.id)
            }
            startActivity(intent)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@TaskListPageFragment.adapter
        }
    }

    private fun observeTasks() {
        val parentFragment = parentFragment as? TasksFragment ?: return
        val tasksFlow: StateFlow<List<TaskWithCourse>> = when (pageIndex) {
            0 -> parentFragment.viewModel.allTasks
            1 -> parentFragment.viewModel.activeTasks
            2 -> parentFragment.viewModel.completedTasks
            else -> parentFragment.viewModel.allTasks
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                tasksFlow.collect { tasks ->
                    adapter.submitList(tasks)
                    binding.emptyStateLayout.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                    binding.recyclerView.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PAGE_INDEX = "page_index"

        fun newInstance(pageIndex: Int) = TaskListPageFragment().apply {
            arguments = Bundle().apply { putInt(ARG_PAGE_INDEX, pageIndex) }
        }
    }
}
