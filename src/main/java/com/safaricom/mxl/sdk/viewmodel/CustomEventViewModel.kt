package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import com.safaricom.mxl.sdk.infrastructure.PIIRedactor
import com.safaricom.mxl.sdk.model.enums.LogLevel
import com.safaricom.mxl.sdk.repository.CustomEventRepository

class CustomEventViewModel(
    private val customEventRepository: CustomEventRepository,
    private val sessionViewModel: SessionViewModel,
    private val piiRedactor: PIIRedactor
) : ViewModel() {

    fun logEvent(name: String, attributes: Map<String, Any>) {
        customEventRepository.recordEvent(
            eventName  = name,
            attributes = piiRedactor.redactMap(attributes),
            sessionId  = sessionViewModel.currentSessionId()
        )
        sessionViewModel.onEventRecorded()
    }

    fun log(level: LogLevel, tag: String, message: String, metadata: Map<String, Any>) {
        customEventRepository.recordLog(
            level = level.value,
            tag = tag,
            message = piiRedactor.redact(message),
            metadata = piiRedactor.redactMap(metadata),
            sessionId = sessionViewModel.currentSessionId()
        )
        sessionViewModel.onEventRecorded()
    }
}
