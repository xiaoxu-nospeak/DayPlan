package com.dayplan.app.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.dayplan.app.data.DataConverters;
import com.dayplan.app.data.entity.Priority;
import com.dayplan.app.data.entity.RepeatType;
import com.dayplan.app.data.entity.TaskTemplate;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalStateException;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.time.LocalDateTime;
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
public final class TaskTemplateDao_Impl implements TaskTemplateDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TaskTemplate> __insertionAdapterOfTaskTemplate;

  private final DataConverters __dataConverters = new DataConverters();

  private final EntityDeletionOrUpdateAdapter<TaskTemplate> __updateAdapterOfTaskTemplate;

  private final SharedSQLiteStatement __preparedStmtOfDeleteTemplate;

  public TaskTemplateDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTaskTemplate = new EntityInsertionAdapter<TaskTemplate>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `task_templates` (`id`,`name`,`title`,`description`,`priority`,`repeatType`,`estimatedPomodoros`,`listId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TaskTemplate entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getDescription());
        final String _tmp = __dataConverters.fromPriority(entity.getPriority());
        statement.bindString(5, _tmp);
        final String _tmp_1 = __dataConverters.fromRepeatType(entity.getRepeatType());
        statement.bindString(6, _tmp_1);
        statement.bindLong(7, entity.getEstimatedPomodoros());
        if (entity.getListId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getListId());
        }
        final String _tmp_2 = __dataConverters.fromLocalDateTime(entity.getCreatedAt());
        if (_tmp_2 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_2);
        }
      }
    };
    this.__updateAdapterOfTaskTemplate = new EntityDeletionOrUpdateAdapter<TaskTemplate>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `task_templates` SET `id` = ?,`name` = ?,`title` = ?,`description` = ?,`priority` = ?,`repeatType` = ?,`estimatedPomodoros` = ?,`listId` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TaskTemplate entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getDescription());
        final String _tmp = __dataConverters.fromPriority(entity.getPriority());
        statement.bindString(5, _tmp);
        final String _tmp_1 = __dataConverters.fromRepeatType(entity.getRepeatType());
        statement.bindString(6, _tmp_1);
        statement.bindLong(7, entity.getEstimatedPomodoros());
        if (entity.getListId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getListId());
        }
        final String _tmp_2 = __dataConverters.fromLocalDateTime(entity.getCreatedAt());
        if (_tmp_2 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_2);
        }
        statement.bindLong(10, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteTemplate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM task_templates WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertTemplate(final TaskTemplate template,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTaskTemplate.insertAndReturnId(template);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTemplate(final TaskTemplate template,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTaskTemplate.handle(template);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteTemplate(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteTemplate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteTemplate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TaskTemplate>> getAllTemplates() {
    final String _sql = "SELECT * FROM task_templates ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"task_templates"}, new Callable<List<TaskTemplate>>() {
      @Override
      @NonNull
      public List<TaskTemplate> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<TaskTemplate> _result = new ArrayList<TaskTemplate>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TaskTemplate _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Priority _tmpPriority;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp);
            final RepeatType _tmpRepeatType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_1);
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final LocalDateTime _tmpCreatedAt;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_3 = __dataConverters.toLocalDateTime(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_3;
            }
            _item = new TaskTemplate(_tmpId,_tmpName,_tmpTitle,_tmpDescription,_tmpPriority,_tmpRepeatType,_tmpEstimatedPomodoros,_tmpListId,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
