package com.safaricom.mxl.sdk.repository.impl

import android.content.SharedPreferences
import com.safaricom.mxl.sdk.repository.SessionRepository
import java.util.*

class SessionRepositoryImpl(private val prefs: SharedPreferences) : SessionRepository {

    override fun loadOrCreateSessionId(): String {
        return prefs.getString(KEY_SESSION_ID, null) ?: createSession()
    }

    override fun saveSessionId(id: String) {
        prefs.edit().putString(KEY_SESSION_ID, id).apply()
    }

    override fun saveCounters(events: Int, crashes: Int, screens: Int) {
        prefs.edit()
            .putInt(KEY_EVENT_COUNT, events)
            .putInt(KEY_CRASH_COUNT, crashes)
            .putInt(KEY_SCREEN_COUNT, screens)
            .apply()
    }

    override fun saveUserId(userId: String?) {
        if (userId == null) prefs.edit().remove(KEY_USER_ID).apply()
        else prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    override fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    private fun createSession(): String {
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_SESSION_ID, id).apply()
        return id
    }

    companion object {
        private const val KEY_SESSION_ID   = "session_id"
        private const val KEY_EVENT_COUNT  = "event_count"
        private const val KEY_CRASH_COUNT  = "crash_count"
        private const val KEY_SCREEN_COUNT = "screen_count"
        private const val KEY_USER_ID      = "user_id"
    }
}
