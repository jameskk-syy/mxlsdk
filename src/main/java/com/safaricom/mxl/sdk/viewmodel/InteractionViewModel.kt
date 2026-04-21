package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.infrastructure.BreadcrumbBuffer
import com.safaricom.mxl.sdk.repository.InteractionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InteractionViewModel(
    private val interactionRepository: InteractionRepository,
    private val sessionViewModel: SessionViewModel,
    private val breadcrumbBuffer: BreadcrumbBuffer
) : ViewModel() {

    private val _currentScreen = MutableStateFlow("")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private var previousScreen = ""
    private var screenStartTime = 0L

    // Called by InteractionHook when Activity/Fragment changes
    fun onScreenView(screenName: String) {
        if (screenStartTime > 0 && _currentScreen.value.isNotEmpty()) {
            val dwellMs = (System.currentTimeMillis() - screenStartTime).toInt()
            record("screen_view", _currentScreen.value, dwellTimeMs = dwellMs)
        }

        previousScreen = _currentScreen.value
        _currentScreen.value = screenName
        screenStartTime = System.currentTimeMillis()

        breadcrumbBuffer.add("navigation", "$previousScreen -> $screenName")
        sessionViewModel.onScreenRecorded()
    }

    fun onTap(x: Float, y: Float, targetId: String?) =
        record("tap", _currentScreen.value, x = x, y = y, targetId = targetId)

    fun onSwipe(x: Float, y: Float) =
        record("swipe", _currentScreen.value, x = x, y = y)

    fun onScroll(x: Float, y: Float) =
        record("scroll", _currentScreen.value, x = x, y = y)

    fun onLongPress(x: Float, y: Float) =
        record("long_press", _currentScreen.value, x = x, y = y)

    private fun record(
        type: String, screen: String,
        x: Float? = null, y: Float? = null,
        targetId: String? = null, dwellTimeMs: Int? = null
    ) {
        interactionRepository.record(
            type           = type,
            screenName     = screen,
            x              = x,
            y              = y,
            targetId       = targetId,
            dwellTimeMs    = dwellTimeMs,
            previousScreen = previousScreen,
            sessionId      = sessionViewModel.currentSessionId()
        )
        sessionViewModel.onEventRecorded()
    }
}
