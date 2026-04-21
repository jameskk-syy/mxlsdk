package com.safaricom.mxl.sdk.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.safaricom.mxl.sdk.model.entity.QueuedEvent
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class EventQueueDao_Impl(
  __db: RoomDatabase,
) : EventQueueDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfQueuedEvent: EntityInsertAdapter<QueuedEvent>
  init {
    this.__db = __db
    this.__insertAdapterOfQueuedEvent = object : EntityInsertAdapter<QueuedEvent>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `event_queue` (`id`,`eventType`,`priority`,`timestamp`,`payload`,`sessionId`,`transmitted`,`retryCount`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: QueuedEvent) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.eventType)
        statement.bindLong(3, entity.priority.toLong())
        statement.bindLong(4, entity.timestamp)
        statement.bindText(5, entity.payload)
        statement.bindText(6, entity.sessionId)
        val _tmp: Int = if (entity.transmitted) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.retryCount.toLong())
      }
    }
  }

  public override suspend fun insert(event: QueuedEvent): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfQueuedEvent.insert(_connection, event)
  }

  public override suspend fun getNextBatch(batchSize: Int): List<QueuedEvent> {
    val _sql: String = """
        |
        |        SELECT * FROM event_queue WHERE transmitted = 0
        |        ORDER BY priority DESC, timestamp ASC LIMIT ?
        |    
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, batchSize.toLong())
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfEventType: Int = getColumnIndexOrThrow(_stmt, "eventType")
        val _cursorIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _cursorIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _cursorIndexOfPayload: Int = getColumnIndexOrThrow(_stmt, "payload")
        val _cursorIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _cursorIndexOfTransmitted: Int = getColumnIndexOrThrow(_stmt, "transmitted")
        val _cursorIndexOfRetryCount: Int = getColumnIndexOrThrow(_stmt, "retryCount")
        val _result: MutableList<QueuedEvent> = mutableListOf()
        while (_stmt.step()) {
          val _item: QueuedEvent
          val _tmpId: String
          _tmpId = _stmt.getText(_cursorIndexOfId)
          val _tmpEventType: String
          _tmpEventType = _stmt.getText(_cursorIndexOfEventType)
          val _tmpPriority: Int
          _tmpPriority = _stmt.getLong(_cursorIndexOfPriority).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_cursorIndexOfTimestamp)
          val _tmpPayload: String
          _tmpPayload = _stmt.getText(_cursorIndexOfPayload)
          val _tmpSessionId: String
          _tmpSessionId = _stmt.getText(_cursorIndexOfSessionId)
          val _tmpTransmitted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfTransmitted).toInt()
          _tmpTransmitted = _tmp != 0
          val _tmpRetryCount: Int
          _tmpRetryCount = _stmt.getLong(_cursorIndexOfRetryCount).toInt()
          _item =
              QueuedEvent(_tmpId,_tmpEventType,_tmpPriority,_tmpTimestamp,_tmpPayload,_tmpSessionId,_tmpTransmitted,_tmpRetryCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun pendingCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM event_queue WHERE transmitted = 0"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markTransmitted(ids: List<String>): Int {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE event_queue SET transmitted = 1 WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in ids) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTransmitted(): Int {
    val _sql: String = "DELETE FROM event_queue WHERE transmitted = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun evictOldest(count: Int): Int {
    val _sql: String = """
        |
        |        DELETE FROM event_queue WHERE id IN (
        |            SELECT id FROM event_queue
        |            WHERE transmitted = 0 AND eventType != 'crash'
        |            ORDER BY priority ASC, timestamp ASC LIMIT ?
        |        )
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, count.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
