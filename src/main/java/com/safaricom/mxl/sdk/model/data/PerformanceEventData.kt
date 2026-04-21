package com.safaricom.mxl.sdk.model.data

data class PerformanceEventData(
    val metricId: String,
    val metricType: String, // cold_start | warm_start | fps | slow_frame |
                            // frozen_frame | anr | cpu | memory | battery
    val value: Double,
    val unit: String,
    val appVersion: String,
    val deviceModel: String,
    val osVersion: String
)
