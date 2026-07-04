package com.edutask.app.ui.calendar

import androidx.lifecycle.*
import com.edutask.app.data.model.CalendarEvent
import com.edutask.app.data.database.dao.CalendarEventDao
import com.edutask.app.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CalendarViewModel(private val dao: CalendarEventDao) : ViewModel() {

    private val _selectedDate = MutableLiveData(DateUtils.todayDateOnly())
    val selectedDate: LiveData<String> = _selectedDate

    fun getEventsForDate(date: String): Flow<List<CalendarEvent>> = dao.getEventsForDate(date)

    fun setSelectedDate(date: String) { _selectedDate.value = date }

    fun deleteEvent(event: CalendarEvent) {
        viewModelScope.launch { dao.delete(event) }
    }

    suspend fun getAllEventDates(): List<String> = dao.getAllEventDates()
}

class CalendarViewModelFactory(private val dao: CalendarEventDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalendarViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
