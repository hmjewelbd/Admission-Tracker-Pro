package com.example.data.local

object SeedDataProvider {

    fun initialNotices(): List<NoticeEntity> =
        SeedNoticesCatalog.activeNotices() + SeedNoticesCatalog.closedNotices()

    fun initialUniversities(): List<UniversityEntity> =
        SeedCampusesCatalog.publicAndSpecialized() + SeedCampusesCatalog.scienceTechAgriAndPrivate()

    fun initialTransportRoutes(): List<TransportEntity> =
        SeedLogisticsCatalog.transportRoutes()

    fun initialContacts(): List<ContactEntity> =
        SeedLogisticsCatalog.emergencyContacts()
}
