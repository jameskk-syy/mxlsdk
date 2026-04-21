package com.safaricom.mxl.sdk.model.data

import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.StatusCode

data class TraceContext(
    val traceId: String,            // 32-hex W3C trace_id  e.g. "4bf92f3577b34da6..."
    val spanId: String,             // 16-hex W3C span_id   e.g. "00f067aa0ba902b7"
    val traceparentHeader: String,  // "00-{traceId}-{spanId}-{flags}" — injected into HTTP
    val span: Span                  // live OTel Span — must be ended after the call
) {
    // Call after a successful HTTP response
    fun finish() {
        span.setStatus(StatusCode.OK)
        span.end()
    }

    // Call after IOException or a 5xx response
    fun finishWithError(message: String, statusCode: Int? = null) {
        span.setStatus(StatusCode.ERROR, message)
        statusCode?.let { span.setAttribute("http.status_code", it.toLong()) }
        span.end()
    }

    // Convenience — build the breadcrumb message the CrashRepository needs
    fun breadcrumbMessage(method: String, url: String, statusCode: Int?, durationMs: Int): String {
        val status = statusCode?.toString() ?: "ERR"
        return "$method $url → $status  ${durationMs}ms  [trace=${traceId.take(8)}...]"
    }
}
