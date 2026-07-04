package com.edutask.app.ui.calendar

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.edutask.app.EduTaskApplication
import com.edutask.app.R
import com.edutask.app.data.model.CalendarEvent
import com.edutask.app.data.model.EventType
import com.edutask.app.databinding.FragmentCalendarBinding
import com.edutask.app.databinding.ItemCalendarEventBinding
import com.edutask.app.util.DateUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.AdapterView

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalendarViewModel by viewModels {
        CalendarViewModelFactory((requireActivity().application as EduTaskApplication).database.calendarEventDao())
    }

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id"))

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCalendar()
        setupEventsList()
        observeSelectedDate()
        setupFab()
    }

    private fun setupCalendar() {
        binding.calendarView.setOnDateChangeListener { _, year, month, day ->
            val dateStr = String.format("%04d-%02d-%02d", year, month + 1, day)
            viewModel.setSelectedDate(dateStr)
        }
    }

    private fun setupEventsList() {
        binding.recyclerEvents.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeSelectedDate() {
        viewModel.selectedDate.observe(viewLifecycleOwner) { date ->
            val displayDate = try {
                val d = dateFormatter.parse(date)
                displayFormatter.format(d ?: Date())
            } catch (e: Exception) { date }

            binding.tvSelectedDate.text = displayDate

            viewLifecycleOwner.lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.getEventsForDate(date).collect { events ->
                        renderEvents(events)
                    }
                }
            }
        }
    }

    private fun renderEvents(events: List<CalendarEvent>) {
        if (events.isEmpty()) {
            binding.tvNoEvents.visibility = View.VISIBLE
            binding.recyclerEvents.visibility = View.GONE
            return
        }
        binding.tvNoEvents.visibility = View.GONE
        binding.recyclerEvents.visibility = View.VISIBLE

        val inflater = LayoutInflater.from(requireContext())
        binding.recyclerEvents.removeAllViews()

        val adapter = object : androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder>() {
            inner class EventHolder(val b: ItemCalendarEventBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(b.root)
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                EventHolder(ItemCalendarEventBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            override fun getItemCount() = events.size
            override fun onBindViewHolder(holder: androidx.recyclerview.widget.RecyclerView.ViewHolder, position: Int) {
                val h = holder as EventHolder
                val event = events[position]
                h.b.tvEventTitle.text = event.title
                h.b.tvEventDescription.text = event.description
                h.b.chipEventType.text = when (event.eventType) {
                    EventType.DEADLINE -> "Deadline"
                    EventType.EXAM -> "Ujian"
                    EventType.HOLIDAY -> "Libur"
                    EventType.OTHER -> "Lainnya"
                }
                val color = when (event.eventType) {
                    EventType.DEADLINE -> requireContext().getColor(R.color.event_deadline)
                    EventType.EXAM -> requireContext().getColor(R.color.event_exam)
                    EventType.HOLIDAY -> requireContext().getColor(R.color.event_holiday)
                    EventType.OTHER -> requireContext().getColor(R.color.event_other)
                }
                h.b.eventColorBar.setBackgroundColor(color)
            }
        }
        binding.recyclerEvents.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddEvent.setOnClickListener { showAddEventDialog() }
        binding.chipAddEvent.setOnClickListener { showAddEventDialog() }
    }

    private fun showAddEventDialog() {
        val types = arrayOf("Deadline", "Ujian", "Libur", "Lainnya")
        val eventTypes = arrayOf(EventType.DEADLINE, EventType.EXAM, EventType.HOLIDAY, EventType.OTHER)
        var selectedTypeIndex = 3

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, 0, pad, 0)
        }

        val titleEdit = com.google.android.material.textfield.TextInputEditText(requireContext()).apply {
            hint = "Judul event"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        val tilTitle = com.google.android.material.textfield.TextInputLayout(requireContext()).apply {
            hint = "Judul event"
            addView(titleEdit)
        }

        val typeSpinner = android.widget.Spinner(requireContext()).apply {
            adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, types)
            setSelection(3)
            onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) { selectedTypeIndex = pos }
                override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
            }
        }

        val typeLabel = android.widget.TextView(requireContext()).apply {
            text = "Tipe Event"
            setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, (4 * resources.displayMetrics.density).toInt())
            setTextColor(resources.getColor(R.color.text_secondary, null))
            textSize = 12f
        }

        container.addView(tilTitle)
        container.addView(typeLabel)
        container.addView(typeSpinner)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tambah Event")
            .setView(container)
            .setPositiveButton("Simpan") { _, _ ->
                val title = titleEdit.text?.toString()?.trim()
                if (!title.isNullOrBlank()) {
                    val event = CalendarEvent(
                        title = title,
                        eventDate = viewModel.selectedDate.value ?: DateUtils.todayDateOnly(),
                        eventType = eventTypes[selectedTypeIndex],
                        createdAt = DateUtils.nowIso()
                    )
                    lifecycleScope.launch {
                        (requireActivity().application as EduTaskApplication).database.calendarEventDao().insert(event)
                    }
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
