package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.model.data.PushNotificationEventData
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.model.enums.PushStage
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.PushRepository
import java.util.*

class PushRepositoryImpl(
    private val queueRepo: EventQueueRepository
) : PushRepository {
    override fun record(stage: PushStage, notificationId: String, campaignId: String?, sessionId: String) {
        val data = PushNotificationEventData(
            notificationId = notificationId,
            messageId      = null,
            eventStage     = stage.value,
            campaignId     = campaignId,
            deliveryLatencyMs = null,
            appVersion     = BuildConfig.SDK_VERSION,
            deviceModel    = Build.MODEL,
            osVersion      = Build.VERSION.RELEASE
        )
        queueRepo.enqueue("push", EventPriority.PUSH, sessionId, data)
    }
}
