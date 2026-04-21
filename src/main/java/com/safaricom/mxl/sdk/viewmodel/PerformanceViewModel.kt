package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.repository.PerformanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PerformanceViewModel(
    private val performanceRepository: PerformanceRepository,
    private val sessionViewModel: SessionViewModel,
    private val samplingRate: Double = 0.1
) : ViewModel() {

    private val _fps = MutableStateFlow(0.0)
    val fps: StateFlow<Double> = _fps.asStateFlow()

    private val _cpuUsage = MutableStateFlow(0.0)
    val cpuUsage: StateFlow<Double> = _cpuUsage.asStateFlow()

    private val _memoryMb = MutableStateFlow(0.0)
    val memoryMb: StateFlow<Double> = _memoryMb.asStateFlow()

    // Called by FrameRateHook on every Choreographer frame
    fun onFrame(frameDurationMs: Long, currentFps: Double) {
        if (!shouldSample()) return
        val sessionId = sessionViewModel.currentSessionId()

        _fps.value = currentFps
        performanceRepository.recordMetric("fps", currentFps, "frames/sec", sessionId)

        when {
            frameDurationMs > 700 ->
                performanceRepository.recordMetric("frozen_frame", frameDurationMs.toDouble(), "ms", sessionId)
            frameDurationMs > 16 ->
                performanceRepository.recordMetric("slow_frame", frameDurationMs.toDouble(), "ms", sessionId)
        }
    }

    // Called by the 10-second resource sampler
    fun onResourceSample(cpu: Double, memoryMb: Double, battery: Double) {
        if (!shouldSample()) return
        val sessionId = sessionViewModel.currentSessionId()

        _cpuUsage.value = cpu
        _memoryMb.value = memoryMb

        performanceRepository.recordMetric("cpu",     cpu,      "percent",  sessionId)
        performanceRepository.recordMetric("memory",  memoryMb, "MB",       sessionId)
        performanceRepository.recordMetric("battery", battery,  "percent",  sessionId)
    }

    fun onColdStart(durationMs: Long) {
        performanceRepository.recordMetric(
            "cold_start", durationMs.toDouble(), "ms",
            sessionViewModel.currentSessionId()
        )
    }

    fun onWarmStart(durationMs: Long) {
        performanceRepository.recordMetric(
            "warm_start", durationMs.toDouble(), "ms",
            sessionViewModel.currentSessionId()
        )
    }

    private fun shouldSample() = Math.random() < samplingRate
}
