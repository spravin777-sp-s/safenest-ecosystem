package com.safenest.child.core.data.local;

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
import com.safenest.child.core.data.local.dao.AlertDao;
import com.safenest.child.core.data.local.dao.AlertDao_Impl;
import com.safenest.child.core.data.local.dao.CallDao;
import com.safenest.child.core.data.local.dao.CallDao_Impl;
import com.safenest.child.core.data.local.dao.ClipboardDao;
import com.safenest.child.core.data.local.dao.ClipboardDao_Impl;
import com.safenest.child.core.data.local.dao.DailyReportDao;
import com.safenest.child.core.data.local.dao.DailyReportDao_Impl;
import com.safenest.child.core.data.local.dao.DeviceEventDao;
import com.safenest.child.core.data.local.dao.DeviceEventDao_Impl;
import com.safenest.child.core.data.local.dao.GeofenceEventDao;
import com.safenest.child.core.data.local.dao.GeofenceEventDao_Impl;
import com.safenest.child.core.data.local.dao.KeywordHitDao;
import com.safenest.child.core.data.local.dao.KeywordHitDao_Impl;
import com.safenest.child.core.data.local.dao.LocationDao;
import com.safenest.child.core.data.local.dao.LocationDao_Impl;
import com.safenest.child.core.data.local.dao.MediaUploadQueueDao;
import com.safenest.child.core.data.local.dao.MediaUploadQueueDao_Impl;
import com.safenest.child.core.data.local.dao.MessageDao;
import com.safenest.child.core.data.local.dao.MessageDao_Impl;
import com.safenest.child.core.data.local.dao.MonitoringRecordDao;
import com.safenest.child.core.data.local.dao.MonitoringRecordDao_Impl;
import com.safenest.child.core.data.local.dao.SearchDao;
import com.safenest.child.core.data.local.dao.SearchDao_Impl;
import com.safenest.child.core.data.local.dao.SessionDao;
import com.safenest.child.core.data.local.dao.SessionDao_Impl;
import com.safenest.child.core.data.local.dao.SosEventDao;
import com.safenest.child.core.data.local.dao.SosEventDao_Impl;
import com.safenest.child.core.data.local.dao.WebHistoryDao;
import com.safenest.child.core.data.local.dao.WebHistoryDao_Impl;
import com.safenest.child.vault.data.VaultDao;
import com.safenest.child.vault.data.VaultDao_Impl;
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
  private volatile MessageDao _messageDao;

  private volatile SessionDao _sessionDao;

  private volatile LocationDao _locationDao;

  private volatile CallDao _callDao;

  private volatile WebHistoryDao _webHistoryDao;

  private volatile SearchDao _searchDao;

  private volatile DeviceEventDao _deviceEventDao;

  private volatile ClipboardDao _clipboardDao;

  private volatile MediaUploadQueueDao _mediaUploadQueueDao;

  private volatile SosEventDao _sosEventDao;

  private volatile MonitoringRecordDao _monitoringRecordDao;

  private volatile AlertDao _alertDao;

  private volatile KeywordHitDao _keywordHitDao;

  private volatile GeofenceEventDao _geofenceEventDao;

  private volatile DailyReportDao _dailyReportDao;

  private volatile VaultDao _vaultDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `platform` TEXT NOT NULL, `direction` TEXT NOT NULL, `contactName` TEXT NOT NULL, `contactId` TEXT NOT NULL, `isKnownContact` INTEGER NOT NULL, `messageText` TEXT NOT NULL, `mediaType` TEXT NOT NULL, `mediaUrl` TEXT NOT NULL, `aiFlags` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `appIconUrl` TEXT NOT NULL, `category` TEXT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `address` TEXT NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `locations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `accuracy` REAL NOT NULL, `speed` REAL NOT NULL, `altitude` REAL NOT NULL, `address` TEXT NOT NULL, `placeName` TEXT NOT NULL, `zoneId` TEXT NOT NULL, `zoneName` TEXT NOT NULL, `networkType` TEXT NOT NULL, `wifiName` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `calls` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `contactName` TEXT NOT NULL, `contactNumber` TEXT NOT NULL, `isKnownContact` INTEGER NOT NULL, `direction` TEXT NOT NULL, `durationSeconds` INTEGER NOT NULL, `platform` TEXT NOT NULL, `recordingUrl` TEXT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `web_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `url` TEXT NOT NULL, `domain` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `isBlocked` INTEGER NOT NULL, `browser` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `searches` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `query` TEXT NOT NULL, `platform` TEXT NOT NULL, `isFlagged` INTEGER NOT NULL, `flagReason` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `device_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `type` TEXT NOT NULL, `detail` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `clipboard` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `content` TEXT NOT NULL, `sourceApp` TEXT NOT NULL, `isFlagged` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `media_upload_queue` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `localFilePath` TEXT NOT NULL, `folder` TEXT NOT NULL, `resourceType` TEXT NOT NULL, `uploadedAt` INTEGER, `cloudinaryUrl` TEXT, `retryCount` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `sos_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `address` TEXT NOT NULL, `audioUrl` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `resolvedAt` INTEGER, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `monitoring_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recordId` TEXT NOT NULL, `childId` TEXT NOT NULL, `type` TEXT NOT NULL, `scheduledAt` INTEGER NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `fileUrl` TEXT NOT NULL, `fileSize` INTEGER NOT NULL, `status` TEXT NOT NULL, `errorMessage` TEXT NOT NULL, `peakDecibels` REAL NOT NULL, `avgDecibels` REAL NOT NULL, `cameraMode` TEXT NOT NULL, `resolution` TEXT NOT NULL, `frameCount` INTEGER NOT NULL, `fps` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `alerts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `type` TEXT NOT NULL, `severity` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `sourceApp` TEXT NOT NULL, `sourceData` TEXT NOT NULL, `isRead` INTEGER NOT NULL, `isDismissed` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `keyword_hits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `keyword` TEXT NOT NULL, `category` TEXT NOT NULL, `context` TEXT NOT NULL, `sourceApp` TEXT NOT NULL, `contactName` TEXT NOT NULL, `severity` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `geofence_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `zoneId` TEXT NOT NULL, `zoneName` TEXT NOT NULL, `type` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `timestamp` INTEGER NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `daily_reports` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `childId` TEXT NOT NULL, `date` TEXT NOT NULL, `wellnessScore` INTEGER NOT NULL, `totalScreenSeconds` INTEGER NOT NULL, `totalMessages` INTEGER NOT NULL, `totalCalls` INTEGER NOT NULL, `totalAlerts` INTEGER NOT NULL, `locationsVisited` INTEGER NOT NULL, `sitesVisited` INTEGER NOT NULL, `aiSummary` TEXT NOT NULL, `recommendations` TEXT NOT NULL, `isUploaded` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `vault_config` (`id` INTEGER NOT NULL, `pinHash` TEXT NOT NULL, `vaultEnabled` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `livekit_metadata` (`roomId` TEXT NOT NULL, `token` TEXT NOT NULL, `url` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`roomId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '7b1a9a285165db3d6be378ee0fd5f821')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `messages`");
        db.execSQL("DROP TABLE IF EXISTS `app_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `locations`");
        db.execSQL("DROP TABLE IF EXISTS `calls`");
        db.execSQL("DROP TABLE IF EXISTS `web_history`");
        db.execSQL("DROP TABLE IF EXISTS `searches`");
        db.execSQL("DROP TABLE IF EXISTS `device_events`");
        db.execSQL("DROP TABLE IF EXISTS `clipboard`");
        db.execSQL("DROP TABLE IF EXISTS `media_upload_queue`");
        db.execSQL("DROP TABLE IF EXISTS `sos_events`");
        db.execSQL("DROP TABLE IF EXISTS `monitoring_records`");
        db.execSQL("DROP TABLE IF EXISTS `alerts`");
        db.execSQL("DROP TABLE IF EXISTS `keyword_hits`");
        db.execSQL("DROP TABLE IF EXISTS `geofence_events`");
        db.execSQL("DROP TABLE IF EXISTS `daily_reports`");
        db.execSQL("DROP TABLE IF EXISTS `vault_config`");
        db.execSQL("DROP TABLE IF EXISTS `livekit_metadata`");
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
        final HashMap<String, TableInfo.Column> _columnsMessages = new HashMap<String, TableInfo.Column>(13);
        _columnsMessages.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("platform", new TableInfo.Column("platform", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("direction", new TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("contactName", new TableInfo.Column("contactName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("contactId", new TableInfo.Column("contactId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("isKnownContact", new TableInfo.Column("isKnownContact", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("messageText", new TableInfo.Column("messageText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("mediaType", new TableInfo.Column("mediaType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("mediaUrl", new TableInfo.Column("mediaUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("aiFlags", new TableInfo.Column("aiFlags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessages.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMessages = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMessages = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMessages = new TableInfo("messages", _columnsMessages, _foreignKeysMessages, _indicesMessages);
        final TableInfo _existingMessages = TableInfo.read(db, "messages");
        if (!_infoMessages.equals(_existingMessages)) {
          return new RoomOpenHelper.ValidationResult(false, "messages(com.safenest.child.core.data.local.entity.MessageEntity).\n"
                  + " Expected:\n" + _infoMessages + "\n"
                  + " Found:\n" + _existingMessages);
        }
        final HashMap<String, TableInfo.Column> _columnsAppSessions = new HashMap<String, TableInfo.Column>(13);
        _columnsAppSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("appIconUrl", new TableInfo.Column("appIconUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("endTime", new TableInfo.Column("endTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("durationSeconds", new TableInfo.Column("durationSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSessions.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppSessions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppSessions = new TableInfo("app_sessions", _columnsAppSessions, _foreignKeysAppSessions, _indicesAppSessions);
        final TableInfo _existingAppSessions = TableInfo.read(db, "app_sessions");
        if (!_infoAppSessions.equals(_existingAppSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "app_sessions(com.safenest.child.core.data.local.entity.SessionEntity).\n"
                  + " Expected:\n" + _infoAppSessions + "\n"
                  + " Found:\n" + _existingAppSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsLocations = new HashMap<String, TableInfo.Column>(15);
        _columnsLocations.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("accuracy", new TableInfo.Column("accuracy", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("speed", new TableInfo.Column("speed", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("altitude", new TableInfo.Column("altitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("placeName", new TableInfo.Column("placeName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("zoneId", new TableInfo.Column("zoneId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("zoneName", new TableInfo.Column("zoneName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("networkType", new TableInfo.Column("networkType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("wifiName", new TableInfo.Column("wifiName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLocations.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLocations = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLocations = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLocations = new TableInfo("locations", _columnsLocations, _foreignKeysLocations, _indicesLocations);
        final TableInfo _existingLocations = TableInfo.read(db, "locations");
        if (!_infoLocations.equals(_existingLocations)) {
          return new RoomOpenHelper.ValidationResult(false, "locations(com.safenest.child.core.data.local.entity.LocationEntity).\n"
                  + " Expected:\n" + _infoLocations + "\n"
                  + " Found:\n" + _existingLocations);
        }
        final HashMap<String, TableInfo.Column> _columnsCalls = new HashMap<String, TableInfo.Column>(12);
        _columnsCalls.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("contactName", new TableInfo.Column("contactName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("contactNumber", new TableInfo.Column("contactNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("isKnownContact", new TableInfo.Column("isKnownContact", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("direction", new TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("durationSeconds", new TableInfo.Column("durationSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("platform", new TableInfo.Column("platform", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("recordingUrl", new TableInfo.Column("recordingUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("endTime", new TableInfo.Column("endTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalls.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCalls = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCalls = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCalls = new TableInfo("calls", _columnsCalls, _foreignKeysCalls, _indicesCalls);
        final TableInfo _existingCalls = TableInfo.read(db, "calls");
        if (!_infoCalls.equals(_existingCalls)) {
          return new RoomOpenHelper.ValidationResult(false, "calls(com.safenest.child.core.data.local.entity.CallEntity).\n"
                  + " Expected:\n" + _infoCalls + "\n"
                  + " Found:\n" + _existingCalls);
        }
        final HashMap<String, TableInfo.Column> _columnsWebHistory = new HashMap<String, TableInfo.Column>(10);
        _columnsWebHistory.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("url", new TableInfo.Column("url", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("domain", new TableInfo.Column("domain", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("isBlocked", new TableInfo.Column("isBlocked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("browser", new TableInfo.Column("browser", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWebHistory.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWebHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWebHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoWebHistory = new TableInfo("web_history", _columnsWebHistory, _foreignKeysWebHistory, _indicesWebHistory);
        final TableInfo _existingWebHistory = TableInfo.read(db, "web_history");
        if (!_infoWebHistory.equals(_existingWebHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "web_history(com.safenest.child.core.data.local.entity.WebHistoryEntity).\n"
                  + " Expected:\n" + _infoWebHistory + "\n"
                  + " Found:\n" + _existingWebHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsSearches = new HashMap<String, TableInfo.Column>(8);
        _columnsSearches.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("query", new TableInfo.Column("query", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("platform", new TableInfo.Column("platform", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("isFlagged", new TableInfo.Column("isFlagged", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("flagReason", new TableInfo.Column("flagReason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSearches.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSearches = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSearches = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSearches = new TableInfo("searches", _columnsSearches, _foreignKeysSearches, _indicesSearches);
        final TableInfo _existingSearches = TableInfo.read(db, "searches");
        if (!_infoSearches.equals(_existingSearches)) {
          return new RoomOpenHelper.ValidationResult(false, "searches(com.safenest.child.core.data.local.entity.SearchEntity).\n"
                  + " Expected:\n" + _infoSearches + "\n"
                  + " Found:\n" + _existingSearches);
        }
        final HashMap<String, TableInfo.Column> _columnsDeviceEvents = new HashMap<String, TableInfo.Column>(6);
        _columnsDeviceEvents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeviceEvents.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeviceEvents.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeviceEvents.put("detail", new TableInfo.Column("detail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeviceEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeviceEvents.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDeviceEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDeviceEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDeviceEvents = new TableInfo("device_events", _columnsDeviceEvents, _foreignKeysDeviceEvents, _indicesDeviceEvents);
        final TableInfo _existingDeviceEvents = TableInfo.read(db, "device_events");
        if (!_infoDeviceEvents.equals(_existingDeviceEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "device_events(com.safenest.child.core.data.local.entity.DeviceEventEntity).\n"
                  + " Expected:\n" + _infoDeviceEvents + "\n"
                  + " Found:\n" + _existingDeviceEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsClipboard = new HashMap<String, TableInfo.Column>(7);
        _columnsClipboard.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("sourceApp", new TableInfo.Column("sourceApp", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("isFlagged", new TableInfo.Column("isFlagged", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClipboard.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysClipboard = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesClipboard = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoClipboard = new TableInfo("clipboard", _columnsClipboard, _foreignKeysClipboard, _indicesClipboard);
        final TableInfo _existingClipboard = TableInfo.read(db, "clipboard");
        if (!_infoClipboard.equals(_existingClipboard)) {
          return new RoomOpenHelper.ValidationResult(false, "clipboard(com.safenest.child.core.data.local.entity.ClipboardEntity).\n"
                  + " Expected:\n" + _infoClipboard + "\n"
                  + " Found:\n" + _existingClipboard);
        }
        final HashMap<String, TableInfo.Column> _columnsMediaUploadQueue = new HashMap<String, TableInfo.Column>(9);
        _columnsMediaUploadQueue.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("localFilePath", new TableInfo.Column("localFilePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("folder", new TableInfo.Column("folder", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("resourceType", new TableInfo.Column("resourceType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("uploadedAt", new TableInfo.Column("uploadedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("cloudinaryUrl", new TableInfo.Column("cloudinaryUrl", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("retryCount", new TableInfo.Column("retryCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediaUploadQueue.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMediaUploadQueue = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMediaUploadQueue = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMediaUploadQueue = new TableInfo("media_upload_queue", _columnsMediaUploadQueue, _foreignKeysMediaUploadQueue, _indicesMediaUploadQueue);
        final TableInfo _existingMediaUploadQueue = TableInfo.read(db, "media_upload_queue");
        if (!_infoMediaUploadQueue.equals(_existingMediaUploadQueue)) {
          return new RoomOpenHelper.ValidationResult(false, "media_upload_queue(com.safenest.child.core.data.local.entity.MediaUploadQueueEntity).\n"
                  + " Expected:\n" + _infoMediaUploadQueue + "\n"
                  + " Found:\n" + _existingMediaUploadQueue);
        }
        final HashMap<String, TableInfo.Column> _columnsSosEvents = new HashMap<String, TableInfo.Column>(9);
        _columnsSosEvents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("audioUrl", new TableInfo.Column("audioUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("resolvedAt", new TableInfo.Column("resolvedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSosEvents.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSosEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSosEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSosEvents = new TableInfo("sos_events", _columnsSosEvents, _foreignKeysSosEvents, _indicesSosEvents);
        final TableInfo _existingSosEvents = TableInfo.read(db, "sos_events");
        if (!_infoSosEvents.equals(_existingSosEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "sos_events(com.safenest.child.core.data.local.entity.SosEventEntity).\n"
                  + " Expected:\n" + _infoSosEvents + "\n"
                  + " Found:\n" + _existingSosEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsMonitoringRecords = new HashMap<String, TableInfo.Column>(19);
        _columnsMonitoringRecords.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("recordId", new TableInfo.Column("recordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("scheduledAt", new TableInfo.Column("scheduledAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("startedAt", new TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("endedAt", new TableInfo.Column("endedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("fileUrl", new TableInfo.Column("fileUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("fileSize", new TableInfo.Column("fileSize", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("errorMessage", new TableInfo.Column("errorMessage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("peakDecibels", new TableInfo.Column("peakDecibels", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("avgDecibels", new TableInfo.Column("avgDecibels", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("cameraMode", new TableInfo.Column("cameraMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("resolution", new TableInfo.Column("resolution", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("frameCount", new TableInfo.Column("frameCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("fps", new TableInfo.Column("fps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMonitoringRecords.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMonitoringRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMonitoringRecords = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMonitoringRecords = new TableInfo("monitoring_records", _columnsMonitoringRecords, _foreignKeysMonitoringRecords, _indicesMonitoringRecords);
        final TableInfo _existingMonitoringRecords = TableInfo.read(db, "monitoring_records");
        if (!_infoMonitoringRecords.equals(_existingMonitoringRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "monitoring_records(com.safenest.child.core.data.local.entity.MonitoringRecordEntity).\n"
                  + " Expected:\n" + _infoMonitoringRecords + "\n"
                  + " Found:\n" + _existingMonitoringRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsAlerts = new HashMap<String, TableInfo.Column>(12);
        _columnsAlerts.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("severity", new TableInfo.Column("severity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("sourceApp", new TableInfo.Column("sourceApp", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("sourceData", new TableInfo.Column("sourceData", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("isRead", new TableInfo.Column("isRead", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("isDismissed", new TableInfo.Column("isDismissed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlerts.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAlerts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAlerts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAlerts = new TableInfo("alerts", _columnsAlerts, _foreignKeysAlerts, _indicesAlerts);
        final TableInfo _existingAlerts = TableInfo.read(db, "alerts");
        if (!_infoAlerts.equals(_existingAlerts)) {
          return new RoomOpenHelper.ValidationResult(false, "alerts(com.safenest.child.core.data.local.entity.AlertEntity).\n"
                  + " Expected:\n" + _infoAlerts + "\n"
                  + " Found:\n" + _existingAlerts);
        }
        final HashMap<String, TableInfo.Column> _columnsKeywordHits = new HashMap<String, TableInfo.Column>(10);
        _columnsKeywordHits.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("keyword", new TableInfo.Column("keyword", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("context", new TableInfo.Column("context", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("sourceApp", new TableInfo.Column("sourceApp", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("contactName", new TableInfo.Column("contactName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("severity", new TableInfo.Column("severity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsKeywordHits.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysKeywordHits = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesKeywordHits = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoKeywordHits = new TableInfo("keyword_hits", _columnsKeywordHits, _foreignKeysKeywordHits, _indicesKeywordHits);
        final TableInfo _existingKeywordHits = TableInfo.read(db, "keyword_hits");
        if (!_infoKeywordHits.equals(_existingKeywordHits)) {
          return new RoomOpenHelper.ValidationResult(false, "keyword_hits(com.safenest.child.core.data.local.entity.KeywordHitEntity).\n"
                  + " Expected:\n" + _infoKeywordHits + "\n"
                  + " Found:\n" + _existingKeywordHits);
        }
        final HashMap<String, TableInfo.Column> _columnsGeofenceEvents = new HashMap<String, TableInfo.Column>(9);
        _columnsGeofenceEvents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("zoneId", new TableInfo.Column("zoneId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("zoneName", new TableInfo.Column("zoneName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGeofenceEvents.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysGeofenceEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesGeofenceEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoGeofenceEvents = new TableInfo("geofence_events", _columnsGeofenceEvents, _foreignKeysGeofenceEvents, _indicesGeofenceEvents);
        final TableInfo _existingGeofenceEvents = TableInfo.read(db, "geofence_events");
        if (!_infoGeofenceEvents.equals(_existingGeofenceEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "geofence_events(com.safenest.child.core.data.local.entity.GeofenceEventEntity).\n"
                  + " Expected:\n" + _infoGeofenceEvents + "\n"
                  + " Found:\n" + _existingGeofenceEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsDailyReports = new HashMap<String, TableInfo.Column>(13);
        _columnsDailyReports.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("childId", new TableInfo.Column("childId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("wellnessScore", new TableInfo.Column("wellnessScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("totalScreenSeconds", new TableInfo.Column("totalScreenSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("totalMessages", new TableInfo.Column("totalMessages", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("totalCalls", new TableInfo.Column("totalCalls", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("totalAlerts", new TableInfo.Column("totalAlerts", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("locationsVisited", new TableInfo.Column("locationsVisited", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("sitesVisited", new TableInfo.Column("sitesVisited", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("aiSummary", new TableInfo.Column("aiSummary", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("recommendations", new TableInfo.Column("recommendations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyReports.put("isUploaded", new TableInfo.Column("isUploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDailyReports = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDailyReports = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDailyReports = new TableInfo("daily_reports", _columnsDailyReports, _foreignKeysDailyReports, _indicesDailyReports);
        final TableInfo _existingDailyReports = TableInfo.read(db, "daily_reports");
        if (!_infoDailyReports.equals(_existingDailyReports)) {
          return new RoomOpenHelper.ValidationResult(false, "daily_reports(com.safenest.child.core.data.local.entity.DailyReportEntity).\n"
                  + " Expected:\n" + _infoDailyReports + "\n"
                  + " Found:\n" + _existingDailyReports);
        }
        final HashMap<String, TableInfo.Column> _columnsVaultConfig = new HashMap<String, TableInfo.Column>(3);
        _columnsVaultConfig.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVaultConfig.put("pinHash", new TableInfo.Column("pinHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVaultConfig.put("vaultEnabled", new TableInfo.Column("vaultEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVaultConfig = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVaultConfig = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVaultConfig = new TableInfo("vault_config", _columnsVaultConfig, _foreignKeysVaultConfig, _indicesVaultConfig);
        final TableInfo _existingVaultConfig = TableInfo.read(db, "vault_config");
        if (!_infoVaultConfig.equals(_existingVaultConfig)) {
          return new RoomOpenHelper.ValidationResult(false, "vault_config(com.safenest.child.vault.data.VaultConfigEntity).\n"
                  + " Expected:\n" + _infoVaultConfig + "\n"
                  + " Found:\n" + _existingVaultConfig);
        }
        final HashMap<String, TableInfo.Column> _columnsLivekitMetadata = new HashMap<String, TableInfo.Column>(4);
        _columnsLivekitMetadata.put("roomId", new TableInfo.Column("roomId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLivekitMetadata.put("token", new TableInfo.Column("token", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLivekitMetadata.put("url", new TableInfo.Column("url", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLivekitMetadata.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLivekitMetadata = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLivekitMetadata = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLivekitMetadata = new TableInfo("livekit_metadata", _columnsLivekitMetadata, _foreignKeysLivekitMetadata, _indicesLivekitMetadata);
        final TableInfo _existingLivekitMetadata = TableInfo.read(db, "livekit_metadata");
        if (!_infoLivekitMetadata.equals(_existingLivekitMetadata)) {
          return new RoomOpenHelper.ValidationResult(false, "livekit_metadata(com.safenest.child.core.data.local.entity.LiveKitMetadataEntity).\n"
                  + " Expected:\n" + _infoLivekitMetadata + "\n"
                  + " Found:\n" + _existingLivekitMetadata);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "7b1a9a285165db3d6be378ee0fd5f821", "64d964c1b98f835fbe4435e60644b01f");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "messages","app_sessions","locations","calls","web_history","searches","device_events","clipboard","media_upload_queue","sos_events","monitoring_records","alerts","keyword_hits","geofence_events","daily_reports","vault_config","livekit_metadata");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `messages`");
      _db.execSQL("DELETE FROM `app_sessions`");
      _db.execSQL("DELETE FROM `locations`");
      _db.execSQL("DELETE FROM `calls`");
      _db.execSQL("DELETE FROM `web_history`");
      _db.execSQL("DELETE FROM `searches`");
      _db.execSQL("DELETE FROM `device_events`");
      _db.execSQL("DELETE FROM `clipboard`");
      _db.execSQL("DELETE FROM `media_upload_queue`");
      _db.execSQL("DELETE FROM `sos_events`");
      _db.execSQL("DELETE FROM `monitoring_records`");
      _db.execSQL("DELETE FROM `alerts`");
      _db.execSQL("DELETE FROM `keyword_hits`");
      _db.execSQL("DELETE FROM `geofence_events`");
      _db.execSQL("DELETE FROM `daily_reports`");
      _db.execSQL("DELETE FROM `vault_config`");
      _db.execSQL("DELETE FROM `livekit_metadata`");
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
    _typeConvertersMap.put(MessageDao.class, MessageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SessionDao.class, SessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LocationDao.class, LocationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CallDao.class, CallDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(WebHistoryDao.class, WebHistoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SearchDao.class, SearchDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DeviceEventDao.class, DeviceEventDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ClipboardDao.class, ClipboardDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MediaUploadQueueDao.class, MediaUploadQueueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SosEventDao.class, SosEventDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MonitoringRecordDao.class, MonitoringRecordDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AlertDao.class, AlertDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(KeywordHitDao.class, KeywordHitDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(GeofenceEventDao.class, GeofenceEventDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DailyReportDao.class, DailyReportDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VaultDao.class, VaultDao_Impl.getRequiredConverters());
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
  public MessageDao messageDao() {
    if (_messageDao != null) {
      return _messageDao;
    } else {
      synchronized(this) {
        if(_messageDao == null) {
          _messageDao = new MessageDao_Impl(this);
        }
        return _messageDao;
      }
    }
  }

  @Override
  public SessionDao sessionDao() {
    if (_sessionDao != null) {
      return _sessionDao;
    } else {
      synchronized(this) {
        if(_sessionDao == null) {
          _sessionDao = new SessionDao_Impl(this);
        }
        return _sessionDao;
      }
    }
  }

  @Override
  public LocationDao locationDao() {
    if (_locationDao != null) {
      return _locationDao;
    } else {
      synchronized(this) {
        if(_locationDao == null) {
          _locationDao = new LocationDao_Impl(this);
        }
        return _locationDao;
      }
    }
  }

  @Override
  public CallDao callDao() {
    if (_callDao != null) {
      return _callDao;
    } else {
      synchronized(this) {
        if(_callDao == null) {
          _callDao = new CallDao_Impl(this);
        }
        return _callDao;
      }
    }
  }

  @Override
  public WebHistoryDao webHistoryDao() {
    if (_webHistoryDao != null) {
      return _webHistoryDao;
    } else {
      synchronized(this) {
        if(_webHistoryDao == null) {
          _webHistoryDao = new WebHistoryDao_Impl(this);
        }
        return _webHistoryDao;
      }
    }
  }

  @Override
  public SearchDao searchDao() {
    if (_searchDao != null) {
      return _searchDao;
    } else {
      synchronized(this) {
        if(_searchDao == null) {
          _searchDao = new SearchDao_Impl(this);
        }
        return _searchDao;
      }
    }
  }

  @Override
  public DeviceEventDao eventDao() {
    if (_deviceEventDao != null) {
      return _deviceEventDao;
    } else {
      synchronized(this) {
        if(_deviceEventDao == null) {
          _deviceEventDao = new DeviceEventDao_Impl(this);
        }
        return _deviceEventDao;
      }
    }
  }

  @Override
  public ClipboardDao clipboardDao() {
    if (_clipboardDao != null) {
      return _clipboardDao;
    } else {
      synchronized(this) {
        if(_clipboardDao == null) {
          _clipboardDao = new ClipboardDao_Impl(this);
        }
        return _clipboardDao;
      }
    }
  }

  @Override
  public MediaUploadQueueDao mediaUploadQueueDao() {
    if (_mediaUploadQueueDao != null) {
      return _mediaUploadQueueDao;
    } else {
      synchronized(this) {
        if(_mediaUploadQueueDao == null) {
          _mediaUploadQueueDao = new MediaUploadQueueDao_Impl(this);
        }
        return _mediaUploadQueueDao;
      }
    }
  }

  @Override
  public SosEventDao sosEventDao() {
    if (_sosEventDao != null) {
      return _sosEventDao;
    } else {
      synchronized(this) {
        if(_sosEventDao == null) {
          _sosEventDao = new SosEventDao_Impl(this);
        }
        return _sosEventDao;
      }
    }
  }

  @Override
  public MonitoringRecordDao monitoringRecordDao() {
    if (_monitoringRecordDao != null) {
      return _monitoringRecordDao;
    } else {
      synchronized(this) {
        if(_monitoringRecordDao == null) {
          _monitoringRecordDao = new MonitoringRecordDao_Impl(this);
        }
        return _monitoringRecordDao;
      }
    }
  }

  @Override
  public AlertDao alertDao() {
    if (_alertDao != null) {
      return _alertDao;
    } else {
      synchronized(this) {
        if(_alertDao == null) {
          _alertDao = new AlertDao_Impl(this);
        }
        return _alertDao;
      }
    }
  }

  @Override
  public KeywordHitDao keywordHitDao() {
    if (_keywordHitDao != null) {
      return _keywordHitDao;
    } else {
      synchronized(this) {
        if(_keywordHitDao == null) {
          _keywordHitDao = new KeywordHitDao_Impl(this);
        }
        return _keywordHitDao;
      }
    }
  }

  @Override
  public GeofenceEventDao geofenceEventDao() {
    if (_geofenceEventDao != null) {
      return _geofenceEventDao;
    } else {
      synchronized(this) {
        if(_geofenceEventDao == null) {
          _geofenceEventDao = new GeofenceEventDao_Impl(this);
        }
        return _geofenceEventDao;
      }
    }
  }

  @Override
  public DailyReportDao dailyReportDao() {
    if (_dailyReportDao != null) {
      return _dailyReportDao;
    } else {
      synchronized(this) {
        if(_dailyReportDao == null) {
          _dailyReportDao = new DailyReportDao_Impl(this);
        }
        return _dailyReportDao;
      }
    }
  }

  @Override
  public VaultDao vaultDao() {
    if (_vaultDao != null) {
      return _vaultDao;
    } else {
      synchronized(this) {
        if(_vaultDao == null) {
          _vaultDao = new VaultDao_Impl(this);
        }
        return _vaultDao;
      }
    }
  }
}
