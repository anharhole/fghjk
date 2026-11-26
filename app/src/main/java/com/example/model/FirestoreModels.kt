package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String? = null,
    val defaultLocality: String = "Edappally",
    val defaultDistrict: String = "Ernakulam",
    val accessibilityMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        return mapOf(
            "userId" to uid,
            "displayName" to displayName.take(80).ifBlank { "Kera Customer" },
            "email" to email.take(120).ifBlank { "customer@keralocal.app" },
            "phone" to phone?.take(20)?.takeIf { it.isNotBlank() },
            "defaultLocality" to defaultLocality.take(80).ifBlank { "Edappally" },
            "defaultDistrict" to defaultDistrict.take(50).ifBlank { "Ernakulam" },
            "accessibilityMode" to accessibilityMode,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class SavedAddressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val addressLine: String = "",
    val locality: String = "",
    val district: String = "",
    val pinCode: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "label" to label.take(40).ifBlank { "Home" },
        "addressLine" to addressLine.take(200),
        "locality" to locality.take(80),
        "district" to district.take(50),
        "pinCode" to pinCode.take(10),
        "latitude" to latitude,
        "longitude" to longitude,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FavouriteWorkerDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workerId: String = "",
    val workerName: String = "",
    val category: String = "",
    val locality: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "workerId" to workerId.take(64),
        "workerName" to workerName.take(80),
        "category" to category.take(60),
        "locality" to locality.take(80),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudBookingDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingRef: String = "",
    val verificationCode: String = "",
    val serviceName: String = "",
    val categoryName: String = "",
    val workerId: String = "",
    val workerName: String = "",
    val problemDescription: String = "",
    val locality: String = "",
    val preferredDate: String = "",
    val preferredTime: String = "",
    val budgetInr: Int = 0,
    val estimatedTotalInr: Int = 0,
    val status: String = BookingStatus.REQUEST_SUBMITTED.name,
    val urgentRequest: Boolean = false,
    val simulationMode: Boolean = true,
    val customerReview: String? = null,
    val customerRating: Int? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStatus(): BookingStatus =
        BookingStatus.entries.firstOrNull { it.name == status } ?: BookingStatus.REQUEST_SUBMITTED

    fun toCreateMap(uid: String): Map<String, Any> {
        return mapOf(
            "userId" to uid,
            "bookingRef" to bookingRef.take(32),
            "verificationCode" to verificationCode.take(12),
            "serviceName" to serviceName.take(100),
            "categoryName" to categoryName.take(60),
            "workerId" to workerId.take(64),
            "workerName" to workerName.take(80),
            "problemDescription" to problemDescription.take(600),
            "locality" to locality.take(100),
            "preferredDate" to preferredDate.take(40),
            "preferredTime" to preferredTime.take(40),
            "budgetInr" to budgetInr.coerceIn(0, 1_000_000),
            "estimatedTotalInr" to estimatedTotalInr.coerceIn(0, 1_000_000),
            "status" to status,
            "urgentRequest" to urgentRequest,
            "simulationMode" to simulationMode,
            "customerReview" to customerReview?.take(400)?.takeIf { it.isNotBlank() },
            "customerRating" to customerRating?.coerceIn(1, 5),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
    }
}
