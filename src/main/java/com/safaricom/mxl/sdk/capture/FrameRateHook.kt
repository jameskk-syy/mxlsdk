package com.safaricom.mxl.sdk.capture

import android.view.Choreographer
import com.safaricom.mxl.sdk.viewmodel.PerformanceViewModel

class FrameRateHook(
    private val viewModel: PerformanceViewModel
) : Choreographer.FrameCallback {

    private var lastFrameNs = 0L
    private var frameCount = 0
    private var windowStart = System.currentTimeMillis()
    private val choreographer = Choreographer.getInstance()

    fun start() = choreographer.postFrameCallback(this)
    fun stop()  = choreographer.removeFrameCallback(this)

    override fun doFrame(frameTimeNanos: Long) {
        val now = System.currentTimeMillis()
        if (lastFrameNs != 0L) {
            val durationMs = (frameTimeNanos - lastFrameNs) / 1_000_000
            frameCount++
            if (now - windowStart >= 1000) {
                viewModel.onFrame(durationMs, frameCount.toDouble())
                frameCount = 0
                windowStart = now
            } else {
                viewModel.onFrame(durationMs, frameCount.toDouble())
            }
        }
        lastFrameNs = frameTimeNanos
        choreographer.postFrameCallback(this)
    }
}
