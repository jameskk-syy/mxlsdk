package com.safaricom.mxl.sdk.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.safaricom.mxl.sdk.BuildConfig
import com.safaricom.mxl.sdk.model.entity.QueuedEvent
import com.safaricom.mxl.sdk.model.request.DeviceInfo
import com.safaricom.mxl.sdk.model.request.TelemetryBatchRequest
import com.safaricom.mxl.sdk.model.request.TelemetryEvent
import com.safaricom.mxl.sdk.repository.EventQueueRepository
import com.safaricom.mxl.sdk.repository.TransportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.*

class TransportViewModel(
    private val transportRepository: TransportRepository,
    private val queueRepository: EventQueueRepository,
    private val configViewModel: ConfigViewModel,
    private val context: Context,
    private val appId: String,
    private val gson: Gson
) : ViewModel() {

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private var flushJob: Job? = null
    private var retryAttempt = 0
    private var nextFlushAllowed = 0L

    fun startFlushLoop() {
        val intervalMs = configViewModel.config.value.batchConfig.flushIntervalSec * 1000L
        flushJob = viewModelScope.launch {
            while (isActive) {
                flush()
                delay(intervalMs)
            }
        }
    }

    fun stopFlushLoop() { flushJob?.cancel() }

    fun flushNow() {
        viewModelScope.launch { flush() }
    }

    private suspend fun flush() {
        if (System.currentTimeMillis() < nextFlushAllowed) return

        val batchConfig = configViewModel.config.value.batchConfig
        if (batchConfig.wifiOnlyUpload && !isOnWifi()) return

        val batch = queueRepository.getBatch(batchConfig.maxBatchSize)
        if (batch.isEmpty()) return

        _uploadState.value = UploadState.Uploading(batch.size)

        val envelope = buildEnvelope(batch)
        val result = transportRepository.uploadBatch(envelope)

        result
            .onSuccess { response ->
                retryAttempt = 0
                queueRepository.markTransmitted(batch.map { it.id })
                queueRepository.deleteTransmitted()
                _uploadState.value = UploadState.Success(response.accepted, response.rejected)
            }
            .onFailure { error ->
                _uploadState.value = UploadState.Error(error.message ?: "Unknown error")
                applyBackoff()
            }
    }

    private fun buildEnvelope(batch: List<QueuedEvent>): TelemetryBatchRequest {
        return TelemetryBatchRequest(
            appId      = appId,
            sdkVersion = BuildConfig.SDK_VERSION,
            device     = DeviceInfo(
                deviceId  = getOrCreateDeviceId(),
                model     = Build.MODEL,
                os        = "android",
                osVersion = Build.VERSION.RELEASE,
                locale    = Locale.getDefault().toString()
            ),
            sessionId  = batch.first().sessionId,
            events     = batch.map { q ->
                TelemetryEvent(
                    eventId   = q.id,
                    eventType = q.eventType,
                    timestamp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Instant.ofEpochMilli(q.timestamp).toString()
                    } else {
                        q.timestamp.toString()
                    },
                    data      = gson.fromJson(q.payload, Map::class.java) as Map<String, Any?>
                )
            }
        )
    }

    private fun applyBackoff() {
        val jitter = (Math.random() * 500).toLong()
        val delay  = minOf(1000L * (1L shl retryAttempt) + jitter, 300_000L)
        nextFlushAllowed = System.currentTimeMillis() + delay
        retryAttempt = minOf(retryAttempt + 1, 10)
    }

    private fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
        } else {
            return true // Fallback for older versions
        }
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun getOrCreateDeviceId(): String {
        val prefs = context.getSharedPreferences("mxl_device", Context.MODE_PRIVATE)
        return prefs.getString("device_id", null)
            ?: UUID.randomUUID().toString().also {
                prefs.edit().putString("device_id", it).apply()
            }
    }
}

sealed class UploadState {
    object Idle : UploadState()
    data class Uploading(val count: Int) : UploadState()
    data class Success(val accepted: Int, val rejected: Int) : UploadState()
    data class Error(val message: String) : UploadState()
}
