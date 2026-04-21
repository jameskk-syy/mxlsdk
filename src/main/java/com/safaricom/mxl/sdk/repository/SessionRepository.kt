package com.safaricom.mxl.sdk.repository

interface SessionRepository {
    fun loadOrCreateSessionId(): String
    fun saveSessionId(id: String)
    fun saveCounters(events: Int, crashes: Int, screens: Int)
    fun saveUserId(userId: String?)
    fun getUserId(): String?
}
