package com.safaricom.mxl.sdk.model.data

data class LogEventData(
    val logLevel: String,        // debug | info | warn | error | fatal
    val message: String,
    val loggerName: String,
    val attributes: Map<String, Any>,
    val appVersion: String
)
