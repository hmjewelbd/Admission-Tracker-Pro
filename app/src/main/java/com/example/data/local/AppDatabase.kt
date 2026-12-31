package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        NoticeEntity::class,
        UniversityEntity::class,
        TransportEntity::class,
        ContactEntity::class,
        BookmarkEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun admissionDao(): AdmissionDao

    suspend fun ensureSeeded() {
        val dao = admissionDao()
        dao.insertMissingNotices(SeedDataProvider.initialNotices())
        dao.insertMissingUniversities(SeedDataProvider.initialUniversities())
        dao.insertMissingTransportRoutes(SeedDataProvider.initialTransportRoutes())
        dao.insertMissingContacts(SeedDataProvider.initialContacts())
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "admission_tracker_pro.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
