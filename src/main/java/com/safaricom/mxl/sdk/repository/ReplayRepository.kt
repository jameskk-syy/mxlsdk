package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.data.ReplayFrame
import com.safaricom.mxl.sdk.model.data.ViewNode

interface ReplayRepository {
    fun record(
        sessionId: String,
        sequenceNumber: Int,
        screenName: String,
        screenWidth: Short,
        screenHeight: Short,
        frame: ReplayFrame
    )
}
