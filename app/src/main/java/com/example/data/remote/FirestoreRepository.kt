package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AdmissionNotice
import com.example.data.model.EmergencyContact
import com.example.data.model.TransportRoute
import com.example.data.model.UniversityCampus
import com.example.data.model.UserProfile
import com.example.utils.SUPER_ADMIN_EMAIL
import com.example.utils.isSuperAdminUser
import com.example.utils.resolveUserEmail
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

private val VALID_ID_REGEX = Regex("[^a-zA-Z0-9_\\-]")

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun sanitizeId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.trim().replace(VALID_ID_REGEX, "_").take(100)
        return cleaned.ifBlank { "${fallbackPrefix}_${System.currentTimeMillis()}" }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before performing this action.")

    fun observeNotices(): Flow<List<AdmissionNotice>> =
        db.collection("notices")
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "notices")
                throw error
            }
            .let { flow ->
                kotlinx.coroutines.flow.flow {
                    flow.collect { snapshot ->
                        emit(
                            snapshot.toObjects(
                                AdmissionNotice::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        )
                    }
                }
            }

    fun observeUniversities(): Flow<List<UniversityCampus>> =
        db.collection("universities")
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "universities")
                throw error
            }
            .let { flow ->
                kotlinx.coroutines.flow.flow {
                    flow.collect { snapshot ->
                        emit(
                            snapshot.toObjects(
                                UniversityCampus::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        )
                    }
                }
            }

    fun observeTransportRoutes(): Flow<List<TransportRoute>> =
        db.collection("transport_routes")
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "transport_routes")
                throw error
            }
            .let { flow ->
                kotlinx.coroutines.flow.flow {
                    flow.collect { snapshot ->
                        emit(
                            snapshot.toObjects(
                                TransportRoute::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        )
                    }
                }
            }

    fun observeEmergencyContacts(): Flow<List<EmergencyContact>> =
        db.collection("emergency_contacts")
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "emergency_contacts")
                throw error
            }
            .let { flow ->
                kotlinx.coroutines.flow.flow {
                    flow.collect { snapshot ->
                        emit(
                            snapshot.toObjects(
                                EmergencyContact::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        )
                    }
                }
            }

    fun observeAllUsers(): Flow<List<UserProfile>> = kotlinx.coroutines.flow.flow {
        val uid = requireUserId()
        db.collection("users")
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users")
                }
                throw error
            }
            .collect { snapshot ->
                emit(
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                )
            }
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (isSuperAdminUser(user)) {
            return true
        }
        return try {
            val adminDoc = db.collection("admins").document(user.uid).get().await()
            adminDoc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    suspend fun upsertUserProfileOnSignIn(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val resolvedEmail = resolveUserEmail(user).ifBlank {
                if (isSuperAdminUser(user)) SUPER_ADMIN_EMAIL else ""
            }.take(160)
            val isSuperAdmin = isSuperAdminUser(user)
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            val displayName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: resolvedEmail.substringBefore("@").takeIf { it.isNotBlank() }
                ?: "Student").take(100)

            if (!existing.exists()) {
                val payload = mapOf(
                    "uid" to user.uid,
                    "email" to resolvedEmail,
                    "displayName" to displayName,
                    "role" to if (isSuperAdmin) "ADMIN" else "USER",
                    "banned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (isSuperAdmin) {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to displayName,
                    "role" to "ADMIN",
                    "banned" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (resolvedEmail.isNotBlank()) {
                    updatePayload["email"] = resolvedEmail
                }
                docRef.update(updatePayload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to displayName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (isSuperAdmin) {
                val adminRef = db.collection("admins").document(user.uid)
                val adminSnap = adminRef.get().await()
                val adminEmail = resolvedEmail.ifBlank { SUPER_ADMIN_EMAIL }
                if (!adminSnap.exists()) {
                    adminRef.set(
                        mapOf(
                            "uid" to user.uid,
                            "email" to adminEmail,
                            "addedBy" to adminEmail,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    adminRef.update(
                        mapOf(
                            "email" to adminEmail,
                            "addedBy" to adminEmail,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertNotice(notice: AdmissionNotice): Result<Unit> {
        val docId = sanitizeId(notice.id.ifBlank { "${notice.universityShort}_${notice.unit}" }, "notice")
        val path = "notices/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("notices").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "universityId" to notice.universityId.ifBlank { notice.universityShort.lowercase() }.take(64),
                "universityName" to notice.universityName.trim().take(120),
                "universityShort" to notice.universityShort.trim().take(24),
                "title" to notice.title.trim().take(200),
                "unit" to notice.unit.trim().ifBlank { "All Units" }.take(80),
                "category" to notice.category,
                "applicationStart" to notice.applicationStart.trim().take(40),
                "applicationDeadline" to notice.applicationDeadline.trim().take(40),
                "examDate" to notice.examDate.trim().take(60),
                "applicationFee" to notice.applicationFee.trim().take(40),
                "eligibility" to notice.eligibility.trim().take(500),
                "officialUrl" to notice.officialUrl.trim().take(300),
                "sourceUrl" to notice.sourceUrl.trim().take(300),
                "summary" to notice.summary.trim().take(800),
                "status" to notice.status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(common).await()
            } else {
                docRef.set(common + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        val path = "notices/$noticeId"
        return try {
            requireUserId()
            require(noticeId.isNotBlank())
            db.collection("notices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertUniversity(campus: UniversityCampus): Result<Unit> {
        val docId = sanitizeId(campus.id.ifBlank { campus.shortName.lowercase() }, "uni")
        val path = "universities/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("universities").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "name" to campus.name.trim().take(120),
                "shortName" to campus.shortName.trim().take(24),
                "city" to campus.city.trim().take(60),
                "category" to campus.category,
                "latitude" to campus.latitude.coerceIn(-90.0, 90.0),
                "longitude" to campus.longitude.coerceIn(-180.0, 180.0),
                "address" to campus.address.trim().take(250),
                "website" to campus.website.trim().take(250),
                "departments" to campus.departments.take(40).map { it.take(160) },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(common).await()
            } else {
                docRef.set(common + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUniversity(universityId: String): Result<Unit> {
        val path = "universities/$universityId"
        return try {
            requireUserId()
            db.collection("universities").document(universityId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTransportRoute(route: TransportRoute): Result<Unit> {
        val docId = sanitizeId(route.id.ifBlank { "${route.destinationCity}_${route.mode}" }, "route")
        val path = "transport_routes/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("transport_routes").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "originCity" to route.originCity.trim().ifBlank { "Rajshahi" }.take(60),
                "destinationCity" to route.destinationCity.trim().take(60),
                "universityName" to route.universityName.trim().take(120),
                "mode" to route.mode,
                "carrierName" to route.carrierName.trim().take(120),
                "departurePoint" to route.departurePoint.trim().take(120),
                "schedule" to route.schedule.trim().take(160),
                "duration" to route.duration.trim().take(50),
                "fareRange" to route.fareRange.trim().take(60),
                "notes" to route.notes.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(common).await()
            } else {
                docRef.set(common + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTransportRoute(routeId: String): Result<Unit> {
        val path = "transport_routes/$routeId"
        return try {
            requireUserId()
            db.collection("transport_routes").document(routeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertEmergencyContact(contact: EmergencyContact): Result<Unit> {
        val docId = sanitizeId(contact.id.ifBlank { contact.title }, "contact")
        val path = "emergency_contacts/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("emergency_contacts").document(docId)
            val exists = docRef.get().await().exists()
            val common = mapOf(
                "title" to contact.title.trim().take(120),
                "organization" to contact.organization.trim().take(120),
                "category" to contact.category,
                "phone" to contact.phone.trim().take(40),
                "email" to contact.email.trim().take(120),
                "hours" to contact.hours.trim().take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(common).await()
            } else {
                docRef.set(common + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEmergencyContact(contactId: String): Result<Unit> {
        val path = "emergency_contacts/$contactId"
        return try {
            requireUserId()
            db.collection("emergency_contacts").document(contactId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserManagement(userId: String, role: String, banned: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val adminUid = requireUserId()
            val adminEmail = resolveUserEmail(auth.currentUser)
            db.collection("users").document(userId).update(
                mapOf(
                    "role" to role,
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val userDoc = db.collection("users").document(userId).get().await()
            val userEmail = userDoc.getString("email").orEmpty().ifBlank { "user@example.com" }
            val adminDocRef = db.collection("admins").document(userId)
            if (role == "ADMIN" && !banned) {
                val adminExists = adminDocRef.get().await().exists()
                val adminPayload = mapOf(
                    "uid" to userId,
                    "email" to userEmail,
                    "addedBy" to (adminEmail.ifBlank { adminUid }),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (adminExists) {
                    adminDocRef.update(adminPayload - "uid").await()
                } else {
                    adminDocRef.set(adminPayload + ("createdAt" to FieldValue.serverTimestamp())).await()
                }
            } else if (userId != adminUid) {
                if (adminDocRef.get().await().exists()) {
                    adminDocRef.delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserProfile(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val adminUid = requireUserId()
            require(userId != adminUid) { "Cannot delete active Super Admin profile." }
            val adminDocRef = db.collection("admins").document(userId)
            if (adminDocRef.get().await().exists()) {
                adminDocRef.delete().await()
            }
            db.collection("users").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun syncBookmarkToCloud(notice: AdmissionNotice, bookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "users/$uid/bookmarks/${notice.id}"
        return try {
            val ref = db.collection("users").document(uid).collection("bookmarks").document(notice.id)
            if (bookmarked) {
                val exists = ref.get().await().exists()
                val payload = mapOf(
                    "noticeId" to notice.id.take(128),
                    "title" to notice.title.take(200),
                    "universityShort" to notice.universityShort.take(24),
                    "applicationDeadline" to notice.applicationDeadline.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (exists) ref.update(payload).await()
                else ref.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
