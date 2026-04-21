package com.safaricom.mxl.sdk.capture

import com.safaricom.mxl.sdk.model.data.WaterfallTiming
import com.safaricom.mxl.sdk.viewmodel.NetworkViewModel
import okhttp3.*
import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class NetworkInterceptorHook(
    private val viewModel: NetworkViewModel
) : Interceptor {

    private val callMap = ConcurrentHashMap<Call, String>()
    private val timingMap = ConcurrentHashMap<String, WaterfallTimingBuilder>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val call = chain.call()
        val callId = callMap[call] ?: UUID.randomUUID().toString()
        val request = chain.request()
        val trace = viewModel.onRequestStart(callId, request.url.toString(), request.method)

        // Inject W3C traceparent
        val tracedRequest = request.newBuilder()
            .header("traceparent", trace.traceparentHeader)
            .build()

        return try {
            val response = chain.proceed(tracedRequest)
            val timing = timingMap.remove(callId)?.build()
            viewModel.onRequestEnd(
                callId       = callId,
                statusCode   = response.code,
                requestSize  = tracedRequest.body?.contentLength()?.toInt() ?: 0,
                responseSize = (response.body?.contentLength() ?: 0).toInt(),
                waterfallTiming = timing,
                errorMessage = null
            )
            response
        } catch (e: IOException) {
            timingMap.remove(callId)
            viewModel.onRequestEnd(callId, null, 0, 0, null, e.message)
            throw e
        } finally {
            callMap.remove(call)
        }
    }

    fun buildEventListenerFactory(): okhttp3.EventListener.Factory {
        return object : okhttp3.EventListener.Factory {
            override fun create(call: Call): okhttp3.EventListener {
                val callId = UUID.randomUUID().toString()
                callMap[call] = callId
                val builder = WaterfallTimingBuilder()
                timingMap[callId] = builder
                return MxlEventListener(builder)
            }
        }
    }

    private class MxlEventListener(private val builder: WaterfallTimingBuilder) : okhttp3.EventListener() {
        override fun dnsStart(call: Call, domainName: String) { builder.dnsStart = System.currentTimeMillis() }
        override fun dnsEnd(call: Call, domainName: String, inetAddressList: List<InetAddress>) { builder.dnsEnd = System.currentTimeMillis() }
        override fun connectStart(call: Call, inetSocketAddress: java.net.InetSocketAddress, proxy: Proxy) { builder.connectStart = System.currentTimeMillis() }
        override fun secureConnectStart(call: Call) { builder.tlsStart = System.currentTimeMillis() }
        override fun secureConnectEnd(call: Call, handshake: Handshake?) { builder.tlsEnd = System.currentTimeMillis() }
        override fun connectEnd(call: Call, inetSocketAddress: java.net.InetSocketAddress, proxy: Proxy, protocol: Protocol?) { builder.connectEnd = System.currentTimeMillis() }
        override fun requestHeadersStart(call: Call) { builder.requestStart = System.currentTimeMillis() }
        override fun responseHeadersStart(call: Call) { builder.responseStart = System.currentTimeMillis() }
        override fun responseBodyEnd(call: Call, byteCount: Long) { builder.responseEnd = System.currentTimeMillis() }
    }

    private class WaterfallTimingBuilder {
        var dnsStart: Long = 0; var dnsEnd: Long = 0
        var connectStart: Long = 0; var connectEnd: Long = 0
        var tlsStart: Long = 0; var tlsEnd: Long = 0
        var requestStart: Long = 0
        var responseStart: Long = 0; var responseEnd: Long = 0

        fun build(): WaterfallTiming {
            return WaterfallTiming(
                dnsMs     = if (dnsEnd > dnsStart) (dnsEnd - dnsStart) else null,
                connMs    = if (connectEnd > connectStart) (connectEnd - connectStart) else null,
                tlsMs     = if (tlsEnd > tlsStart) (tlsEnd - tlsStart) else null
            )
        }
    }
}
