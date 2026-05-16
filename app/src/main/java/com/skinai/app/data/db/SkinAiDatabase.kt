package com.skinai.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        SkinProfileEntity::class,
        ProductEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        ProgressEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SkinAiDatabase : RoomDatabase() {
    abstract fun profiles(): SkinProfileDao
    abstract fun products(): ProductDao
    abstract fun routines(): RoutineDao
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var INSTANCE: SkinAiDatabase? = null

        fun get(context: Context): SkinAiDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SkinAiDatabase::class.java,
                    "skinai.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
