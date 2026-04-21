package com.safaricom.mxl.sdk.otel

object OtelSpanAttributes {
    const val HTTP_METHOD         = "http.method"           // "GET", "POST" etc.
    const val HTTP_URL            = "http.url"              // full URL
    const val HTTP_STATUS_CODE    = "http.status_code"      // 200, 404, 500 etc.
    const val HTTP_REQUEST_SIZE   = "http.request_size"     // bytes
    const val HTTP_RESPONSE_SIZE  = "http.response_size"    // bytes
    const val NET_PEER_NAME       = "net.peer.name"         // host e.g. "api.safaricom.com"
    const val NET_TRANSPORT       = "net.transport"         // "ip_tcp"
    const val MXL_SESSION_ID      = "mxl.session_id"        // SDK-specific
    const val MXL_APP_VERSION     = "mxl.app_version"       // SDK-specific
    const val MXL_DURATION_MS     = "mxl.duration_ms"       // SDK-specific
}
