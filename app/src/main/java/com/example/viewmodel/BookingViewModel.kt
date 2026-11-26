package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookingEntity
import com.example.data.local.MarketplaceRepository
import com.example.data.remote.FirebaseCloudRepository
import com.example.model.BookingStatus
import com.example.model.CustomerLocation
import com.example.model.WorkerProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TrackingLookupState {
    data object Idle : TrackingLookupState
    data class Found(val booking: BookingEntity) : TrackingLookupState
    data class NotFound(val message: String) : TrackingLookupState
}

class BookingViewModel(
    private val repository: MarketplaceRepository,
    private val cloudRepository: FirebaseCloudRepository
) : ViewModel() {

    val allBookings: StateFlow<List<BookingEntity>> = repository.observeAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _latestCreatedBooking = MutableStateFlow<BookingEntity?>(null)
    val latestCreatedBooking: StateFlow<BookingEntity?> = _latestCreatedBooking.asStateFlow()

    private val _trackingLookupState = MutableStateFlow<TrackingLookupState>(TrackingLookupState.Idle)
    val trackingLookupState: StateFlow<TrackingLookupState> = _trackingLookupState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun submitServiceRequest(
        serviceName: String,
        categoryName: String,
        primaryWorker: WorkerProfile,
        additionalWorkers: List<WorkerProfile>,
        problemDescription: String,
        attachmentUri: String?,
        customerLocation: CustomerLocation,
        preferredDate: String,
        preferredTime: String,
        budgetInr: Int,
        urgentRequest: Boolean,
        onBooked: (BookingEntity) -> Unit
    ) {
        viewModelScope.launch {
            val created = repository.createBooking(
                serviceName = serviceName,
                categoryName = categoryName,
                primaryWorker = primaryWorker,
                additionalWorkers = additionalWorkers,
                problemDescription = problemDescription,
                attachmentUri = attachmentUri,
                locality = customerLocation.locality,
                district = customerLocation.district,
                preferredDate = preferredDate,
                preferredTime = preferredTime,
                budgetInr = budgetInr,
                urgentRequest = urgentRequest
            )
            _latestCreatedBooking.value = created
            _trackingLookupState.value = TrackingLookupState.Found(created)

            if (Firebase.auth.currentUser != null) {
                cloudRepository.syncBookingToCloud(created)
            }
            onBooked(created)
        }
    }

    fun lookupGuestBooking(bookingRef: String, verificationCode: String) {
        viewModelScope.launch {
            if (bookingRef.isBlank() || verificationCode.isBlank()) {
                _trackingLookupState.value = TrackingLookupState.NotFound(
                    "Enter both your Booking Reference (e.g. KL-2026-1234) and 4-digit Verification PIN."
                )
                return@launch
            }
            val found = repository.findBookingByReference(bookingRef, verificationCode)
            _trackingLookupState.value = if (found != null) {
                TrackingLookupState.Found(found)
            } else {
                TrackingLookupState.NotFound(
                    "No booking matched that reference and 4-digit verification PIN."
                )
            }
        }
    }

    fun selectBookingForTracking(booking: BookingEntity) {
        _trackingLookupState.value = TrackingLookupState.Found(booking)
    }

    fun simulateNextStep(booking: BookingEntity) {
        val current = booking.parsedStatus()
        val next = when (current) {
            BookingStatus.REQUEST_SUBMITTED -> BookingStatus.PROVIDER_NOTIFIED
            BookingStatus.PROVIDER_NOTIFIED -> BookingStatus.PROVIDER_ACCEPTED
            BookingStatus.PROVIDER_ACCEPTED -> BookingStatus.QUOTATION_RECEIVED
            BookingStatus.QUOTATION_RECEIVED -> BookingStatus.CUSTOMER_APPROVED
            BookingStatus.CUSTOMER_APPROVED -> BookingStatus.BOOKING_CONFIRMED
            BookingStatus.BOOKING_CONFIRMED -> BookingStatus.IN_PROGRESS
            BookingStatus.IN_PROGRESS -> BookingStatus.COMPLETED
            BookingStatus.COMPLETED, BookingStatus.CANCELLED -> return
        }
        val approved = next.stepIndex >= BookingStatus.CUSTOMER_APPROVED.stepIndex
        viewModelScope.launch {
            repository.advanceBookingStatus(booking.id, next, approved)
            val updated = repository.getBookingById(booking.id)
            if (updated != null) {
                _trackingLookupState.value = TrackingLookupState.Found(updated)
                if (Firebase.auth.currentUser != null) {
                    cloudRepository.syncBookingToCloud(updated)
                }
            }
            _actionMessage.value = "Demo simulation advanced to: ${next.label}"
        }
    }

    fun cancelBooking(booking: BookingEntity) {
        if (booking.parsedStatus() == BookingStatus.COMPLETED) return
        viewModelScope.launch {
            repository.advanceBookingStatus(booking.id, BookingStatus.CANCELLED, false)
            val updated = repository.getBookingById(booking.id)
            if (updated != null) {
                _trackingLookupState.value = TrackingLookupState.Found(updated)
                if (Firebase.auth.currentUser != null) {
                    cloudRepository.syncBookingToCloud(updated)
                }
            }
            _actionMessage.value = "Booking ${booking.bookingRef} cancelled."
        }
    }

    fun submitReview(booking: BookingEntity, review: String, rating: Int) {
        viewModelScope.launch {
            repository.submitBookingReview(booking.id, review, rating)
            val updated = repository.getBookingById(booking.id)
            if (updated != null) {
                _trackingLookupState.value = TrackingLookupState.Found(updated)
                if (Firebase.auth.currentUser != null) {
                    cloudRepository.syncBookingToCloud(updated)
                }
            }
            _actionMessage.value = "Thank you! Your demo review was saved."
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
