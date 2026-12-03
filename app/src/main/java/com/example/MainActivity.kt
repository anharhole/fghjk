package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ai.AiAssistantRepository
import com.example.ai.configureAppCheck
import com.example.data.local.BookingEntity
import com.example.data.local.KeraLocalDatabase
import com.example.data.local.MarketplaceRepository
import com.example.data.location.LocationRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirebaseCloudRepository
import com.example.ui.screens.ProviderDashboardScreen
import com.example.model.ServiceCategoryGroup
import com.example.ui.navigation.AdminConsoleRoute
import com.example.ui.navigation.AiAssistantRoute
import com.example.ui.navigation.AllServicesRoute
import com.example.ui.navigation.BookingConfirmationRoute
import com.example.ui.navigation.BookingTrackingRoute
import com.example.ui.navigation.CocoPlannerRoute
import com.example.ui.navigation.CocoMemoryRoute
import com.example.ui.navigation.AdminCocoTestingRoute
import com.example.ui.navigation.CreateAccountRoute
import com.example.ui.navigation.CustomerProfileRoute
import com.example.ui.navigation.EmergencyServiceRoute
import com.example.ui.navigation.FavouriteWorkersRoute
import com.example.ui.navigation.HelpSupportRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LocalTalentHubRoute
import com.example.ui.navigation.LocationSelectionRoute
import com.example.ui.navigation.MapViewRoute
import com.example.ui.navigation.PriceComparisonRoute
import com.example.ui.navigation.SearchResultsRoute
import com.example.ui.navigation.ServiceCategoryRoute
import com.example.ui.navigation.ServiceRequestRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.SignInRoute
import com.example.ui.navigation.WorkerProfileRoute
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminCocoTestingScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AllServicesScreen
import com.example.ui.screens.BookingConfirmationScreen
import com.example.ui.screens.CocoPlannerScreen
import com.example.ui.screens.CocoMemoryScreen
import com.example.ui.screens.BookingTrackingScreen
import com.example.ui.screens.CustomerProfileScreen
import com.example.ui.screens.EmergencyServiceScreen
import com.example.ui.screens.FavouriteWorkersScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalTalentHubScreen
import com.example.ui.screens.LocationSelectionScreen
import com.example.ui.screens.MapViewScreen
import com.example.ui.screens.PriceComparisonScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.ServiceCategoryScreen
import com.example.ui.screens.ServiceRequestScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.screens.WorkerProfileScreen
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.KeraLocalTheme
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MorningMist
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AuthCloudViewModel
import com.example.viewmodel.BookingViewModel
import com.example.viewmodel.MarketplaceUiState
import com.example.viewmodel.MarketplaceViewModel

private class KeraViewModelFactory(private val appContext: android.content.Context) : ViewModelProvider.Factory {
    private val db by lazy { KeraLocalDatabase.getInstance(appContext) }
    private val marketplaceRepo by lazy { MarketplaceRepository(db) }
    private val prefsRepo by lazy { UserPreferencesRepository(appContext) }
    private val locationRepo by lazy { LocationRepository(appContext) }
    private val cloudRepo by lazy { FirebaseCloudRepository(appContext) }
    private val aiRepo by lazy { AiAssistantRepository() }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MarketplaceViewModel::class.java) ->
                MarketplaceViewModel(marketplaceRepo, prefsRepo, locationRepo) as T
            modelClass.isAssignableFrom(BookingViewModel::class.java) ->
                BookingViewModel(marketplaceRepo, cloudRepo) as T
            modelClass.isAssignableFrom(AiAssistantViewModel::class.java) ->
                AiAssistantViewModel(aiRepo) as T
            modelClass.isAssignableFrom(AuthCloudViewModel::class.java) ->
                AuthCloudViewModel(cloudRepo) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(marketplaceRepo) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

private data class TopLevelTab(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {

    private val viewModelFactory by lazy { KeraViewModelFactory(applicationContext) }
    private val marketplaceViewModel: MarketplaceViewModel by viewModels { viewModelFactory }
    private val bookingViewModel: BookingViewModel by viewModels { viewModelFactory }
    private val aiAssistantViewModel: AiAssistantViewModel by viewModels { viewModelFactory }
    private val authCloudViewModel: AuthCloudViewModel by viewModels { viewModelFactory }
    private val adminViewModel: AdminViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured on the very first line after super.onCreate()
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DeepOceanBlue.toArgb())
        )

        setContent {
            val accessibilityMode by marketplaceViewModel.accessibilityMode.collectAsStateWithLifecycle()
            KeraLocalTheme(accessibilityMode = accessibilityMode) {
                KeraLocalAppShell(
                    marketplaceViewModel = marketplaceViewModel,
                    bookingViewModel = bookingViewModel,
                    aiAssistantViewModel = aiAssistantViewModel,
                    authCloudViewModel = authCloudViewModel,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}

@Composable
private fun KeraLocalAppShell(
    marketplaceViewModel: MarketplaceViewModel,
    bookingViewModel: BookingViewModel,
    aiAssistantViewModel: AiAssistantViewModel,
    authCloudViewModel: AuthCloudViewModel,
    adminViewModel: AdminViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        authCloudViewModel.attemptSilentAutoSignIn(context)
    }

    val marketplaceState by marketplaceViewModel.uiState.collectAsStateWithLifecycle()
    val searchFilters by marketplaceViewModel.searchFilters.collectAsStateWithLifecycle()
    val gpsLoading by marketplaceViewModel.gpsLoading.collectAsStateWithLifecycle()
    val gpsMessage by marketplaceViewModel.gpsMessage.collectAsStateWithLifecycle()
    val notifications by marketplaceViewModel.notifications.collectAsStateWithLifecycle()
    val accessibilityMode by marketplaceViewModel.accessibilityMode.collectAsStateWithLifecycle()
    val notificationsEnabled by marketplaceViewModel.notificationsEnabled.collectAsStateWithLifecycle()

    val allBookings by bookingViewModel.allBookings.collectAsStateWithLifecycle()
    val trackingLookupState by bookingViewModel.trackingLookupState.collectAsStateWithLifecycle()
    val bookingActionMessage by bookingViewModel.actionMessage.collectAsStateWithLifecycle()

    val aiMessages by aiAssistantViewModel.messages.collectAsStateWithLifecycle()
    val aiStreamState by aiAssistantViewModel.streamState.collectAsStateWithLifecycle()

    val currentUser by authCloudViewModel.currentUser.collectAsStateWithLifecycle()
    val userProfileState by authCloudViewModel.userProfileState.collectAsStateWithLifecycle()
    val savedAddressesState by authCloudViewModel.savedAddressesState.collectAsStateWithLifecycle()
    val authLoading by authCloudViewModel.authLoading.collectAsStateWithLifecycle()
    val authMessage by authCloudViewModel.authMessage.collectAsStateWithLifecycle()

    val adminUnlocked by adminViewModel.isUnlocked.collectAsStateWithLifecycle()
    val adminHealthReport by adminViewModel.healthReport.collectAsStateWithLifecycle()
    val adminMessage by adminViewModel.adminMessage.collectAsStateWithLifecycle()

    val topTabs = listOf(
        TopLevelTab(HomeRoute, "Home", Icons.Default.Home, "nav_home"),
        TopLevelTab(AllServicesRoute, "Services", Icons.Default.Category, "nav_services"),
        TopLevelTab(MapViewRoute, "Map", Icons.Default.Map, "nav_map"),
        TopLevelTab(AiAssistantRoute, "AI Help", Icons.Default.AutoAwesome, "nav_ai"),
        TopLevelTab(CustomerProfileRoute, "Profile", Icons.Default.Person, "nav_profile")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelDestination = currentDestination?.let { dest ->
        dest.hasRoute(HomeRoute::class) ||
            dest.hasRoute(AllServicesRoute::class) ||
            dest.hasRoute(MapViewRoute::class) ||
            dest.hasRoute(AiAssistantRoute::class) ||
            dest.hasRoute(CustomerProfileRoute::class)
    } ?: true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (isTopLevelDestination && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepOceanBlue,
                                    selectedTextColor = DeepOceanBlue,
                                    indicatorColor = MorningMist
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (isTopLevelDestination && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                uiState = marketplaceState,
                                isGpsLoading = gpsLoading,
                                gpsMessage = gpsMessage,
                                notifications = notifications,
                                onRetry = marketplaceViewModel::retryLoad,
                                onRefreshGps = marketplaceViewModel::refreshGpsLocation,
                                onDismissGpsMessage = marketplaceViewModel::clearGpsMessage,
                                onMarkNotificationsRead = marketplaceViewModel::markAllNotificationsRead,
                                onOpenLocationSelect = { navController.navigate(LocationSelectionRoute) },
                                onOpenSearch = { q ->
                                    marketplaceViewModel.updateSearchQuery(q)
                                    navController.navigate(SearchResultsRoute(initialQuery = q))
                                },
                                onOpenAllServices = { navController.navigate(AllServicesRoute) },
                                onOpenCategory = { group -> navController.navigate(ServiceCategoryRoute(group.name)) },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id -> navController.navigate(ServiceRequestRoute(workerId = id)) },
                                onQuickServiceRequest = { navController.navigate(ServiceRequestRoute()) },
                                onOpenEmergency = { navController.navigate(EmergencyServiceRoute) },
                                onOpenLocalTalent = { navController.navigate(LocalTalentHubRoute) },
                                onOpenAiAssistant = { navController.navigate(AiAssistantRoute) },
                                onOpenMapView = { navController.navigate(MapViewRoute) },
                                onOpenComparison = { navController.navigate(PriceComparisonRoute) },
                                onOpenTracking = { navController.navigate(BookingTrackingRoute()) },
                                onOpenFavourites = { navController.navigate(FavouriteWorkersRoute) },
                                onOpenHelpSupport = { navController.navigate(HelpSupportRoute) },
                                onToggleFavourite = { item, currentlyFav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, currentlyFav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker,
                                onExpandRadius = marketplaceViewModel::setRadiusKm
                            )
                        }

                        composable<AllServicesRoute> {
                            AllServicesScreen(
                                onBack = { navController.popBackStack() },
                                onOpenCategory = { group -> navController.navigate(ServiceCategoryRoute(group.name)) },
                                onOpenSubcategorySearch = { group, sub ->
                                    marketplaceViewModel.setCategoryFilter(group, sub)
                                    navController.navigate(SearchResultsRoute(initialQuery = sub))
                                }
                            )
                        }

                        composable<ServiceCategoryRoute> { entry ->
                            val route = entry.toRoute<ServiceCategoryRoute>()
                            val group = ServiceCategoryGroup.entries.firstOrNull { it.name == route.groupName }
                                ?: ServiceCategoryGroup.HOME_SERVICES
                            ServiceCategoryScreen(
                                group = group,
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id, sub ->
                                    navController.navigate(ServiceRequestRoute(workerId = id, serviceName = sub))
                                },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker,
                                onExpandRadius = marketplaceViewModel::setRadiusKm
                            )
                        }

                        composable<SearchResultsRoute> { entry ->
                            val route = entry.toRoute<SearchResultsRoute>()
                            SearchResultsScreen(
                                initialQuery = route.initialQuery,
                                emergencyOnly = route.emergencyOnly,
                                uiState = marketplaceState,
                                filters = searchFilters,
                                onBack = { navController.popBackStack() },
                                onQueryChange = marketplaceViewModel::updateSearchQuery,
                                onSubmitSearch = marketplaceViewModel::submitSearch,
                                onUpdateFilters = marketplaceViewModel::updateFilters,
                                onClearFilters = marketplaceViewModel::clearSearchFilters,
                                onClearHistory = marketplaceViewModel::clearSearchHistory,
                                onExpandRadius = marketplaceViewModel::setRadiusKm,
                                onOpenLocationSelect = { navController.navigate(LocationSelectionRoute) },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id -> navController.navigate(ServiceRequestRoute(workerId = id)) },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker
                            )
                        }

                        composable<WorkerProfileRoute> { entry ->
                            val route = entry.toRoute<WorkerProfileRoute>()
                            WorkerProfileScreen(
                                workerId = route.workerId,
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onRecordViewed = marketplaceViewModel::recordWorkerViewed,
                                onToggleFavourite = marketplaceViewModel::toggleFavourite,
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker,
                                onRequestService = { worker ->
                                    navController.navigate(
                                        ServiceRequestRoute(
                                            workerId = worker.id,
                                            serviceName = worker.subcategories.firstOrNull()
                                        )
                                    )
                                },
                                onOpenComparison = { navController.navigate(PriceComparisonRoute) }
                            )
                        }

                        composable<LocationSelectionRoute> {
                            LocationSelectionScreen(
                                uiState = marketplaceState,
                                isGpsLoading = gpsLoading,
                                gpsMessage = gpsMessage,
                                onBack = { navController.popBackStack() },
                                onRefreshGps = marketplaceViewModel::refreshGpsLocation,
                                onSelectLocality = marketplaceViewModel::selectManualLocality,
                                onSelectRadius = marketplaceViewModel::setRadiusKm
                            )
                        }

                        composable<MapViewRoute> {
                            MapViewScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onSelectRadius = marketplaceViewModel::setRadiusKm,
                                onOpenLocationSelect = { navController.navigate(LocationSelectionRoute) },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id -> navController.navigate(ServiceRequestRoute(workerId = id)) },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker
                            )
                        }

                        composable<PriceComparisonRoute> {
                            PriceComparisonScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker,
                                onClearCompare = marketplaceViewModel::clearCompare,
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { primary, _ ->
                                    navController.navigate(
                                        ServiceRequestRoute(
                                            workerId = primary.id,
                                            serviceName = primary.subcategories.firstOrNull()
                                        )
                                    )
                                }
                            )
                        }

                        composable<ServiceRequestRoute> { entry ->
                            val route = entry.toRoute<ServiceRequestRoute>()
                            ServiceRequestScreen(
                                preselectedWorkerId = route.workerId,
                                preselectedServiceName = route.serviceName,
                                initialUrgent = route.urgent,
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onOpenLocationSelect = { navController.navigate(LocationSelectionRoute) },
                                onSubmitRequest = { svc, cat, primary, extras, desc, uri, loc, date, time, budget, urgent ->
                                    bookingViewModel.submitServiceRequest(
                                        serviceName = svc,
                                        categoryName = cat,
                                        primaryWorker = primary,
                                        additionalWorkers = extras,
                                        problemDescription = desc,
                                        attachmentUri = uri,
                                        customerLocation = loc,
                                        preferredDate = date,
                                        preferredTime = time,
                                        budgetInr = budget,
                                        urgentRequest = urgent,
                                        onBooked = { created ->
                                            if (notificationsEnabled) {
                                                marketplaceViewModel.addNotification(
                                                    title = "Booking Submitted: ${created.bookingRef}",
                                                    body = "PIN ${created.verificationCode} • ${created.serviceName} with ${created.workerName} (Demo)"
                                                )
                                            }
                                            navController.navigate(BookingConfirmationRoute(created.id)) {
                                                popUpTo(HomeRoute)
                                            }
                                        }
                                    )
                                }
                            )
                        }

                        composable<BookingConfirmationRoute> { entry ->
                            val route = entry.toRoute<BookingConfirmationRoute>()
                            BookingConfirmationScreen(
                                bookingId = route.bookingId,
                                bookings = allBookings,
                                onTrackBooking = { ref, pin ->
                                    navController.navigate(BookingTrackingRoute(ref, pin))
                                },
                                onGoHome = {
                                    navController.navigate(HomeRoute) {
                                        popUpTo(HomeRoute) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<BookingTrackingRoute> { entry ->
                            val route = entry.toRoute<BookingTrackingRoute>()
                            BookingTrackingScreen(
                                initialRef = route.bookingRef,
                                initialPin = route.verificationPin,
                                lookupState = trackingLookupState,
                                allBookings = allBookings,
                                actionMessage = bookingActionMessage,
                                onBack = { navController.popBackStack() },
                                onLookup = bookingViewModel::lookupGuestBooking,
                                onSelectBooking = bookingViewModel::selectBookingForTracking,
                                onSimulateNextStep = bookingViewModel::simulateNextStep,
                                onCancelBooking = bookingViewModel::cancelBooking,
                                onSubmitReview = bookingViewModel::submitReview
                            )
                        }

                        composable<AiAssistantRoute> {
                            val selectedMode by aiAssistantViewModel.selectedMode.collectAsStateWithLifecycle()
                            val selectedLanguage by aiAssistantViewModel.selectedLanguage.collectAsStateWithLifecycle()
                            val selectedImageBitmap by aiAssistantViewModel.selectedImageBitmap.collectAsStateWithLifecycle()
                            val isListening by aiAssistantViewModel.isListening.collectAsStateWithLifecycle()

                            AiAssistantScreen(
                                uiState = marketplaceState,
                                messages = aiMessages,
                                streamState = aiStreamState,
                                selectedMode = selectedMode,
                                selectedLanguage = selectedLanguage,
                                selectedImageBitmap = selectedImageBitmap,
                                isListening = isListening,
                                onBack = { navController.popBackStack() },
                                onSendMessage = { text ->
                                    val snap = (marketplaceState as? MarketplaceUiState.Success)?.data
                                    if (snap != null) {
                                        aiAssistantViewModel.sendMessage(
                                            userText = text,
                                            customerLocation = snap.customerLocation,
                                            radiusKm = snap.radiusKm,
                                            nearbyWorkers = snap.nearbyWorkers
                                        )
                                    }
                                },
                                onDismissError = aiAssistantViewModel::dismissError,
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onQuickRequest = { navController.navigate(ServiceRequestRoute()) },
                                onSelectMode = aiAssistantViewModel::setMode,
                                onSelectLanguage = aiAssistantViewModel::setLanguage,
                                onSelectImage = aiAssistantViewModel::setImageBitmap,
                                onToggleListening = aiAssistantViewModel::setListening,
                                onOpenPlanner = { navController.navigate(CocoPlannerRoute) },
                                onOpenMemory = { navController.navigate(CocoMemoryRoute) },
                                onOpenAdminTesting = { navController.navigate(AdminCocoTestingRoute) }
                            )
                        }

                        composable<CocoPlannerRoute> {
                            val reminders by aiAssistantViewModel.reminders.collectAsStateWithLifecycle()
                            CocoPlannerScreen(
                                reminders = reminders,
                                onBack = { navController.popBackStack() },
                                onAddReminder = aiAssistantViewModel::addReminder,
                                onToggleReminder = aiAssistantViewModel::toggleReminderCompletion,
                                onDeleteReminder = aiAssistantViewModel::deleteReminder
                            )
                        }

                        composable<CocoMemoryRoute> {
                            val userMemory by aiAssistantViewModel.userMemory.collectAsStateWithLifecycle()
                            CocoMemoryScreen(
                                userMemory = userMemory,
                                onBack = { navController.popBackStack() },
                                onUpdateMemory = aiAssistantViewModel::updateMemory,
                                onClearMemory = aiAssistantViewModel::clearMemory
                            )
                        }

                        composable<AdminCocoTestingRoute> {
                            val adminMetrics by aiAssistantViewModel.adminMetrics.collectAsStateWithLifecycle()
                            AdminCocoTestingScreen(
                                metrics = adminMetrics,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<LocalTalentHubRoute> {
                            LocalTalentHubScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id -> navController.navigate(ServiceRequestRoute(workerId = id)) },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker
                            )
                        }

                        composable<FavouriteWorkersRoute> {
                            FavouriteWorkersScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onExploreServices = { navController.navigate(AllServicesRoute) },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestWorker = { id -> navController.navigate(ServiceRequestRoute(workerId = id)) },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker
                            )
                        }

                        composable<CustomerProfileRoute> {
                            CustomerProfileScreen(
                                currentUser = currentUser,
                                userProfileState = userProfileState,
                                savedAddressesState = savedAddressesState,
                                marketplaceState = marketplaceState,
                                bookings = allBookings,
                                accessibilityMode = accessibilityMode,
                                authLoading = authLoading,
                                authMessage = authMessage,
                                onOpenSignIn = { navController.navigate(SignInRoute) },
                                onOpenCreateAccount = { navController.navigate(CreateAccountRoute) },
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onOpenFavourites = { navController.navigate(FavouriteWorkersRoute) },
                                onOpenTracking = { ref, pin -> navController.navigate(BookingTrackingRoute(ref, pin)) },
                                onOpenHelpSupport = { navController.navigate(HelpSupportRoute) },
                                onSignOut = { authCloudViewModel.signOut(context) },
                                onSaveProfile = authCloudViewModel::saveProfile,
                                onAddAddress = authCloudViewModel::addAddress,
                                onDeleteAddress = authCloudViewModel::deleteAddress,
                                onSyncLocalToCloud = {
                                    val favWorkers = (marketplaceState as? MarketplaceUiState.Success)?.data?.favouriteWorkers?.map { it.worker }.orEmpty()
                                    authCloudViewModel.syncLocalDataToCloud(favWorkers, allBookings)
                                },
                                onDismissAuthMessage = authCloudViewModel::clearAuthMessage
                            )
                        }

                        composable<SignInRoute> {
                            SignInScreen(
                                isCreateAccount = false,
                                authLoading = authLoading,
                                authMessage = authMessage,
                                onBack = { navController.popBackStack() },
                                onGoogleSignIn = {
                                    authCloudViewModel.signInWithGoogle(context) {
                                        navController.popBackStack()
                                    }
                                },
                                onContinueAsGuest = { navController.popBackStack() }
                            )
                        }

                        composable<CreateAccountRoute> {
                            SignInScreen(
                                isCreateAccount = true,
                                authLoading = authLoading,
                                authMessage = authMessage,
                                onBack = { navController.popBackStack() },
                                onGoogleSignIn = {
                                    authCloudViewModel.signInWithGoogle(context) {
                                        navController.popBackStack()
                                    }
                                },
                                onContinueAsGuest = { navController.popBackStack() }
                            )
                        }

                        composable<SettingsRoute> {
                            val currentRadius = (marketplaceState as? MarketplaceUiState.Success)?.data?.radiusKm ?: 15
                            SettingsScreen(
                                accessibilityMode = accessibilityMode,
                                notificationsEnabled = notificationsEnabled,
                                currentRadiusKm = currentRadius,
                                onBack = { navController.popBackStack() },
                                onToggleAccessibility = marketplaceViewModel::setAccessibilityMode,
                                onToggleNotifications = marketplaceViewModel::setNotificationsEnabled,
                                onChangeRadius = marketplaceViewModel::setRadiusKm,
                                onOpenLocationSimulator = { navController.navigate(LocationSelectionRoute) },
                                onOpenProviderDashboard = { navController.navigate(com.example.ui.navigation.ProviderDashboardRoute) },
                                onOpenAdminConsole = { navController.navigate(AdminConsoleRoute) }
                            )
                        }

                        composable<com.example.ui.navigation.ProviderDashboardRoute> {
                            ProviderDashboardScreen(
                                uiState = marketplaceState,
                                bookings = allBookings,
                                onBack = { navController.popBackStack() },
                                onUpdateWorkerProfile = marketplaceViewModel::upsertWorker,
                                onToggleLiveLocationSharing = { bk: BookingEntity, active: Boolean ->
                                    // Live location sharing toggle logic
                                },
                                onAcceptBooking = { bk: BookingEntity ->
                                    bookingViewModel.simulateNextStep(bk)
                                }
                            )
                        }

                        composable<HelpSupportRoute> {
                            HelpSupportScreen(
                                onBack = { navController.popBackStack() },
                                onOpenTracking = { navController.navigate(BookingTrackingRoute()) },
                                onOpenAiAssistant = { navController.navigate(AiAssistantRoute) }
                            )
                        }

                        composable<EmergencyServiceRoute> {
                            EmergencyServiceScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onOpenWorkerProfile = { id -> navController.navigate(WorkerProfileRoute(id)) },
                                onRequestUrgent = { workerId, serviceName ->
                                    navController.navigate(
                                        ServiceRequestRoute(
                                            workerId = workerId,
                                            serviceName = serviceName,
                                            urgent = true
                                        )
                                    )
                                },
                                onToggleFavourite = { item, fav ->
                                    marketplaceViewModel.toggleFavourite(item.worker, fav)
                                },
                                onToggleCompare = marketplaceViewModel::toggleCompareWorker
                            )
                        }

                        composable<AdminConsoleRoute> {
                            AdminDashboardScreen(
                                isUnlocked = adminUnlocked,
                                healthReport = adminHealthReport,
                                adminMessage = adminMessage,
                                marketplaceState = marketplaceState,
                                bookings = allBookings,
                                onBack = { navController.popBackStack() },
                                onUnlock = adminViewModel::unlockAdmin,
                                onLock = adminViewModel::lockAdmin,
                                onSaveWorker = adminViewModel::saveWorker,
                                onRemoveWorker = adminViewModel::removeWorker,
                                onResetSeed = adminViewModel::resetSeedDatabase,
                                onRefreshHealth = adminViewModel::refreshHealthReport,
                                onAdvanceBooking = bookingViewModel::simulateNextStep
                            )
                        }
                    }
                }
            }
        }
    }
}
