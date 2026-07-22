package com.safenest.child.core.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.safenest.child.core.data.local.entity.DailyReportEntity;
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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailyReportDao_Impl implements DailyReportDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailyReportEntity> __insertionAdapterOfDailyReportEntity;

  public DailyReportDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailyReportEntity = new EntityInsertionAdapter<DailyReportEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `daily_reports` (`id`,`childId`,`date`,`wellnessScore`,`totalScreenSeconds`,`totalMessages`,`totalCalls`,`totalAlerts`,`locationsVisited`,`sitesVisited`,`aiSummary`,`recommendations`,`isUploaded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyReportEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getChildId());
        statement.bindString(3, entity.getDate());
        statement.bindLong(4, entity.getWellnessScore());
        statement.bindLong(5, entity.getTotalScreenSeconds());
        statement.bindLong(6, entity.getTotalMessages());
        statement.bindLong(7, entity.getTotalCalls());
        statement.bindLong(8, entity.getTotalAlerts());
        statement.bindLong(9, entity.getLocationsVisited());
        statement.bindLong(10, entity.getSitesVisited());
        statement.bindString(11, entity.getAiSummary());
        statement.bindString(12, entity.getRecommendations());
        final int _tmp = entity.isUploaded() ? 1 : 0;
        statement.bindLong(13, _tmp);
      }
    };
  }

  @Override
  public Object insert(final DailyReportEntity report,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDailyReportEntity.insertAndReturnId(report);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingUploads(final int limit,
      final Continuation<? super List<DailyReportEntity>> $completion) {
    final String _sql = "SELECT * FROM daily_reports WHERE isUploaded = 0 LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailyReportEntity>>() {
      @Override
      @NonNull
      public List<DailyReportEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfWellnessScore = CursorUtil.getColumnIndexOrThrow(_cursor, "wellnessScore");
          final int _cursorIndexOfTotalScreenSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenSeconds");
          final int _cursorIndexOfTotalMessages = CursorUtil.getColumnIndexOrThrow(_cursor, "totalMessages");
          final int _cursorIndexOfTotalCalls = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCalls");
          final int _cursorIndexOfTotalAlerts = CursorUtil.getColumnIndexOrThrow(_cursor, "totalAlerts");
          final int _cursorIndexOfLocationsVisited = CursorUtil.getColumnIndexOrThrow(_cursor, "locationsVisited");
          final int _cursorIndexOfSitesVisited = CursorUtil.getColumnIndexOrThrow(_cursor, "sitesVisited");
          final int _cursorIndexOfAiSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "aiSummary");
          final int _cursorIndexOfRecommendations = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendations");
          final int _cursorIndexOfIsUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "isUploaded");
          final List<DailyReportEntity> _result = new ArrayList<DailyReportEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyReportEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final int _tmpWellnessScore;
            _tmpWellnessScore = _cursor.getInt(_cursorIndexOfWellnessScore);
            final int _tmpTotalScreenSeconds;
            _tmpTotalScreenSeconds = _cursor.getInt(_cursorIndexOfTotalScreenSeconds);
            final int _tmpTotalMessages;
            _tmpTotalMessages = _cursor.getInt(_cursorIndexOfTotalMessages);
            final int _tmpTotalCalls;
            _tmpTotalCalls = _cursor.getInt(_cursorIndexOfTotalCalls);
            final int _tmpTotalAlerts;
            _tmpTotalAlerts = _cursor.getInt(_cursorIndexOfTotalAlerts);
            final int _tmpLocationsVisited;
            _tmpLocationsVisited = _cursor.getInt(_cursorIndexOfLocationsVisited);
            final int _tmpSitesVisited;
            _tmpSitesVisited = _cursor.getInt(_cursorIndexOfSitesVisited);
            final String _tmpAiSummary;
            _tmpAiSummary = _cursor.getString(_cursorIndexOfAiSummary);
            final String _tmpRecommendations;
            _tmpRecommendations = _cursor.getString(_cursorIndexOfRecommendations);
            final boolean _tmpIsUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUploaded);
            _tmpIsUploaded = _tmp != 0;
            _item = new DailyReportEntity(_tmpId,_tmpChildId,_tmpDate,_tmpWellnessScore,_tmpTotalScreenSeconds,_tmpTotalMessages,_tmpTotalCalls,_tmpTotalAlerts,_tmpLocationsVisited,_tmpSitesVisited,_tmpAiSummary,_tmpRecommendations,_tmpIsUploaded);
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
  public Object markUploaded(final List<Long> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE daily_reports SET isUploaded = 1 WHERE id IN (");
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
