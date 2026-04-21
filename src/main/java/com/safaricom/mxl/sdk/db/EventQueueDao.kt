package com.safaricom.mxl.sdk.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safaricom.mxl.sdk.model.entity.QueuedEvent

@Dao
interface EventQueueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: QueuedEvent)

    @Query("""
        SELECT * FROM event_queue WHERE transmitted = 0
        ORDER BY priority DESC, timestamp ASC LIMIT :batchSize
    """)
    suspend fun getNextBatch(batchSize: Int = 100): List<QueuedEvent>

    @Query("UPDATE event_queue SET transmitted = 1 WHERE id IN (:ids)")
    suspend fun markTransmitted(ids: List<String>): Int

    @Query("DELETE FROM event_queue WHERE transmitted = 1")
    suspend fun deleteTransmitted(): Int

    @Query("SELECT COUNT(*) FROM event_queue WHERE transmitted = 0")
    suspend fun pendingCount(): Int

    @Query("""
        DELETE FROM event_queue WHERE id IN (
            SELECT id FROM event_queue
            WHERE transmitted = 0 AND eventType != 'crash'
            ORDER BY priority ASC, timestamp ASC LIMIT :count
        )
    """)
    suspend fun evictOldest(count: Int): Int
}
