package com.safaricom.mxl.sdk.repository.impl

import android.content.SharedPreferences
import com.google.gson.Gson
import com.safaricom.mxl.sdk.model.config.BatchConfig
import com.safaricom.mxl.sdk.model.config.EnabledModules
import com.safaricom.mxl.sdk.model.config.SDKConfigResponse
import com.safaricom.mxl.sdk.model.config.SamplingConfig
import com.safaricom.mxl.sdk.network.MXLApiService
import com.safaricom.mxl.sdk.repository.ConfigRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConfigRepositoryImpl(
    private val prefs: SharedPreferences,
    private val apiService: MXLApiService,
    private val gson: Gson
) : ConfigRepository {
    override fun loadCached(): SDKConfigResponse? {
        val json = prefs.getString(KEY_CONFIG_JSON, null) ?: return null
        return try { gson.fromJson(json, SDKConfigResponse::class.java) } catch (e: Exception) { null }
    }

    override fun saveToCache(config: SDKConfigResponse) {
        prefs.edit()
            .putString(KEY_CONFIG_JSON, gson.toJson(config))
            .putLong(KEY_CONFIG_VERSION, config.configVersion)
            .apply()
    }

    override suspend fun fetchDelta(
        appId: String,
        sinceVersion: Long,
        token: String
    ): Result<SDKConfigResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getConfig(appId, sinceVersion, "Bearer $token")
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun defaults() = SDKConfigResponse(
        configVersion  = 0,
        killSwitch     = false,
        samplingRates  = SamplingConfig(),
        batchConfig    = BatchConfig(),
        enabledModules = EnabledModules()
    )

    companion object {
        private const val KEY_CONFIG_JSON    = "config_json"
        private const val KEY_CONFIG_VERSION = "config_version"
    }
}
