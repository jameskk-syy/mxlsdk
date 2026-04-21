package com.safaricom.mxl.sdk.model.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "event_queue",
        indices = [Index("priority"), Index("timestamp"), Index("transmitted")])
data class QueuedEvent(
    @PrimaryKey val id: String,
    val eventType: String,
    val priority: Int,
    val timestamp: Long,
    val payload: String,         // Gson-serialised event data
    val sessionId: String,
    val transmitted: Boolean = false,
    val retryCount: Int = 0
)

// Priority constants
object EventPriority {
    const val CRASH       = 100
    const val ERROR       = 80
    const val NETWORK     = 60
    const val PERFORMANCE = 40
    const val INTERACTION = 40
    const val PUSH        = 30
    const val SESSION     = 30
    const val LOG         = 20
    const val CUSTOM      = 20
    const val REPLAY      = 20
}
