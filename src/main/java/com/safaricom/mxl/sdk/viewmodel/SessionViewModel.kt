package com.safaricom.mxl.sdk.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class SessionViewModel(
    private val sessionRepository: SessionRepository,
    private val queueRepository: EventQueueRepository
) : ViewModel() {

    private val _sessionId = MutableStateFlow("")
    val sessionId: StateFlow<String> = _sessionId.asStateFlow()

    private val _isInForeground = MutableStateFlow(true)
    val isInForeground: StateFlow<Boolean> = _isInForeground.asStateFlow()

    private var eventCount  = 0
    private var crashCount  = 0
    private var screenCount = 0
    private var userId: String? = null

    private val inactivityHandler = Handler(Looper.getMainLooper())
    private val TIMEOUT = 30 * 60 * 1000L

    private val inactivityRunnable = Runnable {
        viewModelScope.launch { endSession() }
        startNewSession()
    }

    init { startNewSession() }

    fun currentSessionId() = _sessionId.value

    fun onEventRecorded(isCrash: Boolean = false) {
        eventCount++
        if (isCrash) crashCount++
        resetTimer()
        sessionRepository.saveCounters(eventCount, crashCount, screenCount)
    }

    fun onScreenRecorded() {
        screenCount++
        resetTimer()
    }

    fun onForeground() {
        _isInForeground.value = true
        resetTimer()
    }

    fun onBackground() {
        _isInForeground.value = false
    }

    fun setUserId(id: String?) {
        userId = id
        sessionRepository.saveUserId(id)
    }

    private fun startNewSession() {
        val id = UUID.randomUUID().toString()
        _sessionId.value = id
        sessionRepository.saveSessionId(id)
        eventCount = 0; crashCount = 0; screenCount = 0
        resetTimer()
    }

    private suspend fun endSession() {
        // Emit a session end event to the queue
        queueRepository.enqueue(
            "session", EventPriority.SESSION, _sessionId.value,
            mapOf("event" to "session_end",
                  "event_count" to eventCount,
                  "crash_count" to crashCount,
                  "screen_count" to screenCount)
        )
    }

    private fun resetTimer() {
        inactivityHandler.removeCallbacks(inactivityRunnable)
        inactivityHandler.postDelayed(inactivityRunnable, TIMEOUT)
    }

    override fun onCleared() {
        super.onCleared()
        inactivityHandler.removeCallbacksAndMessages(null)
    }
}
