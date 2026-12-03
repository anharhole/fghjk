package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object AllServicesRoute
@Serializable data class ServiceCategoryRoute(val groupName: String)
@Serializable data class SearchResultsRoute(val initialQuery: String = "", val emergencyOnly: Boolean = false)
@Serializable data class WorkerProfileRoute(val workerId: String)
@Serializable data object LocationSelectionRoute
@Serializable data object MapViewRoute
@Serializable data object PriceComparisonRoute
@Serializable data class ServiceRequestRoute(
    val workerId: String? = null,
    val serviceName: String? = null,
    val urgent: Boolean = false
)
@Serializable data class BookingConfirmationRoute(val bookingId: String)
@Serializable data class BookingTrackingRoute(val bookingRef: String = "", val verificationPin: String = "")
@Serializable data object AiAssistantRoute
@Serializable data object LocalTalentHubRoute
@Serializable data object FavouriteWorkersRoute
@Serializable data object CustomerProfileRoute
@Serializable data object SignInRoute
@Serializable data object CreateAccountRoute
@Serializable data object SettingsRoute
@Serializable data object HelpSupportRoute
@Serializable data object EmergencyServiceRoute
@Serializable data object AdminConsoleRoute
@Serializable data object ProviderDashboardRoute
@Serializable data object CocoPlannerRoute
@Serializable data object CocoMemoryRoute
@Serializable data object AdminCocoTestingRoute
