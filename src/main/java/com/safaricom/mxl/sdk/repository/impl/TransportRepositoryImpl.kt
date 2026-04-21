package com.safaricom.mxl.sdk.repository.impl

import com.safaricom.mxl.sdk.model.request.IngestionResponse
import com.safaricom.mxl.sdk.model.request.TelemetryBatchRequest
import com.safaricom.mxl.sdk.network.MXLApiService
import com.safaricom.mxl.sdk.infrastructure.JwtProvider
import com.safaricom.mxl.sdk.repository.TransportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TransportRepositoryImpl(
    private val apiService: MXLApiService,
    private val jwtProvider: JwtProvider
) : TransportRepository {
    override suspend fun uploadBatch(
        request: TelemetryBatchRequest
    ): Result<IngestionResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.postTelemetry(
                appId         = request.appId,
                authorization = "Bearer ${jwtProvider.getToken()}",
                body          = request
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
