package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.infrastructure.AnrWatchdog
import com.safaricom.mxl.sdk.infrastructure.BreadcrumbBuffer
import com.safaricom.mxl.sdk.repository.CrashRepository
import com.safaricom.mxl.sdk.repository.DeviceSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CrashViewModel(
    private val crashRepository: CrashRepository,
    private val sessionViewModel: SessionViewModel,
    private val breadcrumbBuffer: BreadcrumbBuffer
) : ViewModel() {

    private val _crashState = MutableStateFlow<CrashState>(CrashState.Idle)
    val crashState: StateFlow<CrashState> = _crashState.asStateFlow()

    private var previousHandler: Thread.UncaughtExceptionHandler? = null
    private val anrWatchdog = AnrWatchdog(::onAnrDetected)
    private var isHandlingCrash = false

    fun install() {
        val currentHandler = Thread.getDefaultUncaughtExceptionHandler()
        if (currentHandler is MXLUncaughtExceptionHandler) return

        previousHandler = currentHandler
        Thread.setDefaultUncaughtExceptionHandler(MXLUncaughtExceptionHandler())
        anrWatchdog.start()
        _crashState.value = CrashState.Monitoring
    }

    fun uninstall() {
        if (Thread.getDefaultUncaughtExceptionHandler() is MXLUncaughtExceptionHandler) {
            Thread.setDefaultUncaughtExceptionHandler(previousHandler)
        }
        anrWatchdog.stopMonitoring()
        _crashState.value = CrashState.Idle
    }

    private inner class MXLUncaughtExceptionHandler : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, throwable: Throwable) {
            if (isHandlingCrash) {
                previousHandler?.uncaughtException(thread, throwable)
                return
            }
            isHandlingCrash = true
            onCrashDetected(thread, throwable)
        }
    }

    private fun onCrashDetected(thread: Thread, throwable: Throwable) {
        _crashState.value = CrashState.CrashDetected(throwable)

        try {
            crashRepository.recordCrash(
                throwable      = throwable,
                breadcrumbs    = breadcrumbBuffer.getAll(),
                sessionId      = sessionViewModel.currentSessionId(),
                deviceSnapshot = DeviceSnapshot.capture()
            )
        } catch (e: Exception) {
            // Best effort to record crash
        } finally {
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun onAnrDetected(threadDump: String) {
        crashRepository.recordAnr(
            threadDump     = threadDump,
            sessionId      = sessionViewModel.currentSessionId(),
            deviceSnapshot = DeviceSnapshot.capture()
        )
    }
}

sealed class CrashState {
    object Idle           : CrashState()
    object Monitoring     : CrashState()
    data class CrashDetected(val throwable: Throwable) : CrashState()
}
