package com.safaricom.mxl.sdk.repository

import com.safaricom.mxl.sdk.model.request.IngestionResponse
import com.safaricom.mxl.sdk.model.request.TelemetryBatchRequest

interface TransportRepository {
    suspend fun uploadBatch(request: TelemetryBatchRequest): Result<IngestionResponse>
}
