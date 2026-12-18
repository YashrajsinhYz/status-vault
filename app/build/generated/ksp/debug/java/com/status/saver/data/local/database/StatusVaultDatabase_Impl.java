package com.status.saver.data.local.database;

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
import com.status.saver.data.local.dao.CollectionDao;
import com.status.saver.data.local.dao.CollectionDao_Impl;
import com.status.saver.data.local.dao.SavedMediaDao;
import com.status.saver.data.local.dao.SavedMediaDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class StatusVaultDatabase_Impl extends StatusVaultDatabase {
  private volatile SavedMediaDao _savedMediaDao;

  private volatile CollectionDao _collectionDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `saved_media` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sourceUri` TEXT NOT NULL, `savedUri` TEXT NOT NULL, `fileName` TEXT NOT NULL, `mimeType` TEXT NOT NULL, `mediaType` TEXT NOT NULL, `sizeBytes` INTEGER NOT NULL, `savedAt` INTEGER NOT NULL, `contentHash` TEXT, `isFavorite` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_media_sourceUri` ON `saved_media` (`sourceUri`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_media_savedUri` ON `saved_media` (`savedUri`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_media_contentHash` ON `saved_media` (`contentHash`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `collections` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `coverMediaId` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `collection_media_cross_ref` (`collectionId` INTEGER NOT NULL, `mediaId` INTEGER NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`collectionId`, `mediaId`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_collection_media_cross_ref_mediaId` ON `collection_media_cross_ref` (`mediaId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a97ceb95c3a5c20766a8a46d487bbb1f')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `saved_media`");
        db.execSQL("DROP TABLE IF EXISTS `collections`");
        db.execSQL("DROP TABLE IF EXISTS `collection_media_cross_ref`");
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
        final HashMap<String, TableInfo.Column> _columnsSavedMedia = new HashMap<String, TableInfo.Column>(10);
        _columnsSavedMedia.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("sourceUri", new TableInfo.Column("sourceUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("savedUri", new TableInfo.Column("savedUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("fileName", new TableInfo.Column("fileName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("mimeType", new TableInfo.Column("mimeType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("mediaType", new TableInfo.Column("mediaType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("sizeBytes", new TableInfo.Column("sizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("savedAt", new TableInfo.Column("savedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("contentHash", new TableInfo.Column("contentHash", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavedMedia.put("isFavorite", new TableInfo.Column("isFavorite", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSavedMedia = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSavedMedia = new HashSet<TableInfo.Index>(3);
        _indicesSavedMedia.add(new TableInfo.Index("index_saved_media_sourceUri", false, Arrays.asList("sourceUri"), Arrays.asList("ASC")));
        _indicesSavedMedia.add(new TableInfo.Index("index_saved_media_savedUri", true, Arrays.asList("savedUri"), Arrays.asList("ASC")));
        _indicesSavedMedia.add(new TableInfo.Index("index_saved_media_contentHash", false, Arrays.asList("contentHash"), Arrays.asList("ASC")));
        final TableInfo _infoSavedMedia = new TableInfo("saved_media", _columnsSavedMedia, _foreignKeysSavedMedia, _indicesSavedMedia);
        final TableInfo _existingSavedMedia = TableInfo.read(db, "saved_media");
        if (!_infoSavedMedia.equals(_existingSavedMedia)) {
          return new RoomOpenHelper.ValidationResult(false, "saved_media(com.status.saver.data.local.entity.SavedMediaEntity).\n"
                  + " Expected:\n" + _infoSavedMedia + "\n"
                  + " Found:\n" + _existingSavedMedia);
        }
        final HashMap<String, TableInfo.Column> _columnsCollections = new HashMap<String, TableInfo.Column>(4);
        _columnsCollections.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("coverMediaId", new TableInfo.Column("coverMediaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollections.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCollections = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCollections = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCollections = new TableInfo("collections", _columnsCollections, _foreignKeysCollections, _indicesCollections);
        final TableInfo _existingCollections = TableInfo.read(db, "collections");
        if (!_infoCollections.equals(_existingCollections)) {
          return new RoomOpenHelper.ValidationResult(false, "collections(com.status.saver.data.local.entity.CollectionEntity).\n"
                  + " Expected:\n" + _infoCollections + "\n"
                  + " Found:\n" + _existingCollections);
        }
        final HashMap<String, TableInfo.Column> _columnsCollectionMediaCrossRef = new HashMap<String, TableInfo.Column>(3);
        _columnsCollectionMediaCrossRef.put("collectionId", new TableInfo.Column("collectionId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollectionMediaCrossRef.put("mediaId", new TableInfo.Column("mediaId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollectionMediaCrossRef.put("addedAt", new TableInfo.Column("addedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCollectionMediaCrossRef = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCollectionMediaCrossRef = new HashSet<TableInfo.Index>(1);
        _indicesCollectionMediaCrossRef.add(new TableInfo.Index("index_collection_media_cross_ref_mediaId", false, Arrays.asList("mediaId"), Arrays.asList("ASC")));
        final TableInfo _infoCollectionMediaCrossRef = new TableInfo("collection_media_cross_ref", _columnsCollectionMediaCrossRef, _foreignKeysCollectionMediaCrossRef, _indicesCollectionMediaCrossRef);
        final TableInfo _existingCollectionMediaCrossRef = TableInfo.read(db, "collection_media_cross_ref");
        if (!_infoCollectionMediaCrossRef.equals(_existingCollectionMediaCrossRef)) {
          return new RoomOpenHelper.ValidationResult(false, "collection_media_cross_ref(com.status.saver.data.local.entity.CollectionMediaCrossRef).\n"
                  + " Expected:\n" + _infoCollectionMediaCrossRef + "\n"
                  + " Found:\n" + _existingCollectionMediaCrossRef);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "a97ceb95c3a5c20766a8a46d487bbb1f", "3e69ddd8a9ac4d14af894a5812a61d76");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "saved_media","collections","collection_media_cross_ref");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `saved_media`");
      _db.execSQL("DELETE FROM `collections`");
      _db.execSQL("DELETE FROM `collection_media_cross_ref`");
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
    _typeConvertersMap.put(SavedMediaDao.class, SavedMediaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CollectionDao.class, CollectionDao_Impl.getRequiredConverters());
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
  public SavedMediaDao savedMediaDao() {
    if (_savedMediaDao != null) {
      return _savedMediaDao;
    } else {
      synchronized(this) {
        if(_savedMediaDao == null) {
          _savedMediaDao = new SavedMediaDao_Impl(this);
        }
        return _savedMediaDao;
      }
    }
  }

  @Override
  public CollectionDao collectionDao() {
    if (_collectionDao != null) {
      return _collectionDao;
    } else {
      synchronized(this) {
        if(_collectionDao == null) {
          _collectionDao = new CollectionDao_Impl(this);
        }
        return _collectionDao;
      }
    }
  }
}
