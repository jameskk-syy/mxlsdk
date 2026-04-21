package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.config.SDKConfigResponse

interface ConfigRepository {
    fun loadCached(): SDKConfigResponse?
    fun saveToCache(config: SDKConfigResponse)
    suspend fun fetchDelta(appId: String, sinceVersion: Long, token: String): Result<SDKConfigResponse>
    fun defaults(): SDKConfigResponse
}
