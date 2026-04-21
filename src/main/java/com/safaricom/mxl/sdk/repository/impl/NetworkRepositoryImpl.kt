package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.data.NetworkCallEventData
import com.safaricom.mxl.sdk.model.data.WaterfallTiming
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.NetworkRepository
import java.util.*

class NetworkRepositoryImpl(
    private val queueRepo: EventQueueRepository,
    private val piiRedactor: PIIRedactor
) : NetworkRepository {
    override fun recordCall(
        url: String,
        method: String,
        statusCode: Int?,
        durationMs: Int,
        requestSize: Int,
        responseSize: Int,
        waterfallTiming: WaterfallTiming?,
        traceId: String?,
        spanId: String?,
        errorMessage: String?,
        sessionId: String
    ) {
        val data = NetworkCallEventData(
            callId        = UUID.randomUUID().toString(),
            url           = piiRedactor.redactUrl(url),
            method        = method,
            statusCode    = statusCode,
            durationMs    = durationMs,
            dnsTimeMs     = waterfallTiming?.dnsMs?.toInt(),
            tlsTimeMs     = waterfallTiming?.tlsMs?.toInt(),
            connectTimeMs = waterfallTiming?.connMs?.toInt(),
            requestSize   = requestSize,
            responseSize  = responseSize,
            networkType   = "unknown",
            traceId       = traceId,
            spanId        = spanId,
            errorMessage  = errorMessage?.let { piiRedactor.redact(it) },
            appVersion    = BuildConfig.SDK_VERSION,
            deviceModel   = Build.MODEL,
            osVersion     = Build.VERSION.RELEASE
        )
        queueRepo.enqueue("network", EventPriority.NETWORK, sessionId, data)
    }
}
