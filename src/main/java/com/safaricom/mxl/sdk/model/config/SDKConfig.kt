package com.safaricom.mxl.sdk.model.config

data class SDKConfigResponse(
    val configVersion: Long,
    val killSwitch: Boolean = false,
    val samplingRates: SamplingConfig = SamplingConfig(),
    val batchConfig: BatchConfig = BatchConfig(),
    val enabledModules: EnabledModules = EnabledModules(),
    val featureFlags: Map<String, Boolean> = emptyMap(),
    val piiPatterns: List<String> = emptyList()
)

data class SamplingConfig(
    val crashes: Double = 1.0,
    val performance: Double = 0.1,
    val networkCalls: Double = 0.5,
    val userInteractions: Double = 0.05,
    val sessionReplay: Double = 0.01,
    val logs: Double = 0.1
)

data class BatchConfig(
    val maxBatchSize: Int = 100,
    val flushIntervalSec: Int = 30,
    val maxQueueSize: Int = 1000,
    val compressionEnabled: Boolean = true,
    val wifiOnlyUpload: Boolean = false
)

data class EnabledModules(
    val crash: Boolean = true,
    val performance: Boolean = true,
    val network: Boolean = true,
    val interaction: Boolean = true,
    val push: Boolean = true,
    val replay: Boolean = true
)

data class MXLCredentials(val clientId: String, val clientSecret: String)
