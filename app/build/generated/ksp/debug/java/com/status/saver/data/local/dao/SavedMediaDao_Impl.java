package com.status.saver.data.local.dao;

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
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.status.saver.data.local.entity.SavedMediaEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class SavedMediaDao_Impl implements SavedMediaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SavedMediaEntity> __insertionAdapterOfSavedMediaEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFavorite;

  public SavedMediaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSavedMediaEntity = new EntityInsertionAdapter<SavedMediaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `saved_media` (`id`,`sourceUri`,`savedUri`,`fileName`,`mimeType`,`mediaType`,`sizeBytes`,`savedAt`,`contentHash`,`isFavorite`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SavedMediaEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSourceUri());
        statement.bindString(3, entity.getSavedUri());
        statement.bindString(4, entity.getFileName());
        statement.bindString(5, entity.getMimeType());
        statement.bindString(6, entity.getMediaType());
        statement.bindLong(7, entity.getSizeBytes());
        statement.bindLong(8, entity.getSavedAt());
        if (entity.getContentHash() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getContentHash());
        }
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(10, _tmp);
      }
    };
    this.__preparedStmtOfUpdateFavorite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE saved_media SET isFavorite = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final SavedMediaEntity entity,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSavedMediaEntity.insertAndReturnId(entity);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFavorite(final long id, final boolean isFavorite,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFavorite.acquire();
        int _argIndex = 1;
        final int _tmp = isFavorite ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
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
          __preparedStmtOfUpdateFavorite.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SavedMediaEntity>> observeAll() {
    final String _sql = "SELECT `saved_media`.`id` AS `id`, `saved_media`.`sourceUri` AS `sourceUri`, `saved_media`.`savedUri` AS `savedUri`, `saved_media`.`fileName` AS `fileName`, `saved_media`.`mimeType` AS `mimeType`, `saved_media`.`mediaType` AS `mediaType`, `saved_media`.`sizeBytes` AS `sizeBytes`, `saved_media`.`savedAt` AS `savedAt`, `saved_media`.`contentHash` AS `contentHash`, `saved_media`.`isFavorite` AS `isFavorite` FROM saved_media ORDER BY savedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"saved_media"}, new Callable<List<SavedMediaEntity>>() {
      @Override
      @NonNull
      public List<SavedMediaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfSourceUri = 1;
          final int _cursorIndexOfSavedUri = 2;
          final int _cursorIndexOfFileName = 3;
          final int _cursorIndexOfMimeType = 4;
          final int _cursorIndexOfMediaType = 5;
          final int _cursorIndexOfSizeBytes = 6;
          final int _cursorIndexOfSavedAt = 7;
          final int _cursorIndexOfContentHash = 8;
          final int _cursorIndexOfIsFavorite = 9;
          final List<SavedMediaEntity> _result = new ArrayList<SavedMediaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SavedMediaEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _item = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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
  public Flow<List<SavedMediaEntity>> observeFavorites() {
    final String _sql = "SELECT `saved_media`.`id` AS `id`, `saved_media`.`sourceUri` AS `sourceUri`, `saved_media`.`savedUri` AS `savedUri`, `saved_media`.`fileName` AS `fileName`, `saved_media`.`mimeType` AS `mimeType`, `saved_media`.`mediaType` AS `mediaType`, `saved_media`.`sizeBytes` AS `sizeBytes`, `saved_media`.`savedAt` AS `savedAt`, `saved_media`.`contentHash` AS `contentHash`, `saved_media`.`isFavorite` AS `isFavorite` FROM saved_media WHERE isFavorite = 1 ORDER BY savedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"saved_media"}, new Callable<List<SavedMediaEntity>>() {
      @Override
      @NonNull
      public List<SavedMediaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfSourceUri = 1;
          final int _cursorIndexOfSavedUri = 2;
          final int _cursorIndexOfFileName = 3;
          final int _cursorIndexOfMimeType = 4;
          final int _cursorIndexOfMediaType = 5;
          final int _cursorIndexOfSizeBytes = 6;
          final int _cursorIndexOfSavedAt = 7;
          final int _cursorIndexOfContentHash = 8;
          final int _cursorIndexOfIsFavorite = 9;
          final List<SavedMediaEntity> _result = new ArrayList<SavedMediaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SavedMediaEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _item = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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
  public Object getAllOnce(final Continuation<? super List<SavedMediaEntity>> $completion) {
    final String _sql = "SELECT `saved_media`.`id` AS `id`, `saved_media`.`sourceUri` AS `sourceUri`, `saved_media`.`savedUri` AS `savedUri`, `saved_media`.`fileName` AS `fileName`, `saved_media`.`mimeType` AS `mimeType`, `saved_media`.`mediaType` AS `mediaType`, `saved_media`.`sizeBytes` AS `sizeBytes`, `saved_media`.`savedAt` AS `savedAt`, `saved_media`.`contentHash` AS `contentHash`, `saved_media`.`isFavorite` AS `isFavorite` FROM saved_media";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SavedMediaEntity>>() {
      @Override
      @NonNull
      public List<SavedMediaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfSourceUri = 1;
          final int _cursorIndexOfSavedUri = 2;
          final int _cursorIndexOfFileName = 3;
          final int _cursorIndexOfMimeType = 4;
          final int _cursorIndexOfMediaType = 5;
          final int _cursorIndexOfSizeBytes = 6;
          final int _cursorIndexOfSavedAt = 7;
          final int _cursorIndexOfContentHash = 8;
          final int _cursorIndexOfIsFavorite = 9;
          final List<SavedMediaEntity> _result = new ArrayList<SavedMediaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SavedMediaEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _item = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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
  public Object getById(final long id, final Continuation<? super SavedMediaEntity> $completion) {
    final String _sql = "SELECT * FROM saved_media WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SavedMediaEntity>() {
      @Override
      @Nullable
      public SavedMediaEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfSavedUri = CursorUtil.getColumnIndexOrThrow(_cursor, "savedUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaType");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfSavedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "savedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final SavedMediaEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _result = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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

  @Override
  public Object findBySourceUri(final String sourceUri,
      final Continuation<? super SavedMediaEntity> $completion) {
    final String _sql = "SELECT * FROM saved_media WHERE sourceUri = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sourceUri);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SavedMediaEntity>() {
      @Override
      @Nullable
      public SavedMediaEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfSavedUri = CursorUtil.getColumnIndexOrThrow(_cursor, "savedUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaType");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfSavedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "savedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final SavedMediaEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _result = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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

  @Override
  public Object findByMetadata(final String fileName, final long sizeBytes,
      final Continuation<? super SavedMediaEntity> $completion) {
    final String _sql = "SELECT * FROM saved_media WHERE fileName = ? AND sizeBytes = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, fileName);
    _argIndex = 2;
    _statement.bindLong(_argIndex, sizeBytes);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SavedMediaEntity>() {
      @Override
      @Nullable
      public SavedMediaEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfSavedUri = CursorUtil.getColumnIndexOrThrow(_cursor, "savedUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaType");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfSavedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "savedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final SavedMediaEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _result = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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

  @Override
  public Object findByHash(final String hash,
      final Continuation<? super SavedMediaEntity> $completion) {
    final String _sql = "SELECT * FROM saved_media WHERE contentHash = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, hash);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SavedMediaEntity>() {
      @Override
      @Nullable
      public SavedMediaEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfSavedUri = CursorUtil.getColumnIndexOrThrow(_cursor, "savedUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfMediaType = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaType");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfSavedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "savedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final SavedMediaEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpSavedUri;
            _tmpSavedUri = _cursor.getString(_cursorIndexOfSavedUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpMediaType;
            _tmpMediaType = _cursor.getString(_cursorIndexOfMediaType);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpSavedAt;
            _tmpSavedAt = _cursor.getLong(_cursorIndexOfSavedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _result = new SavedMediaEntity(_tmpId,_tmpSourceUri,_tmpSavedUri,_tmpFileName,_tmpMimeType,_tmpMediaType,_tmpSizeBytes,_tmpSavedAt,_tmpContentHash,_tmpIsFavorite);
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

  @Override
  public Object getTotalSizeBytes(final Continuation<? super Long> $completion) {
    final String _sql = "SELECT COALESCE(SUM(sizeBytes), 0) FROM saved_media";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final long _tmp;
            _tmp = _cursor.getLong(0);
            _result = _tmp;
          } else {
            _result = 0L;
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
  public Object deleteByIds(final List<Long> ids, final Continuation<? super Integer> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM saved_media WHERE id IN (");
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
          final Integer _result = _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return _result;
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
