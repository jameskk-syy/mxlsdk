package com.safaricom.mxl.sdk.infrastructure

import android.content.SharedPreferences
import com.safaricom.mxl.sdk.model.config.MXLCredentials
import com.safaricom.mxl.sdk.network.MXLApiService
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicReference

class JwtProvider(
    private val apiService: MXLApiService,
    private val credentials: MXLCredentials,
    private val prefs: SharedPreferences
) {
    private val token = AtomicReference<String?>(null)

    fun getToken(): String {
        return token.get() ?: runBlocking {
            refresh()
            token.get() ?: ""
        }
    }

    suspend fun refresh() {
        try {
            val response = apiService.getToken(
                clientId = credentials.clientId,
                clientSecret = credentials.clientSecret
            )
            token.set(response.accessToken)
        } catch (e: Exception) {
            // Log error
        }
    }
}
