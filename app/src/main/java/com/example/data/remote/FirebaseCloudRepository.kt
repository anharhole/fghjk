package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.BookingEntity
import com.example.model.CloudBookingDoc
import com.example.model.FavouriteWorkerDoc
import com.example.model.SavedAddressDoc
import com.example.model.UserProfileDoc
import com.example.model.WorkerProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirebaseCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth: FirebaseAuth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud sync.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedAddresses(userId: String): Flow<List<SavedAddressDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedAddressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudFavourites(userId: String): Flow<List<FavouriteWorkerDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/favourites"
        emitAll(
            db.collection("users").document(uid).collection("favourites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FavouriteWorkerDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudBookings(userId: String): Flow<List<CloudBookingDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudBookingDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureOrUpdateProfile(
        displayName: String,
        email: String,
        phone: String?,
        defaultLocality: String,
        defaultDistrict: String,
        accessibilityMode: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = UserProfileDoc(
                    userId = uid,
                    displayName = displayName,
                    email = email,
                    phone = phone,
                    defaultLocality = defaultLocality,
                    defaultDistrict = defaultDistrict,
                    accessibilityMode = accessibilityMode
                ).toCreateMap(uid)
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to displayName.take(80).ifBlank { "Kera Customer" },
                    "defaultLocality" to defaultLocality.take(80).ifBlank { "Edappally" },
                    "defaultDistrict" to defaultDistrict.take(50).ifBlank { "Ernakulam" },
                    "accessibilityMode" to accessibilityMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!phone.isNullOrBlank()) {
                    updates["phone"] = phone.take(20)
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSavedAddress(address: SavedAddressDoc): Result<Unit> {
        var docPath = "users/unauthenticated/addresses"
        return try {
            val uid = requireUserId()
            require(address.label.isNotBlank() && address.addressLine.length >= 3) {
                "Please enter an address label and street details."
            }
            require(address.pinCode.length in 6..10) {
                "Please enter a valid 6-digit Kerala PIN code."
            }
            val docRef = db.collection("users").document(uid).collection("addresses").document()
            docPath = docRef.path
            docRef.set(address.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedAddress(addressId: String): Result<Unit> {
        var docPath = "users/unauthenticated/addresses/$addressId"
        return try {
            val uid = requireUserId()
            require(addressId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("addresses").document(addressId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncFavourite(worker: WorkerProfile, add: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/favourites/${worker.id}"
        return try {
            val uid = requireUserId()
            val safeId = worker.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val docRef = db.collection("users").document(uid).collection("favourites").document(safeId)
            docPath = docRef.path
            if (add) {
                val payload = FavouriteWorkerDoc(
                    userId = uid,
                    workerId = worker.id,
                    workerName = worker.name,
                    category = worker.categoryGroup.title,
                    locality = worker.locality
                ).toCreateMap(uid)
                docRef.set(payload).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncBookingToCloud(booking: BookingEntity): Result<Unit> {
        var docPath = "users/unauthenticated/bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            val safeId = booking.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val docRef = db.collection("users").document(uid).collection("bookings").document(safeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = CloudBookingDoc(
                    userId = uid,
                    bookingRef = booking.bookingRef,
                    verificationCode = booking.verificationCode,
                    serviceName = booking.serviceName,
                    categoryName = booking.categoryName,
                    workerId = booking.workerId,
                    workerName = booking.workerName,
                    problemDescription = booking.problemDescription.trim().let {
                        if (it.length >= 3) it else "Service request: ${booking.serviceName}"
                    },
                    locality = booking.locality,
                    preferredDate = booking.preferredDate,
                    preferredTime = booking.preferredTime,
                    budgetInr = booking.budgetInr,
                    estimatedTotalInr = booking.estimatedTotalInr,
                    status = booking.status,
                    urgentRequest = booking.urgentRequest,
                    simulationMode = booking.simulationMode,
                    customerReview = booking.customerReview,
                    customerRating = booking.customerRating
                ).toCreateMap(uid)
                docRef.set(payload).await()
            } else {
                val currentStatus = existing.getString("status")
                if (currentStatus == "COMPLETED" && !booking.customerReview.isNullOrBlank()) {
                    docRef.update(
                        mapOf(
                            "customerReview" to booking.customerReview.take(400),
                            "customerRating" to (booking.customerRating ?: 5).coerceIn(1, 5),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (currentStatus != "COMPLETED" && currentStatus != "CANCELLED") {
                    docRef.update(
                        mapOf(
                            "status" to booking.status,
                            "estimatedTotalInr" to booking.estimatedTotalInr,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
