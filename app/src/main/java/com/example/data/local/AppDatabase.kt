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
        if (dao.countNotices() == 0) {
            dao.upsertNotices(SeedDataProvider.initialNotices())
        }
        if (dao.countUniversities() == 0) {
            dao.upsertUniversities(SeedDataProvider.initialUniversities())
        }
        if (dao.countTransportRoutes() == 0) {
            dao.upsertTransportRoutes(SeedDataProvider.initialTransportRoutes())
        }
        if (dao.countContacts() == 0) {
            dao.upsertContacts(SeedDataProvider.initialContacts())
        }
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
