package com.safaricom.mxl.sdk.model.data

data class NetworkCallEventData(
    val callId: String,
    val url: String,
    val method: String,
    val statusCode: Int?,
    val durationMs: Int,
    val dnsTimeMs: Int? = null,
    val tlsTimeMs: Int? = null,
    val connectTimeMs: Int? = null,
    val requestSize: Int,
    val responseSize: Int,
    val networkType: String,
    val traceId: String? = null,
    val spanId: String? = null,
    val errorMessage: String? = null,
    val appVersion: String,
    val deviceModel: String,
    val osVersion: String
)

data class WaterfallTiming(
    val dnsMs: Long?,
    val tlsMs: Long?,
    val connMs: Long?
)
