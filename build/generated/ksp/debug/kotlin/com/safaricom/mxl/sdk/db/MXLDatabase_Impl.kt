package com.safaricom.mxl.sdk.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class MXLDatabase_Impl : MXLDatabase() {
  private val _eventQueueDao: Lazy<EventQueueDao> = lazy {
    EventQueueDao_Impl(this)
  }


  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "aacca5ed6d4cf51dcafef8b50ebf5739", "8b88322002d4d2d08cf997509d28f415") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `event_queue` (`id` TEXT NOT NULL, `eventType` TEXT NOT NULL, `priority` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `payload` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `transmitted` INTEGER NOT NULL, `retryCount` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_event_queue_priority` ON `event_queue` (`priority`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_event_queue_timestamp` ON `event_queue` (`timestamp`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_event_queue_transmitted` ON `event_queue` (`transmitted`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'aacca5ed6d4cf51dcafef8b50ebf5739')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `event_queue`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsEventQueue: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEventQueue.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("eventType", TableInfo.Column("eventType", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("priority", TableInfo.Column("priority", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("payload", TableInfo.Column("payload", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("sessionId", TableInfo.Column("sessionId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("transmitted", TableInfo.Column("transmitted", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEventQueue.put("retryCount", TableInfo.Column("retryCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEventQueue: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesEventQueue: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesEventQueue.add(TableInfo.Index("index_event_queue_priority", false,
            listOf("priority"), listOf("ASC")))
        _indicesEventQueue.add(TableInfo.Index("index_event_queue_timestamp", false,
            listOf("timestamp"), listOf("ASC")))
        _indicesEventQueue.add(TableInfo.Index("index_event_queue_transmitted", false,
            listOf("transmitted"), listOf("ASC")))
        val _infoEventQueue: TableInfo = TableInfo("event_queue", _columnsEventQueue,
            _foreignKeysEventQueue, _indicesEventQueue)
        val _existingEventQueue: TableInfo = read(connection, "event_queue")
        if (!_infoEventQueue.equals(_existingEventQueue)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |event_queue(com.safaricom.mxl.sdk.model.entity.QueuedEvent).
              | Expected:
              |""".trimMargin() + _infoEventQueue + """
              |
              | Found:
              |""".trimMargin() + _existingEventQueue)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "event_queue")
  }

  public override fun clearAllTables() {
    super.performClear(false, "event_queue")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(EventQueueDao::class, EventQueueDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun eventQueueDao(): EventQueueDao = _eventQueueDao.value
}
