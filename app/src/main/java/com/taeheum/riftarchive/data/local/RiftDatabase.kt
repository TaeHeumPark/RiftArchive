package com.taeheum.riftarchive.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MatchEntity::class], version = 1, exportSchema = true)
abstract class RiftDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile private var instance: RiftDatabase? = null
        fun get(context: Context): RiftDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, RiftDatabase::class.java, "rift-archive.db",
            ).build().also { instance = it }
        }
    }
}
