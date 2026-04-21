package com.safaricom.mxl.sdk.repository

interface CustomEventRepository {
    fun recordEvent(eventName: String, attributes: Map<String, Any>, sessionId: String)
    fun recordLog(level: String, tag: String, message: String, metadata: Map<String, Any>, sessionId: String)
}
