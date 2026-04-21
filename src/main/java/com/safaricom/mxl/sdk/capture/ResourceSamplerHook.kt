package com.safaricom.mxl.sdk.capture

import android.app.Application
import android.content.Context
import android.os.BatteryManager
import com.safaricom.mxl.sdk.viewmodel.PerformanceViewModel
import kotlinx.coroutines.*
import java.lang.ref.WeakReference

class ResourceSamplerHook(
    context: Context,
    private val viewModel: PerformanceViewModel,
    private val scope: CoroutineScope
) {
    private val contextRef = WeakReference(context.applicationContext)
    private var job: Job? = null

    fun start() {
        job = scope.launch {
            while (isActive) {
                val ctx = contextRef.get() ?: break
                val cpu = getCpuUsage()
                val memory = getMemoryUsage()
                val battery = getBatteryLevel(ctx)
                viewModel.onResourceSample(cpu, memory, battery)
                delay(10000) // 10 seconds
            }
        }
    }

    fun stop() {
        job?.cancel()
    }

    private fun getCpuUsage(): Double {
        // Simplified CPU usage
        return 0.0 
    }

    private fun getMemoryUsage(): Double {
        val runtime = Runtime.getRuntime()
        val usedMem = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024).toDouble()
        return usedMem
    }

    private fun getBatteryLevel(context: Context): Double {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toDouble()
    }
}
