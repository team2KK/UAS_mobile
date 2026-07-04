package com.edutask.app.ui.pomodoro

import android.os.CountDownTimer
import androidx.lifecycle.*

enum class SessionType { FOCUS, SHORT_BREAK }

data class PomodoroState(
    val secondsLeft: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val sessionType: SessionType = SessionType.FOCUS,
    val isRunning: Boolean = false,
    val sessionCount: Int = 0,
    val currentTaskTitle: String = ""
)

class PomodoroViewModel : ViewModel() {

    private val _state = MutableLiveData(PomodoroState())
    val state: LiveData<PomodoroState> = _state

    private var timer: CountDownTimer? = null

    private val focusSeconds = 25 * 60
    private val breakSeconds = 5 * 60

    fun setCurrentTask(title: String) {
        _state.value = _state.value?.copy(currentTaskTitle = title)
    }

    fun playPause() {
        val current = _state.value ?: return
        if (current.isRunning) {
            pause()
        } else {
            start(current.secondsLeft)
        }
    }

    private fun start(seconds: Int) {
        timer?.cancel()
        val total = (_state.value?.totalSeconds ?: focusSeconds).toLong()
        timer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(msLeft: Long) {
                _state.value = _state.value?.copy(
                    secondsLeft = (msLeft / 1000).toInt(),
                    isRunning = true
                )
            }
            override fun onFinish() {
                onSessionFinished()
            }
        }.start()
        _state.value = _state.value?.copy(isRunning = true)
    }

    private fun pause() {
        timer?.cancel()
        _state.value = _state.value?.copy(isRunning = false)
    }

    private fun onSessionFinished() {
        val current = _state.value ?: return
        val newCount = if (current.sessionType == SessionType.FOCUS) current.sessionCount + 1 else current.sessionCount
        val nextType = if (current.sessionType == SessionType.FOCUS) SessionType.SHORT_BREAK else SessionType.FOCUS
        val nextSeconds = if (nextType == SessionType.FOCUS) focusSeconds else breakSeconds
        _state.value = PomodoroState(
            secondsLeft = nextSeconds,
            totalSeconds = nextSeconds,
            sessionType = nextType,
            isRunning = false,
            sessionCount = newCount,
            currentTaskTitle = current.currentTaskTitle
        )
    }

    fun reset() {
        timer?.cancel()
        val current = _state.value ?: return
        val totalSecs = if (current.sessionType == SessionType.FOCUS) focusSeconds else breakSeconds
        _state.value = current.copy(secondsLeft = totalSecs, totalSeconds = totalSecs, isRunning = false)
    }

    fun skip() {
        timer?.cancel()
        onSessionFinished()
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }
}
