package com.safenest.parent.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.safenest.parent.data.local.entities.CachedChildStatusEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CachedChildStatusDao_Impl implements CachedChildStatusDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CachedChildStatusEntity> __insertionAdapterOfCachedChildStatusEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public CachedChildStatusDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCachedChildStatusEntity = new EntityInsertionAdapter<CachedChildStatusEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `child_status` (`childId`,`online`,`lastSeen`,`batteryLevel`,`batteryCharging`,`networkType`,`wifiName`,`latitude`,`longitude`,`accuracy`,`speed`,`locationUpdatedAt`,`currentApp`,`screenOn`,`lastSync`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CachedChildStatusEntity entity) {
        statement.bindString(1, entity.getChildId());
        final int _tmp = entity.getOnline() ? 1 : 0;
        statement.bindLong(2, _tmp);
        statement.bindLong(3, entity.getLastSeen());
        statement.bindLong(4, entity.getBatteryLevel());
        final int _tmp_1 = entity.getBatteryCharging() ? 1 : 0;
        statement.bindLong(5, _tmp_1);
        statement.bindString(6, entity.getNetworkType());
        statement.bindString(7, entity.getWifiName());
        statement.bindDouble(8, entity.getLatitude());
        statement.bindDouble(9, entity.getLongitude());
        statement.bindDouble(10, entity.getAccuracy());
        statement.bindDouble(11, entity.getSpeed());
        statement.bindLong(12, entity.getLocationUpdatedAt());
        statement.bindString(13, entity.getCurrentApp());
        final int _tmp_2 = entity.getScreenOn() ? 1 : 0;
        statement.bindLong(14, _tmp_2);
        statement.bindLong(15, entity.getLastSync());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM child_status";
        return _query;
      }
    };
  }

  @Override
  public Object insertChildStatus(final CachedChildStatusEntity status,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCachedChildStatusEntity.insert(status);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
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
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<CachedChildStatusEntity> observeChildStatus(final String childId) {
    final String _sql = "SELECT * FROM child_status WHERE childId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, childId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"child_status"}, new Callable<CachedChildStatusEntity>() {
      @Override
      @Nullable
      public CachedChildStatusEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfOnline = CursorUtil.getColumnIndexOrThrow(_cursor, "online");
          final int _cursorIndexOfLastSeen = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSeen");
          final int _cursorIndexOfBatteryLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryLevel");
          final int _cursorIndexOfBatteryCharging = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryCharging");
          final int _cursorIndexOfNetworkType = CursorUtil.getColumnIndexOrThrow(_cursor, "networkType");
          final int _cursorIndexOfWifiName = CursorUtil.getColumnIndexOrThrow(_cursor, "wifiName");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracy");
          final int _cursorIndexOfSpeed = CursorUtil.getColumnIndexOrThrow(_cursor, "speed");
          final int _cursorIndexOfLocationUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "locationUpdatedAt");
          final int _cursorIndexOfCurrentApp = CursorUtil.getColumnIndexOrThrow(_cursor, "currentApp");
          final int _cursorIndexOfScreenOn = CursorUtil.getColumnIndexOrThrow(_cursor, "screenOn");
          final int _cursorIndexOfLastSync = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSync");
          final CachedChildStatusEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final boolean _tmpOnline;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfOnline);
            _tmpOnline = _tmp != 0;
            final long _tmpLastSeen;
            _tmpLastSeen = _cursor.getLong(_cursorIndexOfLastSeen);
            final int _tmpBatteryLevel;
            _tmpBatteryLevel = _cursor.getInt(_cursorIndexOfBatteryLevel);
            final boolean _tmpBatteryCharging;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfBatteryCharging);
            _tmpBatteryCharging = _tmp_1 != 0;
            final String _tmpNetworkType;
            _tmpNetworkType = _cursor.getString(_cursorIndexOfNetworkType);
            final String _tmpWifiName;
            _tmpWifiName = _cursor.getString(_cursorIndexOfWifiName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final double _tmpAccuracy;
            _tmpAccuracy = _cursor.getDouble(_cursorIndexOfAccuracy);
            final double _tmpSpeed;
            _tmpSpeed = _cursor.getDouble(_cursorIndexOfSpeed);
            final long _tmpLocationUpdatedAt;
            _tmpLocationUpdatedAt = _cursor.getLong(_cursorIndexOfLocationUpdatedAt);
            final String _tmpCurrentApp;
            _tmpCurrentApp = _cursor.getString(_cursorIndexOfCurrentApp);
            final boolean _tmpScreenOn;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfScreenOn);
            _tmpScreenOn = _tmp_2 != 0;
            final long _tmpLastSync;
            _tmpLastSync = _cursor.getLong(_cursorIndexOfLastSync);
            _result = new CachedChildStatusEntity(_tmpChildId,_tmpOnline,_tmpLastSeen,_tmpBatteryLevel,_tmpBatteryCharging,_tmpNetworkType,_tmpWifiName,_tmpLatitude,_tmpLongitude,_tmpAccuracy,_tmpSpeed,_tmpLocationUpdatedAt,_tmpCurrentApp,_tmpScreenOn,_tmpLastSync);
          } else {
            _result = null;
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
  public Object getChildStatus(final String childId,
      final Continuation<? super CachedChildStatusEntity> $completion) {
    final String _sql = "SELECT * FROM child_status WHERE childId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, childId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CachedChildStatusEntity>() {
      @Override
      @Nullable
      public CachedChildStatusEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfOnline = CursorUtil.getColumnIndexOrThrow(_cursor, "online");
          final int _cursorIndexOfLastSeen = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSeen");
          final int _cursorIndexOfBatteryLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryLevel");
          final int _cursorIndexOfBatteryCharging = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryCharging");
          final int _cursorIndexOfNetworkType = CursorUtil.getColumnIndexOrThrow(_cursor, "networkType");
          final int _cursorIndexOfWifiName = CursorUtil.getColumnIndexOrThrow(_cursor, "wifiName");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfAccuracy = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracy");
          final int _cursorIndexOfSpeed = CursorUtil.getColumnIndexOrThrow(_cursor, "speed");
          final int _cursorIndexOfLocationUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "locationUpdatedAt");
          final int _cursorIndexOfCurrentApp = CursorUtil.getColumnIndexOrThrow(_cursor, "currentApp");
          final int _cursorIndexOfScreenOn = CursorUtil.getColumnIndexOrThrow(_cursor, "screenOn");
          final int _cursorIndexOfLastSync = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSync");
          final CachedChildStatusEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final boolean _tmpOnline;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfOnline);
            _tmpOnline = _tmp != 0;
            final long _tmpLastSeen;
            _tmpLastSeen = _cursor.getLong(_cursorIndexOfLastSeen);
            final int _tmpBatteryLevel;
            _tmpBatteryLevel = _cursor.getInt(_cursorIndexOfBatteryLevel);
            final boolean _tmpBatteryCharging;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfBatteryCharging);
            _tmpBatteryCharging = _tmp_1 != 0;
            final String _tmpNetworkType;
            _tmpNetworkType = _cursor.getString(_cursorIndexOfNetworkType);
            final String _tmpWifiName;
            _tmpWifiName = _cursor.getString(_cursorIndexOfWifiName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final double _tmpAccuracy;
            _tmpAccuracy = _cursor.getDouble(_cursorIndexOfAccuracy);
            final double _tmpSpeed;
            _tmpSpeed = _cursor.getDouble(_cursorIndexOfSpeed);
            final long _tmpLocationUpdatedAt;
            _tmpLocationUpdatedAt = _cursor.getLong(_cursorIndexOfLocationUpdatedAt);
            final String _tmpCurrentApp;
            _tmpCurrentApp = _cursor.getString(_cursorIndexOfCurrentApp);
            final boolean _tmpScreenOn;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfScreenOn);
            _tmpScreenOn = _tmp_2 != 0;
            final long _tmpLastSync;
            _tmpLastSync = _cursor.getLong(_cursorIndexOfLastSync);
            _result = new CachedChildStatusEntity(_tmpChildId,_tmpOnline,_tmpLastSeen,_tmpBatteryLevel,_tmpBatteryCharging,_tmpNetworkType,_tmpWifiName,_tmpLatitude,_tmpLongitude,_tmpAccuracy,_tmpSpeed,_tmpLocationUpdatedAt,_tmpCurrentApp,_tmpScreenOn,_tmpLastSync);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
