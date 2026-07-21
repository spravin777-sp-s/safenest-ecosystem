package com.safenest.parent.data.local.dao;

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
import androidx.sqlite.db.SupportSQLiteStatement;
import com.safenest.parent.data.local.entities.CachedReportEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CachedReportDao_Impl implements CachedReportDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CachedReportEntity> __insertionAdapterOfCachedReportEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public CachedReportDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCachedReportEntity = new EntityInsertionAdapter<CachedReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reports` (`date`,`wellnessScore`,`totalScreenSeconds`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CachedReportEntity entity) {
        statement.bindString(1, entity.getDate());
        statement.bindLong(2, entity.getWellnessScore());
        statement.bindLong(3, entity.getTotalScreenSeconds());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM reports";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<CachedReportEntity> reports,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCachedReportEntity.insert(reports);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getAll(final Continuation<? super List<CachedReportEntity>> $completion) {
    final String _sql = "SELECT * FROM reports ORDER BY date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CachedReportEntity>>() {
      @Override
      @NonNull
      public List<CachedReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfWellnessScore = CursorUtil.getColumnIndexOrThrow(_cursor, "wellnessScore");
          final int _cursorIndexOfTotalScreenSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenSeconds");
          final List<CachedReportEntity> _result = new ArrayList<CachedReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CachedReportEntity _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final int _tmpWellnessScore;
            _tmpWellnessScore = _cursor.getInt(_cursorIndexOfWellnessScore);
            final int _tmpTotalScreenSeconds;
            _tmpTotalScreenSeconds = _cursor.getInt(_cursorIndexOfTotalScreenSeconds);
            _item = new CachedReportEntity(_tmpDate,_tmpWellnessScore,_tmpTotalScreenSeconds);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
