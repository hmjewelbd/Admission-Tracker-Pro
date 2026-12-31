package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AdmissionDao {
    @Query("SELECT * FROM notices ORDER BY applicationDeadline ASC")
    fun observeNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices WHERE id = :id LIMIT 1")
    suspend fun getNoticeById(id: String): NoticeEntity?

    @Query("SELECT COUNT(*) FROM notices")
    suspend fun countNotices(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotices(items: List<NoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingNotices(items: List<NoticeEntity>)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: String)

    @Query("SELECT * FROM universities ORDER BY name ASC")
    fun observeUniversities(): Flow<List<UniversityEntity>>

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun countUniversities(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversities(items: List<UniversityEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingUniversities(items: List<UniversityEntity>)

    @Query("DELETE FROM universities WHERE id = :id")
    suspend fun deleteUniversityById(id: String)

    @Query("SELECT * FROM transport_routes ORDER BY destinationCity ASC, mode ASC")
    fun observeTransportRoutes(): Flow<List<TransportEntity>>

    @Query("SELECT COUNT(*) FROM transport_routes")
    suspend fun countTransportRoutes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransportRoutes(items: List<TransportEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingTransportRoutes(items: List<TransportEntity>)

    @Query("DELETE FROM transport_routes WHERE id = :id")
    suspend fun deleteTransportById(id: String)

    @Query("SELECT * FROM emergency_contacts ORDER BY category ASC, title ASC")
    fun observeContacts(): Flow<List<ContactEntity>>

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun countContacts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContacts(items: List<ContactEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingContacts(items: List<ContactEntity>)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteContactById(id: String)

    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE noticeId = :noticeId")
    suspend fun deleteBookmark(noticeId: String)

    @Query("SELECT * FROM reminders ORDER BY triggerAtMillis ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE enabled = 1")
    suspend fun getEnabledReminders(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE noticeId = :noticeId")
    suspend fun deleteReminder(noticeId: String)
}
