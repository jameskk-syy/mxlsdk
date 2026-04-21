package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.data.CrashEventData
import com.safaricom.mxl.sdk.model.entity.QueuedEvent

interface EventQueueRepository {
    fun enqueue(eventType: String, priority: Int, sessionId: String, data: Any)
    fun enqueueCrashSync(data: CrashEventData, sessionId: String)
    suspend fun getBatch(size: Int): List<QueuedEvent>
    suspend fun markTransmitted(ids: List<String>)
    suspend fun deleteTransmitted()
    suspend fun pendingCount(): Int
}
