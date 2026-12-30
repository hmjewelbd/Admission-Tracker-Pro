package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.AdmissionNotice
import com.example.data.model.EmergencyContact
import com.example.data.model.TransportRoute
import com.example.data.model.UniversityCampus

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(";;")

    @TypeConverter
    fun toList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split(";;").filter { it.isNotBlank() }
}

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val universityId: String,
    val universityName: String,
    val universityShort: String,
    val title: String,
    val unit: String,
    val category: String,
    val applicationStart: String,
    val applicationDeadline: String,
    val examDate: String,
    val applicationFee: String,
    val eligibility: String,
    val officialUrl: String,
    val sourceUrl: String,
    val summary: String,
    val status: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): AdmissionNotice = AdmissionNotice(
        id = id,
        universityId = universityId,
        universityName = universityName,
        universityShort = universityShort,
        title = title,
        unit = unit,
        category = category,
        applicationStart = applicationStart,
        applicationDeadline = applicationDeadline,
        examDate = examDate,
        applicationFee = applicationFee,
        eligibility = eligibility,
        officialUrl = officialUrl,
        sourceUrl = sourceUrl,
        summary = summary,
        status = status
    )

    companion object {
        fun fromDomain(notice: AdmissionNotice): NoticeEntity = NoticeEntity(
            id = notice.id,
            universityId = notice.universityId,
            universityName = notice.universityName,
            universityShort = notice.universityShort,
            title = notice.title,
            unit = notice.unit,
            category = notice.category,
            applicationStart = notice.applicationStart,
            applicationDeadline = notice.applicationDeadline,
            examDate = notice.examDate,
            applicationFee = notice.applicationFee,
            eligibility = notice.eligibility,
            officialUrl = notice.officialUrl,
            sourceUrl = notice.sourceUrl,
            summary = notice.summary,
            status = notice.status,
            updatedAtMillis = notice.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "universities")
data class UniversityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val city: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val website: String,
    val departments: List<String>
) {
    fun toDomain(): UniversityCampus = UniversityCampus(
        id = id,
        name = name,
        shortName = shortName,
        city = city,
        category = category,
        latitude = latitude,
        longitude = longitude,
        address = address,
        website = website,
        departments = departments
    )

    companion object {
        fun fromDomain(campus: UniversityCampus): UniversityEntity = UniversityEntity(
            id = campus.id,
            name = campus.name,
            shortName = campus.shortName,
            city = campus.city,
            category = campus.category,
            latitude = campus.latitude,
            longitude = campus.longitude,
            address = campus.address,
            website = campus.website,
            departments = campus.departments
        )
    }
}

@Entity(tableName = "transport_routes")
data class TransportEntity(
    @PrimaryKey val id: String,
    val originCity: String,
    val destinationCity: String,
    val universityName: String,
    val mode: String,
    val carrierName: String,
    val departurePoint: String,
    val schedule: String,
    val duration: String,
    val fareRange: String,
    val notes: String
) {
    fun toDomain(): TransportRoute = TransportRoute(
        id = id,
        originCity = originCity,
        destinationCity = destinationCity,
        universityName = universityName,
        mode = mode,
        carrierName = carrierName,
        departurePoint = departurePoint,
        schedule = schedule,
        duration = duration,
        fareRange = fareRange,
        notes = notes
    )

    companion object {
        fun fromDomain(route: TransportRoute): TransportEntity = TransportEntity(
            id = route.id,
            originCity = route.originCity,
            destinationCity = route.destinationCity,
            universityName = route.universityName,
            mode = route.mode,
            carrierName = route.carrierName,
            departurePoint = route.departurePoint,
            schedule = route.schedule,
            duration = route.duration,
            fareRange = route.fareRange,
            notes = route.notes
        )
    }
}

@Entity(tableName = "emergency_contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val title: String,
    val organization: String,
    val category: String,
    val phone: String,
    val email: String,
    val hours: String
) {
    fun toDomain(): EmergencyContact = EmergencyContact(
        id = id,
        title = title,
        organization = organization,
        category = category,
        phone = phone,
        email = email,
        hours = hours
    )

    companion object {
        fun fromDomain(contact: EmergencyContact): ContactEntity = ContactEntity(
            id = contact.id,
            title = contact.title,
            organization = contact.organization,
            category = contact.category,
            phone = contact.phone,
            email = contact.email,
            hours = contact.hours
        )
    }
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val noticeId: String,
    val bookmarkedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val noticeId: String,
    val title: String,
    val universityShort: String,
    val triggerAtMillis: Long,
    val daysBefore: Int,
    val enabled: Boolean = true
)
