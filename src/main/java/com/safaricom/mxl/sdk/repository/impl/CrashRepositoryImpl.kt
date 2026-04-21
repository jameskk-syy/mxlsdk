package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.data.Breadcrumb
import com.safaricom.mxl.sdk.model.data.CrashEventData
import com.safaricom.mxl.sdk.repository.CrashRepository
import com.safaricom.mxl.sdk.repository.DeviceSnapshot
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import java.util.*

class CrashRepositoryImpl(
    private val queueRepo: EventQueueRepository,
    private val piiRedactor: PIIRedactor
) : CrashRepository {
    override fun recordCrash(
        throwable: Throwable,
        breadcrumbs: List<Breadcrumb>,
        sessionId: String,
        deviceSnapshot: DeviceSnapshot
    ) {
        val data = CrashEventData(
            crashId      = UUID.randomUUID().toString(),
            crashType    = throwable.javaClass.name,
            message      = piiRedactor.redact(throwable.message ?: ""),
            stackTrace   = throwable.stackTraceToString(),
            symbolicated = false,
            breadcrumbs  = breadcrumbs,
            isForeground = deviceSnapshot.isForeground,
            cpuUsage     = deviceSnapshot.cpuUsage,
            memoryUsageMb = deviceSnapshot.memoryMb,
            batteryLevel = deviceSnapshot.batteryLevel,
            networkType  = deviceSnapshot.networkType,
            locale       = Locale.getDefault().toString(),
            deviceModel  = Build.MODEL,
            osVersion    = Build.VERSION.RELEASE,
            appVersion   = BuildConfig.SDK_VERSION,
            buildNumber  = "1"
        )
        queueRepo.enqueueCrashSync(data, sessionId)
    }

    override fun recordAnr(
        threadDump: String,
        sessionId: String,
        deviceSnapshot: DeviceSnapshot
    ) {
        val data = CrashEventData(
            crashId      = UUID.randomUUID().toString(),
            crashType    = "ANR",
            message      = "Application Not Responding",
            stackTrace   = threadDump,
            symbolicated = false,
            breadcrumbs  = emptyList(),
            isForeground = deviceSnapshot.isForeground,
            cpuUsage     = deviceSnapshot.cpuUsage,
            memoryUsageMb = deviceSnapshot.memoryMb,
            batteryLevel = deviceSnapshot.batteryLevel,
            networkType  = deviceSnapshot.networkType,
            locale       = Locale.getDefault().toString(),
            deviceModel  = Build.MODEL,
            osVersion    = Build.VERSION.RELEASE,
            appVersion   = BuildConfig.SDK_VERSION,
            buildNumber  = "1"
        )
        queueRepo.enqueue("crash", com.safaricom.mxl.sdk.model.entity.EventPriority.CRASH, sessionId, data)
    }
}
