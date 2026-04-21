package com.safaricom.mxl.sdk.network

import com.safaricom.mxl.sdk.model.config.SDKConfigResponse
import com.safaricom.mxl.sdk.model.request.IngestionResponse
import com.safaricom.mxl.sdk.model.request.TelemetryBatchRequest
import com.safaricom.mxl.sdk.model.request.TokenResponse
import retrofit2.http.*

interface MXLApiService {

    @GET("api/v1/config/{appId}/delta")
    suspend fun getConfig(
        @Path("appId") appId: String,
        @Query("since_version") sinceVersion: Long,
        @Header("Authorization") authorization: String
    ): SDKConfigResponse

    @POST("api/v1/telemetry/{appId}")
    @Headers("Content-Encoding: gzip")
    suspend fun postTelemetry(
        @Path("appId") appId: String,
        @Header("Authorization") authorization: String,
        @Body body: TelemetryBatchRequest
    ): IngestionResponse

    @POST("oauth2/token")
    @FormUrlEncoded
    suspend fun getToken(
        @Field("grant_type") grantType: String = "client_credentials",
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String
    ): TokenResponse
}
