package com.edutask.app.ui.profile

import android.content.SharedPreferences
import androidx.lifecycle.*
import kotlinx.coroutines.launch

class ProfileViewModel(private val prefs: SharedPreferences) : ViewModel() {

    companion object {
        const val KEY_NAME = "profile_name"
        const val KEY_NIM = "profile_nim"
        const val KEY_UNIVERSITY = "profile_university"
        const val KEY_FACULTY = "profile_faculty"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
    }

    data class ProfileState(
        val name: String = "",
        val nim: String = "",
        val university: String = "",
        val faculty: String = "",
        val notificationsEnabled: Boolean = true
    )

    private val _profile = MutableLiveData(loadFromPrefs())
    val profile: LiveData<ProfileState> = _profile

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private fun loadFromPrefs() = ProfileState(
        name = prefs.getString(KEY_NAME, "") ?: "",
        nim = prefs.getString(KEY_NIM, "") ?: "",
        university = prefs.getString(KEY_UNIVERSITY, "") ?: "",
        faculty = prefs.getString(KEY_FACULTY, "") ?: "",
        notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true)
    )

    fun saveProfile(name: String, nim: String, university: String, faculty: String, notifications: Boolean) {
        viewModelScope.launch {
            prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_NIM, nim)
                .putString(KEY_UNIVERSITY, university)
                .putString(KEY_FACULTY, faculty)
                .putBoolean(KEY_NOTIFICATIONS, notifications)
                .apply()
            _profile.postValue(ProfileState(name, nim, university, faculty, notifications))
            _saved.postValue(true)
        }
    }

    fun resetSaved() { _saved.value = false }
}

class ProfileViewModelFactory(private val prefs: SharedPreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(prefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
