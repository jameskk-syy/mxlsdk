package com.safaricom.mxl.sdk.capture

import com.safaricom.mxl.sdk.model.data.WaterfallTiming
import okhttp3.Call
import okhttp3.EventListener
import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.util.concurrent.atomic.AtomicLong

class WaterfallEventListener(
    private val onTimingCaptured: (WaterfallTiming) -> Unit
) : EventListener() {

    private var dnsStart = 0L
    private var dnsEnd = 0L
    private var connectStart = 0L
    private var connectEnd = 0L
    private var secureConnectStart = 0L
    private var secureConnectEnd = 0L

    override fun dnsStart(call: Call, domainName: String) {
        dnsStart = System.currentTimeMillis()
    }

    override fun dnsEnd(call: Call, domainName: String, inetAddressList: List<InetAddress>) {
        dnsEnd = System.currentTimeMillis()
    }

    override fun connectStart(call: Call, inetSocketAddress: java.net.InetSocketAddress, proxy: Proxy) {
        connectStart = System.currentTimeMillis()
    }

    override fun secureConnectStart(call: Call) {
        secureConnectStart = System.currentTimeMillis()
    }

    override fun secureConnectEnd(call: Call, handshake: okhttp3.Handshake?) {
        secureConnectEnd = System.currentTimeMillis()
    }

    override fun connectEnd(call: Call, inetSocketAddress: java.net.InetSocketAddress, proxy: Proxy, protocol: okhttp3.Protocol?) {
        connectEnd = System.currentTimeMillis()
    }

    override fun callEnd(call: Call) {
        capture()
    }

    override fun callFailed(call: Call, ioe: IOException) {
        capture()
    }

    private fun capture() {
        val dnsTime = if (dnsStart > 0 && dnsEnd > 0) dnsEnd - dnsStart else null
        val connectTime = if (connectStart > 0 && connectEnd > 0) connectEnd - connectStart else null
        val tlsTime = if (secureConnectStart > 0 && secureConnectEnd > 0) secureConnectEnd - secureConnectStart else null
        
        onTimingCaptured(WaterfallTiming(dnsTime, tlsTime, connectTime))
    }
}
