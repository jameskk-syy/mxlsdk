package com.safaricom.mxl.sdk.model.data

data class CustomEventData(
    val eventName: String,
    val attributes: Map<String, Any>,
    val appVersion: String
)
