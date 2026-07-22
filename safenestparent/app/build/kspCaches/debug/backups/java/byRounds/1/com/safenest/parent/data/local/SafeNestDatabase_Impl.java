package com.safenest.parent.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.safenest.parent.data.local.dao.CachedAlertDao;
import com.safenest.parent.data.local.dao.CachedAlertDao_Impl;
import com.safenest.parent.data.local.dao.CachedAppSessionDao;
import com.safenest.parent.data.local.dao.CachedAppSessionDao_Impl;
import com.safenest.parent.data.local.dao.CachedChildStatusDao;
import com.safenest.parent.data.local.dao.CachedChildStatusDao_Impl;
import com.safenest.parent.data.local.dao.CachedLocationDao;
import com.safenest.parent.data.local.dao.CachedLocationDao_Impl;
import com.safenest.parent.data.local.dao.CachedMessageDao;
import com.safenest.parent.data.local.dao.CachedMessageDao_Impl;
import com.safenest.parent.data.local.dao.CachedReportDao;
import com.safenest.parent.data.local.dao.CachedReportDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SafeNestDatabase_Impl extends SafeNestDatabase {
  private volatile CachedMessageDao _cachedMessageDao;

  private volatile CachedLocationDao _cachedLocationDao;

  private volatile CachedAlertDao _cachedAlertDao;

  private volatile CachedAppSessionDao _cachedAppSessionDao;

  private volatile CachedReportDao _cachedReportDao;

  private volatile CachedChildStatusDao _cachedChildStatusDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `messages` (`id` TEXT NOT NULL, `platform` TEXT NOT NULL, `direction` TEXT NOT NULL, `contactName` TEXT NOT NULL, `messageText` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `locations` (`id` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `alerts` (`id` TEXT NOT NULL, `type` TEXT NOT NULL, `severity` TEXT NOT NULL, `title` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_sessions` (`id` TEXT NOT NULL, `packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `durationSeconds` INTEGER NOT NULL, `startTime` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `reports` (`date` TEXT NOT NULL, `wellnessScore` INTEGER NOT NULL, `totalScreenSeconds` INTEGER NOT NULL, PRIMARY KEY(`date`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `child_status` (`childId` TEXT NOT NULL, `online` INTEGER NOT NULL, `lastSeen` INTEGER NOT NULL, `batteryLevel` INTEGER NOT NULL, `batteryCharging` INTEGER NOT NULL, `networkType` TEXT NOT NULL, `wifiName` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `accuracy` REAL NOT NULL, `speed` REAL NOT NULL, `locationUpdatedAt` INTEGER NOT NULL, `currentApp` TEXT NOT NULL, `screenOn` INTEGER NOT NULL, `lastSync` INTEGER NOT NULL, PRIMARY KEY(`childId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5989947ade798775af0985a445f095f6')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `messages`");
        db.execSQL("DROP TABLE IF EXISTS `locations`");
        db.execSQL("DROP TABLE IF EXISTS `alerts`");
        db.execSQL("DROP TABLE IF EXISTS `app_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `reports`");
        db.execSQL("DROP TABLE IF EXISTS `child_status`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsMessages = new HashMap<String, TableInfo.Column>(6);
        _columnsMessages.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("platform", new TableInfo.Column("platform", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("direction", new TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("contactName", new TableInfo.Column("contactName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("messageText", new TableInfo.Column("messageText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMessages = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMessages = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMessages = new TableInfo("messages", _columnsMessages, _foreignKeysMessages, _indicesMessages);
        final TableInfo _existingMessages = TableInfo.read(db, "messages");
        if (!_infoMessages.equals(_existingMessages)) {
          return new RoomOpenHelper.ValidationResult(false, "messages(com.safenest.parent.data.local.entities.CachedMessageEntity).\n"
                  + " Expected:\n" + _infoMessages + "\n"
                  + " Found:\n" + _existingMessages);
        }
        final HashMap<String, TableInfo.Column> _columnsLocations = new HashMap<String, TableInfo.Column>(4);
        _columnsLocations.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLocations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLocations = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLocations = new TableInfo("locations", _columnsLocations, _foreignKeysLocations, _indicesLocations);
        final TableInfo _existingLocations = TableInfo.read(db, "locations");
        if (!_infoLocations.equals(_existingLocations)) {
          return new RoomOpenHelper.ValidationResult(false, "locations(com.safenest.parent.data.local.entities.CachedLocationEntity).\n"
                  + " Expected:\n" + _infoLocations + "\n"
                  + " Found:\n" + _existingLocations);
        }
        final HashMap<String, TableInfo.Column> _columnsAlerts = new HashMap<String, TableInfo.Column>(5);
        _columnsAlerts.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("severity", new TableInfo.Column("severity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAlerts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAlerts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAlerts = new TableInfo("alerts", _columnsAlerts, _foreignKeysAlerts, _indicesAlerts);
        final TableInfo _existingAlerts = TableInfo.read(db, "alerts");
        if (!_infoAlerts.equals(_existingAlerts)) {
          return new RoomOpenHelper.ValidationResult(false, "alerts(com.safenest.parent.data.local.entities.CachedAlertEntity).\n"
                  + " Expected:\n" + _infoAlerts + "\n"
                  + " Found:\n" + _existingAlerts);
        }
        final HashMap<String, TableInfo.Column> _columnsAppSessions = new HashMap<String, TableInfo.Column>(5);
        _columnsAppSessions.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("durationSeconds", new TableInfo.Column("durationSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppSessions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppSessions = new TableInfo("app_sessions", _columnsAppSessions, _foreignKeysAppSessions, _indicesAppSessions);
        final TableInfo _existingAppSessions = TableInfo.read(db, "app_sessions");
        if (!_infoAppSessions.equals(_existingAppSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "app_sessions(com.safenest.parent.data.local.entities.CachedAppSessionEntity).\n"
                  + " Expected:\n" + _infoAppSessions + "\n"
                  + " Found:\n" + _existingAppSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsReports = new HashMap<String, TableInfo.Column>(3);
        _columnsReports.put("date", new TableInfo.Column("date", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReports.put("wellnessScore", new TableInfo.Column("wellnessScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReports.put("totalScreenSeconds", new TableInfo.Column("totalScreenSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReports = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesReports = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoReports = new TableInfo("reports", _columnsReports, _foreignKeysReports, _indicesReports);
        final TableInfo _existingReports = TableInfo.read(db, "reports");
        if (!_infoReports.equals(_existingReports)) {
          return new RoomOpenHelper.ValidationResult(false, "reports(com.safenest.parent.data.local.entities.CachedReportEntity).\n"
                  + " Expected:\n" + _infoReports + "\n"
                  + " Found:\n" + _existingReports);
        }
        final HashMap<String, TableInfo.Column> _columnsChildStatus = new HashMap<String, TableInfo.Column>(15);
        _columnsChildStatus.put("childId", new TableInfo.Column("childId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("online", new TableInfo.Column("online", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("lastSeen", new TableInfo.Column("lastSeen", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("batteryLevel", new TableInfo.Column("batteryLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("batteryCharging", new TableInfo.Column("batteryCharging", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("networkType", new TableInfo.Column("networkType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("wifiName", new TableInfo.Column("wifiName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("accuracy", new TableInfo.Column("accuracy", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("speed", new TableInfo.Column("speed", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("locationUpdatedAt", new TableInfo.Column("locationUpdatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("currentApp", new TableInfo.Column("currentApp", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("screenOn", new TableInfo.Column("screenOn", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildStatus.put("lastSync", new TableInfo.Column("lastSync", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysChildStatus = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesChildStatus = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoChildStatus = new TableInfo("child_status", _columnsChildStatus, _foreignKeysChildStatus, _indicesChildStatus);
        final TableInfo _existingChildStatus = TableInfo.read(db, "child_status");
        if (!_infoChildStatus.equals(_existingChildStatus)) {
          return new RoomOpenHelper.ValidationResult(false, "child_status(com.safenest.parent.data.local.entities.CachedChildStatusEntity).\n"
                  + " Expected:\n" + _infoChildStatus + "\n"
                  + " Found:\n" + _existingChildStatus);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "5989947ade798775af0985a445f095f6", "ef874c6e55ff621b3ccfa9524de9cd01");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "messages","locations","alerts","app_sessions","reports","child_status");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `messages`");
      _db.execSQL("DELETE FROM `locations`");
      _db.execSQL("DELETE FROM `alerts`");
      _db.execSQL("DELETE FROM `app_sessions`");
      _db.execSQL("DELETE FROM `reports`");
      _db.execSQL("DELETE FROM `child_status`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CachedMessageDao.class, CachedMessageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CachedLocationDao.class, CachedLocationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CachedAlertDao.class, CachedAlertDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CachedAppSessionDao.class, CachedAppSessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CachedReportDao.class, CachedReportDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CachedChildStatusDao.class, CachedChildStatusDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CachedMessageDao cachedMessageDao() {
    if (_cachedMessageDao != null) {
      return _cachedMessageDao;
    } else {
      synchronized(this) {
        if(_cachedMessageDao == null) {
          _cachedMessageDao = new CachedMessageDao_Impl(this);
        }
        return _cachedMessageDao;
      }
    }
  }

  @Override
  public CachedLocationDao cachedLocationDao() {
    if (_cachedLocationDao != null) {
      return _cachedLocationDao;
    } else {
      synchronized(this) {
        if(_cachedLocationDao == null) {
          _cachedLocationDao = new CachedLocationDao_Impl(this);
        }
        return _cachedLocationDao;
      }
    }
  }

  @Override
  public CachedAlertDao cachedAlertDao() {
    if (_cachedAlertDao != null) {
      return _cachedAlertDao;
    } else {
      synchronized(this) {
        if(_cachedAlertDao == null) {
          _cachedAlertDao = new CachedAlertDao_Impl(this);
        }
        return _cachedAlertDao;
      }
    }
  }

  @Override
  public CachedAppSessionDao cachedAppSessionDao() {
    if (_cachedAppSessionDao != null) {
      return _cachedAppSessionDao;
    } else {
      synchronized(this) {
        if(_cachedAppSessionDao == null) {
          _cachedAppSessionDao = new CachedAppSessionDao_Impl(this);
        }
        return _cachedAppSessionDao;
      }
    }
  }

  @Override
  public CachedReportDao cachedReportDao() {
    if (_cachedReportDao != null) {
      return _cachedReportDao;
    } else {
      synchronized(this) {
        if(_cachedReportDao == null) {
          _cachedReportDao = new CachedReportDao_Impl(this);
        }
        return _cachedReportDao;
      }
    }
  }

  @Override
  public CachedChildStatusDao cachedChildStatusDao() {
    if (_cachedChildStatusDao != null) {
      return _cachedChildStatusDao;
    } else {
      synchronized(this) {
        if(_cachedChildStatusDao == null) {
          _cachedChildStatusDao = new CachedChildStatusDao_Impl(this);
        }
        return _cachedChildStatusDao;
      }
    }
  }
}
