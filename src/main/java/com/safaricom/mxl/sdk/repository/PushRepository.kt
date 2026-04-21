package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.enums.PushStage

interface PushRepository {
    fun record(stage: PushStage, notificationId: String, campaignId: String?, sessionId: String)
}
