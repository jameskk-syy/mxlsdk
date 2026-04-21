package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.model.data.PerformanceEventData
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.PerformanceRepository
import java.util.*

class PerformanceRepositoryImpl(
    private val queueRepo: EventQueueRepository
) : PerformanceRepository {
    override fun recordMetric(type: String, value: Double, unit: String, sessionId: String) {
        val data = PerformanceEventData(
            metricId    = UUID.randomUUID().toString(),
            metricType  = type,
            value       = value,
            unit        = unit,
            appVersion  = BuildConfig.SDK_VERSION,
            deviceModel = Build.MODEL,
            osVersion   = Build.VERSION.RELEASE
        )
        queueRepo.enqueue("performance", EventPriority.PERFORMANCE, sessionId, data)
    }
}
