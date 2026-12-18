package com.status.saver.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.status.saver.data.local.dao.CollectionDao
import com.status.saver.data.local.dao.SavedMediaDao
import com.status.saver.data.local.entity.CollectionEntity
import com.status.saver.data.local.entity.CollectionMediaCrossRef
import com.status.saver.data.local.entity.SavedMediaEntity

@Database(
    entities = [
        SavedMediaEntity::class,
        CollectionEntity::class,
        CollectionMediaCrossRef::class
    ],
    version = 1,
    exportSchema = true
)
abstract class StatusVaultDatabase : RoomDatabase() {
    abstract fun savedMediaDao(): SavedMediaDao
    abstract fun collectionDao(): CollectionDao

    companion object {
        const val DATABASE_NAME = "status_vault.db"
    }
}
