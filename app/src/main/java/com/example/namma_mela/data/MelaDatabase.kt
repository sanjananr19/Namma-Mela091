package com.example.namma_mela.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Seat::class, FanComment::class, Drama::class, User::class], version = 6, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MelaDatabase : RoomDatabase() {
    abstract fun melaDao(): MelaDao

    companion object {
        @Volatile
        private var INSTANCE: MelaDatabase? = null

        fun getDatabase(context: Context): MelaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MelaDatabase::class.java,
                    "mela_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
