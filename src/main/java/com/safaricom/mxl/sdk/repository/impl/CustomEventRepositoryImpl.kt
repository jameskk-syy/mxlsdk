package com.safaricom.mxl.sdk.repository.impl

import android.os.Build
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.entity.EventPriority
import com.safaricom.mxl.sdk.repository.CustomEventRepository
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import java.util.*

class CustomEventRepositoryImpl(
    private val queueRepo: EventQueueRepository,
    private val piiRedactor: PIIRedactor
) : CustomEventRepository {
    override fun recordEvent(eventName: String, attributes: Map<String, Any>, sessionId: String) {
        val payload = mapOf(
            "name" to eventName,
            "attributes" to piiRedactor.redactMap(attributes),
            "appVersion" to BuildConfig.SDK_VERSION,
            "deviceModel" to Build.MODEL,
            "osVersion" to Build.VERSION.RELEASE
        )
        queueRepo.enqueue("custom", EventPriority.CUSTOM, sessionId, payload)
    }

    override fun recordLog(level: String, tag: String, message: String, metadata: Map<String, Any>, sessionId: String) {
        val payload = mapOf(
            "level" to level,
            "tag" to tag,
            "message" to piiRedactor.redact(message),
            "metadata" to piiRedactor.redactMap(metadata),
            "appVersion" to BuildConfig.SDK_VERSION,
            "deviceModel" to Build.MODEL,
            "osVersion" to Build.VERSION.RELEASE
        )
        queueRepo.enqueue("log", EventPriority.LOG, sessionId, payload)
    }
}
