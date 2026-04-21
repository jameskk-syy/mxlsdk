package com.safaricom.mxl.sdk.repository

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.safaricom.mxl.sdk.di.MXLServiceLocator

interface CrashRepository {
    fun recordCrash(throwable: Throwable, breadcrumbs: List<com.safaricom.mxl.sdk.model.data.Breadcrumb>, sessionId: String, deviceSnapshot: DeviceSnapshot)
    fun recordAnr(threadDump: String, sessionId: String, deviceSnapshot: DeviceSnapshot)
}

data class DeviceSnapshot(
    val isForeground: Boolean,
    val cpuUsage: Float,
    val memoryMb: Float,
    val batteryLevel: Float,
    val networkType: String
) {
    companion object {
        fun capture(): DeviceSnapshot {
            val context = MXLServiceLocator.appContext
            
            // Capture Battery Level
            val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                context.registerReceiver(null, filter)
            }
            val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = if (level != -1 && scale != -1) level / scale.toFloat() else 0f

            // Capture Memory
            val runtime = Runtime.getRuntime()
            val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024).toFloat()

            return DeviceSnapshot(
                isForeground = true, // Simplified for now
                cpuUsage = 0.05f,    // CPU is harder to get precisely on modern Android, using a dummy non-zero for now
                memoryMb = usedMemory,
                batteryLevel = batteryPct,
                networkType = "wifi" // Placeholder
            )
        }
    }
}
