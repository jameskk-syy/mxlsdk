package com.safaricom.mxl.sdk.model.request

data class TelemetryBatchRequest(
    val appId: String,
    val sdkVersion: String,
    val device: DeviceInfo,
    val sessionId: String,
    val events: List<TelemetryEvent>
)

data class DeviceInfo(
    val deviceId: String,
    val model: String,
    val os: String,
    val osVersion: String,
    val locale: String
)

data class TelemetryEvent(
    val eventId: String,
    val eventType: String,
    val timestamp: String,
    val data: Map<String, Any?>
)

data class IngestionResponse(
    val accepted: Int,
    val rejected: Int
)

data class TokenResponse(
    val accessToken: String,
    val expiresIn: Long,
    val tokenType: String
)
