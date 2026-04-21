package com.safaricom.mxl.sdk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safaricom.mxl.sdk.infrastructure.JwtProvider
import com.safaricom.mxl.sdk.model.config.SDKConfigResponse
import com.safaricom.mxl.sdk.repository.ConfigRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ConfigViewModel(
    private val configRepository: ConfigRepository,
    private val jwtProvider: JwtProvider,
    private val appId: String
) : ViewModel() {

    private val _config = MutableStateFlow(configRepository.loadCached()
        ?: configRepository.defaults())
    val config: StateFlow<SDKConfigResponse> = _config.asStateFlow()

    private val _killSwitch = MutableStateFlow(false)
    val killSwitch: StateFlow<Boolean> = _killSwitch.asStateFlow()

    private var pollingJob: Job? = null

    fun startPolling() {
        pollingJob = viewModelScope.launch {
            while (isActive) {
                fetchConfig()
                delay(5 * 60 * 1000L) // poll every 5 minutes
            }
        }
    }

    fun stopPolling() { pollingJob?.cancel() }

    private suspend fun fetchConfig() {
        val result = configRepository.fetchDelta(
            appId        = appId,
            sinceVersion = _config.value.configVersion,
            token        = jwtProvider.getToken()
        )
        result.onSuccess { newConfig ->
            if (newConfig.configVersion > _config.value.configVersion) {
                _config.value = newConfig
                _killSwitch.value = newConfig.killSwitch
                configRepository.saveToCache(newConfig)
            }
        }
    }

    fun currentSamplingFor(type: String): Double = with(_config.value.samplingRates) {
        when (type) {
            "crash"        -> crashes
            "performance"  -> performance
            "network"      -> networkCalls
            "interaction"  -> userInteractions
            "replay"       -> sessionReplay
            "log"          -> logs
            else           -> 1.0
        }
    }

    fun isModuleEnabled(module: String): Boolean = with(_config.value.enabledModules) {
        when (module) {
            "crash"       -> crash
            "performance" -> performance
            "network"     -> network
            "interaction" -> interaction
            "push"        -> push
            "replay"      -> replay
            else          -> true
        }
    }
}
