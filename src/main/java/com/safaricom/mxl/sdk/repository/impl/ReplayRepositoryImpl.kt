package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.model.data.ReplayFrame
import com.safaricom.mxl.sdk.model.data.SessionReplayEventData
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.ReplayRepository
import java.util.*

class ReplayRepositoryImpl(
    private val queueRepo: EventQueueRepository
) : ReplayRepository {
    override fun record(
        sessionId: String,
        sequenceNumber: Int,
        screenName: String,
        screenWidth: Short,
        screenHeight: Short,
        frame: ReplayFrame
    ) {
        val data = SessionReplayEventData(
            replayId       = UUID.randomUUID().toString(),
            sequenceNumber = sequenceNumber.toUInt().toInt(),
            screenName     = screenName,
            screenWidth    = screenWidth.toUShort().toShort(),
            screenHeight   = screenHeight.toUShort().toShort(),
            frames         = listOf(frame),
            appVersion     = BuildConfig.SDK_VERSION,
            deviceModel    = Build.MODEL,
            osVersion      = Build.VERSION.RELEASE
        )
        queueRepo.enqueue("replay", EventPriority.REPLAY, sessionId, data)
    }
}
