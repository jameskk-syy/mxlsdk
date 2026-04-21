package com.safaricom.mxl.sdk.repository

interface InteractionRepository {
    fun record(
        type: String,
        screenName: String,
        x: Float? = null,
        y: Float? = null,
        targetId: String? = null,
        dwellTimeMs: Int? = null,
        previousScreen: String? = null,
        sessionId: String
    )
}
