package com.safaricom.mxl.sdk.model.data

data class CrashEventData(
    val crashId: String,
    val crashType: String,
    val message: String,
    val stackTrace: String,
    val symbolicated: Boolean = false,
    val breadcrumbs: List<Breadcrumb> = emptyList(),
    val isForeground: Boolean,
    val cpuUsage: Float,
    val memoryUsageMb: Float,
    val batteryLevel: Float,
    val networkType: String,
    val locale: String,
    val deviceModel: String,
    val osVersion: String,
    val appVersion: String,
    val buildNumber: String
)

data class Breadcrumb(
    val timestamp: String,
    val category: String,   // navigation | http | ui | log
    val message: String,
    val level: String       // info | warning | error
)
