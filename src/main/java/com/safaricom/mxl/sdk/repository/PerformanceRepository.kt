package com.safaricom.mxl.sdk.repository

interface PerformanceRepository {
    fun recordMetric(type: String, value: Double, unit: String, sessionId: String)
}
