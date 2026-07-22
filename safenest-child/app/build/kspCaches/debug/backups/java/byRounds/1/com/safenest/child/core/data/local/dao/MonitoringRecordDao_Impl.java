package com.safenest.child.core.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.safenest.child.core.data.local.entity.MonitoringRecordEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MonitoringRecordDao_Impl implements MonitoringRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MonitoringRecordEntity> __insertionAdapterOfMonitoringRecordEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateRecordStatus;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOldRecords;

  public MonitoringRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMonitoringRecordEntity = new EntityInsertionAdapter<MonitoringRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `monitoring_records` (`id`,`recordId`,`childId`,`type`,`scheduledAt`,`startedAt`,`endedAt`,`durationMs`,`fileUrl`,`fileSize`,`status`,`errorMessage`,`peakDecibels`,`avgDecibels`,`cameraMode`,`resolution`,`frameCount`,`fps`,`isUploaded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MonitoringRecordEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getRecordId());
        statement.bindString(3, entity.getChildId());
        statement.bindString(4, entity.getType());
        statement.bindLong(5, entity.getScheduledAt());
        statement.bindLong(6, entity.getStartedAt());
        statement.bindLong(7, entity.getEndedAt());
        statement.bindLong(8, entity.getDurationMs());
        statement.bindString(9, entity.getFileUrl());
        statement.bindLong(10, entity.getFileSize());
        statement.bindString(11, entity.getStatus());
        statement.bindString(12, entity.getErrorMessage());
        statement.bindDouble(13, entity.getPeakDecibels());
        statement.bindDouble(14, entity.getAvgDecibels());
        statement.bindString(15, entity.getCameraMode());
        statement.bindString(16, entity.getResolution());
        statement.bindLong(17, entity.getFrameCount());
        statement.bindLong(18, entity.getFps());
        final int _tmp = entity.isUploaded() ? 1 : 0;
        statement.bindLong(19, _tmp);
      }
    };
    this.__preparedStmtOfUpdateRecordStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE monitoring_records SET status = ?, fileUrl = ?, fileSize = ?, durationMs = ?, errorMessage = ? WHERE recordId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOldRecords = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM monitoring_records WHERE isUploaded = 1 AND scheduledAt < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final MonitoringRecordEntity record,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMonitoringRecordEntity.insertAndReturnId(record);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateRecordStatus(final String recordId, final String status, final String fileUrl,
      final Long fileSize, final Long durationMs, final String errorMessage,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateRecordStatus.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        if (fileUrl == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, fileUrl);
        }
        _argIndex = 3;
        if (fileSize == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, fileSize);
        }
        _argIndex = 4;
        if (durationMs == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, durationMs);
        }
        _argIndex = 5;
        if (errorMessage == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, errorMessage);
        }
        _argIndex = 6;
        _stmt.bindString(_argIndex, recordId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateRecordStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOldRecords(final long threshold,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOldRecords.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, threshold);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOldRecords.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingUploads(final int limit,
      final Continuation<? super List<MonitoringRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM monitoring_records WHERE isUploaded = 0 LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MonitoringRecordEntity>>() {
      @Override
      @NonNull
      public List<MonitoringRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfFileUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "fileUrl");
          final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final int _cursorIndexOfPeakDecibels = CursorUtil.getColumnIndexOrThrow(_cursor, "peakDecibels");
          final int _cursorIndexOfAvgDecibels = CursorUtil.getColumnIndexOrThrow(_cursor, "avgDecibels");
          final int _cursorIndexOfCameraMode = CursorUtil.getColumnIndexOrThrow(_cursor, "cameraMode");
          final int _cursorIndexOfResolution = CursorUtil.getColumnIndexOrThrow(_cursor, "resolution");
          final int _cursorIndexOfFrameCount = CursorUtil.getColumnIndexOrThrow(_cursor, "frameCount");
          final int _cursorIndexOfFps = CursorUtil.getColumnIndexOrThrow(_cursor, "fps");
          final int _cursorIndexOfIsUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "isUploaded");
          final List<MonitoringRecordEntity> _result = new ArrayList<MonitoringRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonitoringRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpFileUrl;
            _tmpFileUrl = _cursor.getString(_cursorIndexOfFileUrl);
            final long _tmpFileSize;
            _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorMessage;
            _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            final float _tmpPeakDecibels;
            _tmpPeakDecibels = _cursor.getFloat(_cursorIndexOfPeakDecibels);
            final float _tmpAvgDecibels;
            _tmpAvgDecibels = _cursor.getFloat(_cursorIndexOfAvgDecibels);
            final String _tmpCameraMode;
            _tmpCameraMode = _cursor.getString(_cursorIndexOfCameraMode);
            final String _tmpResolution;
            _tmpResolution = _cursor.getString(_cursorIndexOfResolution);
            final int _tmpFrameCount;
            _tmpFrameCount = _cursor.getInt(_cursorIndexOfFrameCount);
            final int _tmpFps;
            _tmpFps = _cursor.getInt(_cursorIndexOfFps);
            final boolean _tmpIsUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUploaded);
            _tmpIsUploaded = _tmp != 0;
            _item = new MonitoringRecordEntity(_tmpId,_tmpRecordId,_tmpChildId,_tmpType,_tmpScheduledAt,_tmpStartedAt,_tmpEndedAt,_tmpDurationMs,_tmpFileUrl,_tmpFileSize,_tmpStatus,_tmpErrorMessage,_tmpPeakDecibels,_tmpAvgDecibels,_tmpCameraMode,_tmpResolution,_tmpFrameCount,_tmpFps,_tmpIsUploaded);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MonitoringRecordEntity>> getAllFlow() {
    final String _sql = "SELECT * FROM monitoring_records ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"monitoring_records"}, new Callable<List<MonitoringRecordEntity>>() {
      @Override
      @NonNull
      public List<MonitoringRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "recordId");
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfFileUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "fileUrl");
          final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final int _cursorIndexOfPeakDecibels = CursorUtil.getColumnIndexOrThrow(_cursor, "peakDecibels");
          final int _cursorIndexOfAvgDecibels = CursorUtil.getColumnIndexOrThrow(_cursor, "avgDecibels");
          final int _cursorIndexOfCameraMode = CursorUtil.getColumnIndexOrThrow(_cursor, "cameraMode");
          final int _cursorIndexOfResolution = CursorUtil.getColumnIndexOrThrow(_cursor, "resolution");
          final int _cursorIndexOfFrameCount = CursorUtil.getColumnIndexOrThrow(_cursor, "frameCount");
          final int _cursorIndexOfFps = CursorUtil.getColumnIndexOrThrow(_cursor, "fps");
          final int _cursorIndexOfIsUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "isUploaded");
          final List<MonitoringRecordEntity> _result = new ArrayList<MonitoringRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MonitoringRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpRecordId;
            _tmpRecordId = _cursor.getString(_cursorIndexOfRecordId);
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final long _tmpScheduledAt;
            _tmpScheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpFileUrl;
            _tmpFileUrl = _cursor.getString(_cursorIndexOfFileUrl);
            final long _tmpFileSize;
            _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorMessage;
            _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            final float _tmpPeakDecibels;
            _tmpPeakDecibels = _cursor.getFloat(_cursorIndexOfPeakDecibels);
            final float _tmpAvgDecibels;
            _tmpAvgDecibels = _cursor.getFloat(_cursorIndexOfAvgDecibels);
            final String _tmpCameraMode;
            _tmpCameraMode = _cursor.getString(_cursorIndexOfCameraMode);
            final String _tmpResolution;
            _tmpResolution = _cursor.getString(_cursorIndexOfResolution);
            final int _tmpFrameCount;
            _tmpFrameCount = _cursor.getInt(_cursorIndexOfFrameCount);
            final int _tmpFps;
            _tmpFps = _cursor.getInt(_cursorIndexOfFps);
            final boolean _tmpIsUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUploaded);
            _tmpIsUploaded = _tmp != 0;
            _item = new MonitoringRecordEntity(_tmpId,_tmpRecordId,_tmpChildId,_tmpType,_tmpScheduledAt,_tmpStartedAt,_tmpEndedAt,_tmpDurationMs,_tmpFileUrl,_tmpFileSize,_tmpStatus,_tmpErrorMessage,_tmpPeakDecibels,_tmpAvgDecibels,_tmpCameraMode,_tmpResolution,_tmpFrameCount,_tmpFps,_tmpIsUploaded);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object markUploaded(final List<Long> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE monitoring_records SET isUploaded = 1 WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (long _item : ids) {
          _stmt.bindLong(_argIndex, _item);
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
