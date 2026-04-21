package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.data.UserInteractionEventData
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.InteractionRepository
import java.util.*

class InteractionRepositoryImpl(
    private val queueRepo: EventQueueRepository,
    private val piiRedactor: PIIRedactor
) : InteractionRepository {
    override fun record(
        type: String,
        screenName: String,
        x: Float?,
        y: Float?,
        targetId: String?,
        dwellTimeMs: Int?,
        previousScreen: String?,
        sessionId: String
    ) {
        val data = UserInteractionEventData(
            eventId         = UUID.randomUUID().toString(),
            interactionType = type,
            screenName      = screenName,
            targetId        = targetId,
            xCoordinate     = x,
            yCoordinate     = y,
            dwellTimeMs     = dwellTimeMs,
            previousScreen  = previousScreen,
            appVersion      = BuildConfig.SDK_VERSION,
            deviceModel     = Build.MODEL,
            osVersion       = Build.VERSION.RELEASE
        )
        queueRepo.enqueue("interaction", EventPriority.INTERACTION, sessionId, data)
    }
}
