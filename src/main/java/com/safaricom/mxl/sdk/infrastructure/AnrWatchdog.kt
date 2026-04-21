package com.safaricom.mxl.sdk.infrastructure

import android.os.Handler
import android.os.Looper

class AnrWatchdog(private val listener: (String) -> Unit) : Thread("MXL-AnrWatchdog") {
    private val handler = Handler(Looper.getMainLooper())
    private var lastTick = 0L
    private var running = false

    override fun run() {
        running = true
        while (running) {
            val tick = System.currentTimeMillis()
            handler.post { lastTick = System.currentTimeMillis() }
            try {
                sleep(5000)
            } catch (e: InterruptedException) {
                return
            }
            if (lastTick < tick) {
                val stackTrace = Looper.getMainLooper().thread.stackTrace
                listener(stackTrace.joinToString("\n"))
            }
        }
    }

    fun stopMonitoring() {
        running = false
        interrupt()
    }
}
