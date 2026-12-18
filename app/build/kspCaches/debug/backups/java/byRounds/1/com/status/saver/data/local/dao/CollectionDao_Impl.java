package com.status.saver.data.local.dao;

import android.database.Cursor;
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
import com.status.saver.data.local.entity.CollectionEntity;
import com.status.saver.data.local.entity.CollectionMediaCrossRef;
import com.status.saver.data.local.entity.SavedMediaEntity;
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
public final class CollectionDao_Impl implements CollectionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CollectionEntity> __insertionAdapterOfCollectionEntity;

  private final EntityInsertionAdapter<CollectionMediaCrossRef> __insertionAdapterOfCollectionMediaCrossRef;

  private final SharedSQLiteStatement __preparedStmtOfRenameCollection;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCoverMedia;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCrossRefsForCollection;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCollection;

  private final SharedSQLiteStatement __preparedStmtOfRemoveMediaCrossRef;

  public CollectionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCollectionEntity = new EntityInsertionAdapter<CollectionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `collections` (`id`,`name`,`coverMediaId`,`createdAt`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getCoverMediaId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getCoverMediaId());
        }
        statement.bindLong(4, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfCollectionMediaCrossRef = new EntityInsertionAdapter<CollectionMediaCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `collection_media_cross_ref` (`collectionId`,`mediaId`,`addedAt`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionMediaCrossRef entity) {
        statement.bindLong(1, entity.getCollectionId());
        statement.bindLong(2, entity.getMediaId());
        statement.bindLong(3, entity.getAddedAt());
      }
    };
    this.__preparedStmtOfRenameCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE collections SET name = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateCoverMedia = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE collections SET coverMediaId = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteCrossRefsForCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collection_media_cross_ref WHERE collectionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collections WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfRemoveMediaCrossRef = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collection_media_cross_ref WHERE collectionId = ? AND mediaId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertCollection(final CollectionEntity collection,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCollectionEntity.insertAndReturnId(collection);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object addMediaCrossRefs(final List<CollectionMediaCrossRef> refs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCollectionMediaCrossRef.insert(refs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object renameCollection(final long collectionId, final String newName,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRenameCollection.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, newName);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, collectionId);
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
          __preparedStmtOfRenameCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCoverMedia(final long collectionId, final Long coverMediaId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCoverMedia.acquire();
        int _argIndex = 1;
        if (coverMediaId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, coverMediaId);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, collectionId);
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
          __preparedStmtOfUpdateCoverMedia.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCrossRefsForCollection(final long collectionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCrossRefsForCollection.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, collectionId);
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
          __preparedStmtOfDeleteCrossRefsForCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCollection(final long collectionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCollection.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, collectionId);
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
          __preparedStmtOfDeleteCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object removeMediaCrossRef(final long collectionId, final long mediaId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveMediaCrossRef.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, collectionId);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, mediaId);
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
          __preparedStmtOfRemoveMediaCrossRef.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CollectionWithStats>> observeCollectionsWithStats() {
    final String _sql = "\n"
            + "        SELECT c.id,\n"
            + "               c.name,\n"
            + "               c.coverMediaId,\n"
            + "               COALESCE(\n"
            + "                   (SELECT sm.savedUri FROM saved_media sm WHERE sm.id = c.coverMediaId LIMIT 1),\n"
            + "                   (SELECT sm2.savedUri FROM saved_media sm2\n"
            + "                    INNER JOIN collection_media_cross_ref ref2 ON ref2.mediaId = sm2.id\n"
            + "                    WHERE ref2.collectionId = c.id\n"
            + "                    ORDER BY ref2.addedAt DESC LIMIT 1)\n"
            + "               ) AS coverMediaUri,\n"
            + "               (SELECT COUNT(*) FROM collection_media_cross_ref ref WHERE ref.collectionId = c.id) AS mediaCount,\n"
            + "               c.createdAt\n"
            + "        FROM collections c\n"
            + "        ORDER BY c.createdAt DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"saved_media",
        "collection_media_cross_ref", "collections"}, new Callable<List<CollectionWithStats>>() {
      @Override
      @NonNull
      public List<CollectionWithStats> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfName = 1;
          final int _cursorIndexOfCoverMediaId = 2;
          final int _cursorIndexOfCoverMediaUri = 3;
          final int _cursorIndexOfMediaCount = 4;
          final int _cursorIndexOfCreatedAt = 5;
          final List<CollectionWithStats> _result = new ArrayList<CollectionWithStats>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CollectionWithStats _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpCoverMediaId;
            if (_cursor.isNull(_cursorIndexOfCoverMediaId)) {
              _tmpCoverMediaId = null;
            } else {
              _tmpCoverMediaId = _cursor.getLong(_cursorIndexOfCoverMediaId);
            }
            final String _tmpCoverMediaUri;
            if (_cursor.isNull(_cursorIndexOfCoverMediaUri)) {
              _tmpCoverMediaUri = null;
            } else {
              _tmpCoverMediaUri = _cursor.getString(_cursorIndexOfCoverMediaUri);
            }
            final int _tmpMediaCount;
            _tmpMediaCount = _cursor.getInt(_cursorIndexOfMediaCount);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CollectionWithStats(_tmpId,_tmpName,_tmpCoverMediaId,_tmpCoverMediaUri,_tmpMediaCount,_tmpCreatedAt);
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
  public Flow<List<SavedMediaEntity>> observeMediaInCollection(final long collectionId) {
    final String _sql = "\n"
            + "        SELECT sm.* FROM saved_media sm\n"
            + "        INNER JOIN collection_media_cross_ref ref ON ref.mediaId = sm.id\n"
            + "        WHERE ref.collectionId = ?\n"
            + "        ORDER BY ref.addedAt DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, collectionId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"saved_media",
        "collection_media_cross_ref"}, new Callable<List<SavedMediaEntity>>() {
      @Override
      @NonNull
      public List<SavedMediaEntity> call() throws Exception {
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
  public Object deleteCrossRefsForMediaIds(final List<Long> mediaIds,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM collection_media_cross_ref WHERE mediaId IN (");
        final int _inputSize = mediaIds.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (long _item : mediaIds) {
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
