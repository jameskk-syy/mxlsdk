package com.safaricom.mxl.sdk.network

import com.safaricom.mxl.sdk.capture.NetworkInterceptorHook
import com.safaricom.mxl.sdk.infrastructure.GzipRequestInterceptor
import com.safaricom.mxl.sdk.viewmodel.NetworkViewModel
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object MXLHttpClientFactory {

    fun build(networkViewModel: NetworkViewModel): OkHttpClient {
        val hook = NetworkInterceptorHook(networkViewModel)

        return OkHttpClient.Builder()
            .addInterceptor(hook)
            .eventListenerFactory(hook.buildEventListenerFactory())
            .addInterceptor(GzipRequestInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(
                maxIdleConnections = 5,
                keepAliveDuration  = 5,
                timeUnit           = TimeUnit.MINUTES
            ))
            .retryOnConnectionFailure(false)
            .build()
    }

    fun buildInternal(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
