package com.dayplan.app.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import com.dayplan.app.data.entity.Task;
import com.dayplan.app.data.entity.TaskStatus;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalStateException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.time.LocalDate;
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
public final class TaskDao_Impl implements TaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Task> __insertionAdapterOfTask;

  private final DataConverters __dataConverters = new DataConverters();

  private final EntityDeletionOrUpdateAdapter<Task> __deletionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __updateAdapterOfTask;

  private final SharedSQLiteStatement __preparedStmtOfUpdateTaskStatus;

  private final SharedSQLiteStatement __preparedStmtOfUpdateTaskSortOrder;

  private final SharedSQLiteStatement __preparedStmtOfIncrementPomodoroCount;

  private final SharedSQLiteStatement __preparedStmtOfDeleteTaskById;

  public TaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTask = new EntityInsertionAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tasks` (`id`,`title`,`description`,`dueDate`,`dueTime`,`priority`,`status`,`repeatType`,`listId`,`isImportant`,`estimatedPomodoros`,`completedPomodoros`,`sortOrder`,`createdAt`,`updatedAt`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        final String _tmp = __dataConverters.fromLocalDate(entity.getDueDate());
        if (_tmp == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, _tmp);
        }
        final Long _tmp_1 = __dataConverters.fromLocalDateTime(entity.getDueTime());
        if (_tmp_1 == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, _tmp_1);
        }
        final String _tmp_2 = __dataConverters.fromPriority(entity.getPriority());
        statement.bindString(6, _tmp_2);
        final String _tmp_3 = __dataConverters.fromTaskStatus(entity.getStatus());
        statement.bindString(7, _tmp_3);
        final String _tmp_4 = __dataConverters.fromRepeatType(entity.getRepeatType());
        statement.bindString(8, _tmp_4);
        if (entity.getListId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getListId());
        }
        final int _tmp_5 = entity.isImportant() ? 1 : 0;
        statement.bindLong(10, _tmp_5);
        statement.bindLong(11, entity.getEstimatedPomodoros());
        statement.bindLong(12, entity.getCompletedPomodoros());
        statement.bindLong(13, entity.getSortOrder());
        final Long _tmp_6 = __dataConverters.fromLocalDateTime(entity.getCreatedAt());
        if (_tmp_6 == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, _tmp_6);
        }
        final Long _tmp_7 = __dataConverters.fromLocalDateTime(entity.getUpdatedAt());
        if (_tmp_7 == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, _tmp_7);
        }
        final Long _tmp_8 = __dataConverters.fromLocalDateTime(entity.getCompletedAt());
        if (_tmp_8 == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, _tmp_8);
        }
      }
    };
    this.__deletionAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tasks` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`description` = ?,`dueDate` = ?,`dueTime` = ?,`priority` = ?,`status` = ?,`repeatType` = ?,`listId` = ?,`isImportant` = ?,`estimatedPomodoros` = ?,`completedPomodoros` = ?,`sortOrder` = ?,`createdAt` = ?,`updatedAt` = ?,`completedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Task entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        final String _tmp = __dataConverters.fromLocalDate(entity.getDueDate());
        if (_tmp == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, _tmp);
        }
        final Long _tmp_1 = __dataConverters.fromLocalDateTime(entity.getDueTime());
        if (_tmp_1 == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, _tmp_1);
        }
        final String _tmp_2 = __dataConverters.fromPriority(entity.getPriority());
        statement.bindString(6, _tmp_2);
        final String _tmp_3 = __dataConverters.fromTaskStatus(entity.getStatus());
        statement.bindString(7, _tmp_3);
        final String _tmp_4 = __dataConverters.fromRepeatType(entity.getRepeatType());
        statement.bindString(8, _tmp_4);
        if (entity.getListId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getListId());
        }
        final int _tmp_5 = entity.isImportant() ? 1 : 0;
        statement.bindLong(10, _tmp_5);
        statement.bindLong(11, entity.getEstimatedPomodoros());
        statement.bindLong(12, entity.getCompletedPomodoros());
        statement.bindLong(13, entity.getSortOrder());
        final Long _tmp_6 = __dataConverters.fromLocalDateTime(entity.getCreatedAt());
        if (_tmp_6 == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, _tmp_6);
        }
        final Long _tmp_7 = __dataConverters.fromLocalDateTime(entity.getUpdatedAt());
        if (_tmp_7 == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, _tmp_7);
        }
        final Long _tmp_8 = __dataConverters.fromLocalDateTime(entity.getCompletedAt());
        if (_tmp_8 == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, _tmp_8);
        }
        statement.bindLong(17, entity.getId());
      }
    };
    this.__preparedStmtOfUpdateTaskStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET status = ?, completedAt = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateTaskSortOrder = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET sortOrder = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementPomodoroCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET completedPomodoros = completedPomodoros + 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteTaskById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM tasks WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertTask(final Task task, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTask.insertAndReturnId(task);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteTask(final Task task, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTask.handle(task);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTask(final Task task, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTask.handle(task);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTaskStatus(final long id, final TaskStatus status,
      final LocalDateTime completedAt, final LocalDateTime now,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateTaskStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __dataConverters.fromTaskStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        final Long _tmp_1 = __dataConverters.fromLocalDateTime(completedAt);
        if (_tmp_1 == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, _tmp_1);
        }
        _argIndex = 3;
        final Long _tmp_2 = __dataConverters.fromLocalDateTime(now);
        if (_tmp_2 == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, _tmp_2);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateTaskStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTaskSortOrder(final long id, final int sortOrder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateTaskSortOrder.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, sortOrder);
        _argIndex = 2;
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
          __preparedStmtOfUpdateTaskSortOrder.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementPomodoroCount(final long taskId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementPomodoroCount.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, taskId);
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
          __preparedStmtOfIncrementPomodoroCount.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteTaskById(final long taskId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteTaskById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, taskId);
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
          __preparedStmtOfDeleteTaskById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Task>> getAllTasks() {
    final String _sql = "SELECT * FROM tasks ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getTasksByListId(final long listId) {
    final String _sql = "SELECT * FROM tasks WHERE listId = ? ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, listId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<Task> getTaskById(final long id) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<Task>() {
      @Override
      @Nullable
      public Task call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final Task _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _result = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getTasksByStatus(final TaskStatus status) {
    final String _sql = "SELECT * FROM tasks WHERE status = ? ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __dataConverters.fromTaskStatus(status);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp_1);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_2);
            final Priority _tmpPriority;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_3);
            final TaskStatus _tmpStatus;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_4);
            final RepeatType _tmpRepeatType;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_5);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_6 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_7;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_8 = __dataConverters.toLocalDateTime(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_8;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_9;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_9 = null;
            } else {
              _tmp_9 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_10 = __dataConverters.toLocalDateTime(_tmp_9);
            if (_tmp_10 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_10;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_11;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_11 = null;
            } else {
              _tmp_11 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_11);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getTasksByDueDate(final LocalDate date) {
    final String _sql = "SELECT * FROM tasks WHERE dueDate = ? ORDER BY dueTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __dataConverters.fromLocalDate(date);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp_1);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_2);
            final Priority _tmpPriority;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_3);
            final TaskStatus _tmpStatus;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_4);
            final RepeatType _tmpRepeatType;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_5);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_6 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_7;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_8 = __dataConverters.toLocalDateTime(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_8;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_9;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_9 = null;
            } else {
              _tmp_9 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_10 = __dataConverters.toLocalDateTime(_tmp_9);
            if (_tmp_10 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_10;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_11;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_11 = null;
            } else {
              _tmp_11 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_11);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getTasksByPriority(final Priority priority) {
    final String _sql = "SELECT * FROM tasks WHERE priority = ? ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __dataConverters.fromPriority(priority);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp_1);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_2);
            final Priority _tmpPriority;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_3);
            final TaskStatus _tmpStatus;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_4);
            final RepeatType _tmpRepeatType;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_5);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_6 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_7;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_8 = __dataConverters.toLocalDateTime(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_8;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_9;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_9 = null;
            } else {
              _tmp_9 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_10 = __dataConverters.toLocalDateTime(_tmp_9);
            if (_tmp_10 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_10;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_11;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_11 = null;
            } else {
              _tmp_11 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_11);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getOverdueTasks() {
    final String _sql = "SELECT * FROM tasks WHERE dueDate < date('now') AND status != 'COMPLETED' AND status != 'CANCELLED' ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getTodayTasks() {
    final String _sql = "SELECT * FROM tasks WHERE dueDate = date('now') ORDER BY dueTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> getImportantTasks() {
    final String _sql = "SELECT * FROM tasks WHERE isImportant = 1 AND status != 'COMPLETED' AND status != 'CANCELLED' ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<Task>> searchTasks(final String query) {
    final String _sql = "SELECT * FROM tasks WHERE title LIKE '%' || ? || '%' OR description LIKE '%' || ? || '%' ORDER BY sortOrder ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<Integer> getTaskCount() {
    final String _sql = "SELECT COUNT(*) FROM tasks";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Flow<Integer> getCompletedTaskCount() {
    final String _sql = "SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Flow<List<TaskStatusCount>> getTasksCountByStatus() {
    final String _sql = "SELECT status, COUNT(*) as count FROM tasks GROUP BY status";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<TaskStatusCount>>() {
      @Override
      @NonNull
      public List<TaskStatusCount> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfStatus = 0;
          final int _cursorIndexOfCount = 1;
          final List<TaskStatusCount> _result = new ArrayList<TaskStatusCount>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TaskStatusCount _item;
            final TaskStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp);
            final int _tmpCount;
            _tmpCount = _cursor.getInt(_cursorIndexOfCount);
            _item = new TaskStatusCount(_tmpStatus,_tmpCount);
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
  public Flow<List<Task>> getTasksCompletedInDateRange(final long start, final long end) {
    final String _sql = "SELECT * FROM tasks WHERE completedAt IS NOT NULL AND completedAt BETWEEN ? AND ? ORDER BY completedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, start);
    _argIndex = 2;
    _statement.bindLong(_argIndex, end);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks"}, new Callable<List<Task>>() {
      @Override
      @NonNull
      public List<Task> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Task _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final LocalDate _tmpDueDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDueDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDueDate);
            }
            _tmpDueDate = __dataConverters.toLocalDate(_tmp);
            final LocalDateTime _tmpDueTime;
            final Long _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDueTime)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
            }
            _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
            final Priority _tmpPriority;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
            _tmpPriority = __dataConverters.toPriority(_tmp_2);
            final TaskStatus _tmpStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
            final RepeatType _tmpRepeatType;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
            final Long _tmpListId;
            if (_cursor.isNull(_cursorIndexOfListId)) {
              _tmpListId = null;
            } else {
              _tmpListId = _cursor.getLong(_cursorIndexOfListId);
            }
            final boolean _tmpIsImportant;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
            _tmpIsImportant = _tmp_5 != 0;
            final int _tmpEstimatedPomodoros;
            _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
            final int _tmpCompletedPomodoros;
            _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
            final int _tmpSortOrder;
            _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
            final LocalDateTime _tmpCreatedAt;
            final Long _tmp_6;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
            }
            final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpCreatedAt = _tmp_7;
            }
            final LocalDateTime _tmpUpdatedAt;
            final Long _tmp_8;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmp_8 = null;
            } else {
              _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
            }
            final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
            if (_tmp_9 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
            } else {
              _tmpUpdatedAt = _tmp_9;
            }
            final LocalDateTime _tmpCompletedAt;
            final Long _tmp_10;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmp_10 = null;
            } else {
              _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
            }
            _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
            _item = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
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
  public Flow<List<PomodoroStat>> getPomodoroStatsForDateRange(final long start, final long end) {
    final String _sql = "\n"
            + "        SELECT t.*, COUNT(ps.id) as totalSessions, COALESCE(SUM(ps.duration), 0) as totalDuration\n"
            + "        FROM tasks t\n"
            + "        LEFT JOIN pomodoro_sessions ps ON t.id = ps.taskId AND ps.startTime BETWEEN ? AND ?\n"
            + "        GROUP BY t.id\n"
            + "        HAVING totalSessions > 0\n"
            + "        ORDER BY totalDuration DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, start);
    _argIndex = 2;
    _statement.bindLong(_argIndex, end);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks",
        "pomodoro_sessions"}, new Callable<List<PomodoroStat>>() {
      @Override
      @NonNull
      public List<PomodoroStat> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatType");
          final int _cursorIndexOfListId = CursorUtil.getColumnIndexOrThrow(_cursor, "listId");
          final int _cursorIndexOfIsImportant = CursorUtil.getColumnIndexOrThrow(_cursor, "isImportant");
          final int _cursorIndexOfEstimatedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedPomodoros");
          final int _cursorIndexOfCompletedPomodoros = CursorUtil.getColumnIndexOrThrow(_cursor, "completedPomodoros");
          final int _cursorIndexOfSortOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "sortOrder");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfTotalSessions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSessions");
          final int _cursorIndexOfTotalDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDuration");
          final List<PomodoroStat> _result = new ArrayList<PomodoroStat>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PomodoroStat _item;
            final int _tmpTotalSessions;
            _tmpTotalSessions = _cursor.getInt(_cursorIndexOfTotalSessions);
            final long _tmpTotalDuration;
            _tmpTotalDuration = _cursor.getLong(_cursorIndexOfTotalDuration);
            final Task _tmpTask;
            if (!(_cursor.isNull(_cursorIndexOfId) && _cursor.isNull(_cursorIndexOfTitle) && _cursor.isNull(_cursorIndexOfDescription) && _cursor.isNull(_cursorIndexOfDueDate) && _cursor.isNull(_cursorIndexOfDueTime) && _cursor.isNull(_cursorIndexOfPriority) && _cursor.isNull(_cursorIndexOfStatus) && _cursor.isNull(_cursorIndexOfRepeatType) && _cursor.isNull(_cursorIndexOfListId) && _cursor.isNull(_cursorIndexOfIsImportant) && _cursor.isNull(_cursorIndexOfEstimatedPomodoros) && _cursor.isNull(_cursorIndexOfCompletedPomodoros) && _cursor.isNull(_cursorIndexOfSortOrder) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfCompletedAt))) {
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final LocalDate _tmpDueDate;
              final String _tmp;
              if (_cursor.isNull(_cursorIndexOfDueDate)) {
                _tmp = null;
              } else {
                _tmp = _cursor.getString(_cursorIndexOfDueDate);
              }
              _tmpDueDate = __dataConverters.toLocalDate(_tmp);
              final LocalDateTime _tmpDueTime;
              final Long _tmp_1;
              if (_cursor.isNull(_cursorIndexOfDueTime)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getLong(_cursorIndexOfDueTime);
              }
              _tmpDueTime = __dataConverters.toLocalDateTime(_tmp_1);
              final Priority _tmpPriority;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPriority);
              _tmpPriority = __dataConverters.toPriority(_tmp_2);
              final TaskStatus _tmpStatus;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfStatus);
              _tmpStatus = __dataConverters.toTaskStatus(_tmp_3);
              final RepeatType _tmpRepeatType;
              final String _tmp_4;
              _tmp_4 = _cursor.getString(_cursorIndexOfRepeatType);
              _tmpRepeatType = __dataConverters.toRepeatType(_tmp_4);
              final Long _tmpListId;
              if (_cursor.isNull(_cursorIndexOfListId)) {
                _tmpListId = null;
              } else {
                _tmpListId = _cursor.getLong(_cursorIndexOfListId);
              }
              final boolean _tmpIsImportant;
              final int _tmp_5;
              _tmp_5 = _cursor.getInt(_cursorIndexOfIsImportant);
              _tmpIsImportant = _tmp_5 != 0;
              final int _tmpEstimatedPomodoros;
              _tmpEstimatedPomodoros = _cursor.getInt(_cursorIndexOfEstimatedPomodoros);
              final int _tmpCompletedPomodoros;
              _tmpCompletedPomodoros = _cursor.getInt(_cursorIndexOfCompletedPomodoros);
              final int _tmpSortOrder;
              _tmpSortOrder = _cursor.getInt(_cursorIndexOfSortOrder);
              final LocalDateTime _tmpCreatedAt;
              final Long _tmp_6;
              if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
                _tmp_6 = null;
              } else {
                _tmp_6 = _cursor.getLong(_cursorIndexOfCreatedAt);
              }
              final LocalDateTime _tmp_7 = __dataConverters.toLocalDateTime(_tmp_6);
              if (_tmp_7 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
              } else {
                _tmpCreatedAt = _tmp_7;
              }
              final LocalDateTime _tmpUpdatedAt;
              final Long _tmp_8;
              if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
                _tmp_8 = null;
              } else {
                _tmp_8 = _cursor.getLong(_cursorIndexOfUpdatedAt);
              }
              final LocalDateTime _tmp_9 = __dataConverters.toLocalDateTime(_tmp_8);
              if (_tmp_9 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDateTime', but it was NULL.");
              } else {
                _tmpUpdatedAt = _tmp_9;
              }
              final LocalDateTime _tmpCompletedAt;
              final Long _tmp_10;
              if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
                _tmp_10 = null;
              } else {
                _tmp_10 = _cursor.getLong(_cursorIndexOfCompletedAt);
              }
              _tmpCompletedAt = __dataConverters.toLocalDateTime(_tmp_10);
              _tmpTask = new Task(_tmpId,_tmpTitle,_tmpDescription,_tmpDueDate,_tmpDueTime,_tmpPriority,_tmpStatus,_tmpRepeatType,_tmpListId,_tmpIsImportant,_tmpEstimatedPomodoros,_tmpCompletedPomodoros,_tmpSortOrder,_tmpCreatedAt,_tmpUpdatedAt,_tmpCompletedAt);
            } else {
              _tmpTask = null;
            }
            _item = new PomodoroStat(_tmpTask,_tmpTotalSessions,_tmpTotalDuration);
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
  public Flow<List<SubTaskProgress>> getAllSubTaskProgress() {
    final String _sql = "\n"
            + "        SELECT t.id as taskId, \n"
            + "               COUNT(st.id) as total, \n"
            + "               SUM(CASE WHEN st.isCompleted = 1 THEN 1 ELSE 0 END) as completed\n"
            + "        FROM tasks t\n"
            + "        LEFT JOIN subtasks st ON t.id = st.taskId\n"
            + "        GROUP BY t.id\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tasks",
        "subtasks"}, new Callable<List<SubTaskProgress>>() {
      @Override
      @NonNull
      public List<SubTaskProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTaskId = 0;
          final int _cursorIndexOfTotal = 1;
          final int _cursorIndexOfCompleted = 2;
          final List<SubTaskProgress> _result = new ArrayList<SubTaskProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SubTaskProgress _item;
            final long _tmpTaskId;
            _tmpTaskId = _cursor.getLong(_cursorIndexOfTaskId);
            final int _tmpTotal;
            _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
            final int _tmpCompleted;
            _tmpCompleted = _cursor.getInt(_cursorIndexOfCompleted);
            _item = new SubTaskProgress(_tmpTaskId,_tmpTotal,_tmpCompleted);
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
