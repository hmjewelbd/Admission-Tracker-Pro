package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AdmissionCategory(val labelBn: String, val labelEn: String) {
    GENERAL("সাধারণ", "General"),
    ENGINEERING("প্রকৌশল", "Engineering"),
    MEDICAL("মেডিকেল", "Medical"),
    GST("গুচ্ছ (GST)", "GST"),
    AGRICULTURE("কৃষি", "Agriculture"),
    SCIENCE_TECH("বিজ্ঞান ও প্রযুক্তি", "Science & Tech"),
    PRIVATE("প্রাইভেট", "Private");

    companion object {
        fun safeValueOf(raw: String): AdmissionCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GENERAL
    }
}

enum class NoticeStatus(val labelBn: String, val labelEn: String) {
    UPCOMING("আসন্ন", "Upcoming"),
    OPEN("চলমান", "Open"),
    CLOSING_SOON("শেষ পর্যায়ে", "Closing Soon"),
    EXAM_SOON("পরীক্ষা নিকটবর্তী", "Exam Soon"),
    CLOSED("সমাপ্ত", "Closed");

    companion object {
        fun safeValueOf(raw: String): NoticeStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class TransportMode(val labelBn: String) {
    TRAIN("ট্রেন"),
    BUS("বাস");

    companion object {
        fun safeValueOf(raw: String): TransportMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BUS
    }
}

enum class ContactCategory(val labelBn: String) {
    ADMISSION("ভর্তি হেল্পলাইন"),
    EMERGENCY("জরুরি সেবা"),
    TRANSIT("যাতায়াত সহায়তা"),
    MEDICAL("মেডিকেল");

    companion object {
        fun safeValueOf(raw: String): ContactCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ADMISSION
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AdmissionNotice(
    @DocumentId val id: String = "",
    val universityId: String = "",
    val universityName: String = "",
    val universityShort: String = "",
    val title: String = "",
    val unit: String = "",
    val category: String = AdmissionCategory.GENERAL.name,
    val applicationStart: String = "",
    val applicationDeadline: String = "",
    val examDate: String = "",
    val applicationFee: String = "",
    val eligibility: String = "",
    val officialUrl: String = "",
    val sourceUrl: String = "",
    val summary: String = "",
    val status: String = NoticeStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UniversityCampus(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val city: String = "",
    val category: String = AdmissionCategory.GENERAL.name,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val website: String = "",
    val departments: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CampusDepartment(
    val name: String,
    val building: String,
    val latitude: Double,
    val longitude: Double
) {
    companion object {
        fun parse(raw: String, fallbackLat: Double, fallbackLng: Double): CampusDepartment {
            val parts = raw.split("|").map { it.trim() }
            val name = parts.getOrNull(0).orEmpty().ifBlank { raw }
            val building = parts.getOrNull(1).orEmpty().ifBlank { "Academic Campus" }
            val coords = parts.getOrNull(2)?.split(",")?.mapNotNull { it.trim().toDoubleOrNull() }
            val lat = coords?.getOrNull(0) ?: fallbackLat
            val lng = coords?.getOrNull(1) ?: fallbackLng
            return CampusDepartment(name, building, lat, lng)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class TransportRoute(
    @DocumentId val id: String = "",
    val originCity: String = "Rajshahi",
    val destinationCity: String = "",
    val universityName: String = "",
    val mode: String = TransportMode.TRAIN.name,
    val carrierName: String = "",
    val departurePoint: String = "",
    val schedule: String = "",
    val duration: String = "",
    val fareRange: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmergencyContact(
    @DocumentId val id: String = "",
    val title: String = "",
    val organization: String = "",
    val category: String = ContactCategory.ADMISSION.name,
    val phone: String = "",
    val email: String = "",
    val hours: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "USER",
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserBookmark(
    @DocumentId val id: String = "",
    val noticeId: String = "",
    val title: String = "",
    val universityShort: String = "",
    val applicationDeadline: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReminder(
    @DocumentId val id: String = "",
    val noticeId: String = "",
    val title: String = "",
    val triggerAtMillis: Long = 0L,
    val daysBefore: Int = 3,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
