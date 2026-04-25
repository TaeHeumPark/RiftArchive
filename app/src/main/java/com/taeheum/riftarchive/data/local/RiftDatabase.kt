package com.taeheum.riftarchive.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [MatchEntity::class, PlayerEntity::class], version = 2, exportSchema = true)
abstract class RiftDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun playerDao(): PlayerDao

    companion object {
        @Volatile private var instance: RiftDatabase? = null
        fun get(context: Context): RiftDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, RiftDatabase::class.java, "rift-archive.db",
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS players (" +
                        "puuid TEXT NOT NULL PRIMARY KEY, " +
                        "gameName TEXT NOT NULL, tagLine TEXT NOT NULL, " +
                        "selected INTEGER NOT NULL)",
                )
            }
        }
    }
}
