package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.data.WaterfallTiming

interface NetworkRepository {
    fun recordCall(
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
    )
}
