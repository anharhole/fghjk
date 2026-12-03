package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AvailabilityStatus
import com.example.model.BookingStatus
import com.example.model.KeralaDistrict
import com.example.model.PricingMethod
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val profession: String,
    val categoryGroup: String,
    val subcategoriesDelimited: String,
    val specialisationsDelimited: String,
    val description: String,
    val experienceYears: Int,
    val locality: String,
    val district: String,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val startingPriceInr: Int,
    val pricingMethod: String,
    val labourChargesInr: Int,
    val materialChargesInr: Int,
    val transportChargesInr: Int,
    val additionalChargesInr: Int,
    val availability: String,
    val sampleRating: Double,
    val sampleReviewCount: Int,
    val sampleReviewsDelimited: String,
    val servicesOfferedDelimited: String,
    val estimatedDuration: String,
    val avatarSeed: Int,
    val photoUri: String?,
    val demoBadgesDelimited: String,
    val isLocalTalentFeatured: Boolean,
    val isEmergencyEligible: Boolean,
    val isDemoProfile: Boolean
) {
    fun toDomain(): WorkerProfile {
        return WorkerProfile(
            id = id,
            name = name,
            profession = profession,
            categoryGroup = ServiceCategoryGroup.entries.firstOrNull { it.name == categoryGroup }
                ?: ServiceCategoryGroup.HOME_SERVICES,
            subcategories = subcategoriesDelimited.split("|").filter { it.isNotBlank() },
            specialisations = specialisationsDelimited.split("|").filter { it.isNotBlank() },
            description = description,
            experienceYears = experienceYears,
            locality = locality,
            district = KeralaDistrict.entries.firstOrNull { it.name == district }
                ?: KeralaDistrict.ERNAKULAM,
            pinCode = pinCode,
            latitude = latitude,
            longitude = longitude,
            startingPriceInr = startingPriceInr,
            pricingMethod = PricingMethod.entries.firstOrNull { it.name == pricingMethod }
                ?: PricingMethod.INSPECTION_CHARGE,
            labourChargesInr = labourChargesInr,
            materialChargesInr = materialChargesInr,
            transportChargesInr = transportChargesInr,
            additionalChargesInr = additionalChargesInr,
            availability = AvailabilityStatus.entries.firstOrNull { it.name == availability }
                ?: AvailabilityStatus.AVAILABLE_TODAY,
            sampleRating = sampleRating,
            sampleReviewCount = sampleReviewCount,
            sampleReviews = sampleReviewsDelimited.split("||").filter { it.isNotBlank() },
            servicesOffered = servicesOfferedDelimited.split("|").filter { it.isNotBlank() },
            estimatedDuration = estimatedDuration,
            avatarSeed = avatarSeed,
            photoUri = photoUri,
            demoBadges = demoBadgesDelimited.split("|").filter { it.isNotBlank() },
            isLocalTalentFeatured = isLocalTalentFeatured,
            isEmergencyEligible = isEmergencyEligible,
            isDemoProfile = isDemoProfile
        )
    }

    companion object {
        fun fromDomain(w: WorkerProfile): WorkerEntity = WorkerEntity(
            id = w.id,
            name = w.name,
            profession = w.profession,
            categoryGroup = w.categoryGroup.name,
            subcategoriesDelimited = w.subcategories.joinToString("|"),
            specialisationsDelimited = w.specialisations.joinToString("|"),
            description = w.description,
            experienceYears = w.experienceYears,
            locality = w.locality,
            district = w.district.name,
            pinCode = w.pinCode,
            latitude = w.latitude,
            longitude = w.longitude,
            startingPriceInr = w.startingPriceInr,
            pricingMethod = w.pricingMethod.name,
            labourChargesInr = w.labourChargesInr,
            materialChargesInr = w.materialChargesInr,
            transportChargesInr = w.transportChargesInr,
            additionalChargesInr = w.additionalChargesInr,
            availability = w.availability.name,
            sampleRating = w.sampleRating,
            sampleReviewCount = w.sampleReviewCount,
            sampleReviewsDelimited = w.sampleReviews.joinToString("||"),
            servicesOfferedDelimited = w.servicesOffered.joinToString("|"),
            estimatedDuration = w.estimatedDuration,
            avatarSeed = w.avatarSeed,
            photoUri = w.photoUri,
            demoBadgesDelimited = w.demoBadges.joinToString("|"),
            isLocalTalentFeatured = w.isLocalTalentFeatured,
            isEmergencyEligible = w.isEmergencyEligible,
            isDemoProfile = w.isDemoProfile
        )
    }
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val bookingRef: String,
    val verificationCode: String,
    val serviceName: String,
    val categoryName: String,
    val workerId: String,
    val workerName: String,
    val additionalWorkerIds: String,
    val problemDescription: String,
    val attachmentUri: String?,
    val locality: String,
    val district: String,
    val preferredDate: String,
    val preferredTime: String,
    val budgetInr: Int,
    val startingPriceInr: Int,
    val labourChargesInr: Int,
    val materialChargesInr: Int,
    val transportChargesInr: Int,
    val estimatedTotalInr: Int,
    val status: String,
    val urgentRequest: Boolean,
    val simulationMode: Boolean,
    val customerApprovedQuotation: Boolean,
    val customerReview: String?,
    val customerRating: Int?,
    val isLiveLocationShared: Boolean = false,
    val providerLatitude: Double = 10.0261,
    val providerLongitude: Double = 76.3125,
    val lastLocationUpdateMillis: Long = 0L,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun parsedStatus(): BookingStatus =
        BookingStatus.entries.firstOrNull { it.name == status } ?: BookingStatus.REQUEST_SUBMITTED
}

@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val workerId: String,
    val addedAtMillis: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAtMillis: Long,
    val resultCount: Int
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val workerId: String,
    val serviceName: String,
    val viewedAtMillis: Long
)

@Entity(tableName = "knowledge_articles")
data class KnowledgeArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val content: String,
    val source: String,
    val verified: Boolean,
    val lastUpdatedMillis: Long,
    val version: Int
)

