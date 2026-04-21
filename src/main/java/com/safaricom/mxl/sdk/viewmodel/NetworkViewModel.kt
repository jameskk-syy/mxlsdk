package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.infrastructure.BreadcrumbBuffer
import com.safaricom.mxl.sdk.model.data.TraceContext
import com.safaricom.mxl.sdk.model.data.WaterfallTiming
import com.safaricom.mxl.sdk.otel.OtelProvider
import com.safaricom.mxl.sdk.repository.NetworkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URI

class NetworkViewModel(
    private val networkRepository: NetworkRepository,
    private val sessionViewModel: SessionViewModel,
    private val breadcrumbBuffer: BreadcrumbBuffer,  // ← for crash correlation
    private val otelProvider: OtelProvider
) : ViewModel() {

    // All in-flight requests keyed by callId
    private val _activeRequests = MutableStateFlow<Map<String, ActiveRequest>>(emptyMap())
    val activeRequests: StateFlow<Map<String, ActiveRequest>> = _activeRequests.asStateFlow()

    // Latest network error — observed by dashboard / diagnostics
    private val _lastError = MutableStateFlow<NetworkError?>(null)
    val lastError: StateFlow<NetworkError?> = _lastError.asStateFlow()

    // ── Called by NetworkInterceptorHook when an HTTP request starts ──────────
    fun onRequestStart(callId: String, url: String, method: String): TraceContext {
        // 1. OtelProvider creates a new span → generates W3C traceId + spanId
        val trace = otelProvider.newSpan(
            operationName = "$method ${sanitiseUrl(url)}"   // e.g. "POST /api/mpesa/stk-push"
        )

        // 2. Track the in-flight request in state
        _activeRequests.value = _activeRequests.value + (callId to
            ActiveRequest(
                callId    = callId,
                url       = url,
                method    = method,
                startTime = System.currentTimeMillis(),
                trace     = trace
            ))

        // 3. Record a "request started" breadcrumb — if a crash happens mid-request
        //    the crash report will show this call was in-flight
        breadcrumbBuffer.add(
            category = "http",
            message  = "→ $method $url [trace=${trace.traceId.take(8)}...]",
            level    = "info"
        )

        return trace   // returned to NetworkInterceptorHook — used to inject traceparent header
    }

    // ── Called by NetworkInterceptorHook when a response arrives ─────────────
    fun onRequestEnd(
        callId: String,
        statusCode: Int?,
        requestSize: Int,
        responseSize: Int,
        waterfallTiming: WaterfallTiming?,
        errorMessage: String?
    ) {
        val active     = _activeRequests.value[callId] ?: return
        val durationMs = (System.currentTimeMillis() - active.startTime).toInt()

        // 1. Remove from in-flight map
        _activeRequests.value = _activeRequests.value - callId

        // 2. Finish the OTel span — success or error path
        val isError = errorMessage != null || (statusCode != null && statusCode >= 500)
        if (isError) {
            active.trace.finishWithError(
                message    = errorMessage ?: "HTTP $statusCode",
                statusCode = statusCode
            )
            _lastError.value = NetworkError(
                url        = active.url,
                method     = active.method,
                statusCode = statusCode,
                message    = errorMessage ?: "HTTP $statusCode",
                traceId    = active.trace.traceId
            )
        } else {
            active.trace.finish()
        }

        // 3. Record a breadcrumb with traceId so any crash AFTER this call
        //    can be linked to the exact backend request that preceded it
        breadcrumbBuffer.add(
            category = "http",
            message  = active.trace.breadcrumbMessage(
                method     = active.method,
                url        = active.url,
                statusCode = statusCode,
                durationMs = durationMs
            ),
            level = when {
                errorMessage != null             -> "error"
                statusCode != null && statusCode >= 400 -> "warning"
                else                             -> "info"
            }
        )

        // 4. Persist to EventQueue via repository
        networkRepository.recordCall(
            url             = active.url,
            method          = active.method,
            statusCode      = statusCode,
            durationMs      = durationMs,
            requestSize     = requestSize,
            responseSize    = responseSize,
            waterfallTiming = waterfallTiming,
            traceId         = active.trace.traceId,   // stored → TelemetryBatchRequest
            spanId          = active.trace.spanId,    // stored → links to backend span
            errorMessage    = errorMessage,
            sessionId       = sessionViewModel.currentSessionId()
        )

        // 5. Notify SessionViewModel an event was recorded
        sessionViewModel.onEventRecorded()
    }

    // Strips query params from URL for the OTel span name (avoids PII in span names)
    private fun sanitiseUrl(url: String): String = try {
        val uri = URI(url)
        "${uri.scheme}://${uri.host}${uri.path}"
    } catch (e: Exception) { url }
}

// Holds the in-flight state of one HTTP call
data class ActiveRequest(
    val callId: String,
    val url: String,
    val method: String,
    val startTime: Long,
    val trace: TraceContext           // W3C trace context for this call
)

// Emitted to _lastError when a network call fails
data class NetworkError(
    val url: String,
    val method: String,
    val statusCode: Int?,
    val message: String,
    val traceId: String               // can be used to pull the backend trace
)
