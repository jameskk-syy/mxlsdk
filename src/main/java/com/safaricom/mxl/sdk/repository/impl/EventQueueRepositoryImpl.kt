package com.safaricom.mxl.sdk.repository.impl

import com.google.gson.Gson
import com.safaricom.mxl.sdk.db.EventQueueDao
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.data.CrashEventData
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.model.entity.QueuedEvent
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import kotlinx.coroutines.*
import java.util.*

class EventQueueRepositoryImpl(
    private val dao: EventQueueDao,
    private val gson: Gson,
    private val piiRedactor: PIIRedactor,
    private val scope: CoroutineScope
) : EventQueueRepository {
    private val maxQueueSize = 1000

    override fun enqueue(
        eventType: String,
        priority: Int,
        sessionId: String,
        data: Any
    ) {
        scope.launch(Dispatchers.IO) {
            val processedData = if (data is Map<*, *>) {
                piiRedactor.redactMap(data as Map<String, Any>)
            } else {
                data
            }
            
            enforceQueueCap()
            dao.insert(
                QueuedEvent(
                    id        = UUID.randomUUID().toString(),
                    eventType = eventType,
                    priority  = priority,
                    timestamp = System.currentTimeMillis(),
                    payload   = gson.toJson(processedData),
                    sessionId = sessionId
                )
            )
        }
    }

    override fun enqueueCrashSync(data: CrashEventData, sessionId: String) {
        runBlocking(Dispatchers.IO) {
            dao.insert(
                QueuedEvent(
                    id        = UUID.randomUUID().toString(),
                    eventType = "crash",
                    priority  = EventPriority.CRASH,
                    timestamp = System.currentTimeMillis(),
                    payload   = gson.toJson(data),
                    sessionId = sessionId
                )
            )
        }
    }

    override suspend fun getBatch(size: Int): List<QueuedEvent> =
        dao.getNextBatch(size)

    override suspend fun markTransmitted(ids: List<String>) {
        dao.markTransmitted(ids)
    }

    override suspend fun deleteTransmitted() {
        dao.deleteTransmitted()
    }

    override suspend fun pendingCount(): Int =
        dao.pendingCount()

    private suspend fun enforceQueueCap() {
        val count = dao.pendingCount()
        if (count >= maxQueueSize) {
            dao.evictOldest(count - maxQueueSize + 1)
        }
    }
}
