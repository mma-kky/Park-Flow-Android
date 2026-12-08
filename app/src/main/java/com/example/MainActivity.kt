package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BottomNavTab
import com.example.ui.components.ParkFlowBottomBar
import com.example.ui.components.ParkFlowToastHost
import com.example.ui.screens.AddEditVehicleScreen
import com.example.ui.screens.BookingConfirmationScreen
import com.example.ui.screens.BookingExpiredScreen
import com.example.ui.screens.BookingSuccessScreen
import com.example.ui.screens.ChangePasswordScreen
import com.example.ui.screens.ChangeEmailScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyVehiclesScreen
import com.example.ui.screens.ParkingHistoryScreen
import com.example.ui.screens.ParkingLayoutScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SelectFloorScreen
import com.example.ui.screens.SelectVehicleScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TicketTabScreen
import com.example.ui.screens.TransactionDetailScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MainBackground
import com.example.ui.theme.ParkFlowTheme
import com.example.viewmodel.ParkFlowViewModel
import com.example.data.remote.SupabaseConfig
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.delay


object ParkFlowRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Bottom Nav Tabs
    const val HOME = "home"
    const val TICKET = "ticket"
    const val HISTORY = "history"
    const val PROFILE = "profile"

    // Focused Flows
    const val MY_VEHICLES = "my_vehicles"
    const val ADD_VEHICLE = "add_vehicle?next={next}"
    const val EDIT_VEHICLE = "edit_vehicle/{vehicleId}"
    const val SELECT_VEHICLE = "select_vehicle"
    const val SELECT_FLOOR = "select_floor"
    const val PARKING_LAYOUT = "parking_layout"
    const val BOOKING_CONFIRM = "booking_confirm"
    const val BOOKING_SUCCESS = "booking_success"
    const val BOOKING_EXPIRED = "booking_expired"
    const val TRANSACTION_DETAIL = "transaction_detail"
    const val EDIT_PROFILE = "edit_profile"
    const val CHANGE_EMAIL = "change_email"
    const val CHANGE_PASSWORD = "change_password"

    fun addVehicle(next: String = "none") = "add_vehicle?next=$next"
    fun editVehicle(vehicleId: String) = "edit_vehicle/$vehicleId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SupabaseConfig.client.handleDeeplinks(intent)
        enableEdgeToEdge()
        setContent {
            ParkFlowTheme {
                ParkFlowApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SupabaseConfig.client.handleDeeplinks(intent)
    }
}

@Composable
fun ParkFlowApp(
    viewModel: ParkFlowViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Auto-dismiss toast notifications
    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2400L)
            viewModel.clearToast()
        }
    }

    // Redirect to Booking Expired screen whenever an active reservation expires automatically or via simulation
    LaunchedEffect(uiState.recentlyExpiredBookingCode, uiState.activeBooking) {
        if (uiState.recentlyExpiredBookingCode != null &&
            uiState.activeBooking == null &&
            currentRoute == ParkFlowRoutes.TICKET
        ) {
            navController.navigate(ParkFlowRoutes.BOOKING_EXPIRED)
        }
    }

    val bottomNavRoutes = setOf(
        ParkFlowRoutes.HOME,
        ParkFlowRoutes.TICKET,
        ParkFlowRoutes.HISTORY,
        ParkFlowRoutes.PROFILE,
        ParkFlowRoutes.BOOKING_SUCCESS
    )
    LaunchedEffect(uiState.isAuthenticated, uiState.isAuthInitializing, currentRoute) {
        if (!uiState.isAuthInitializing && !uiState.isAuthenticated && currentRoute in bottomNavRoutes) {
            navController.navigate(ParkFlowRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val supabaseRefreshRoutes = setOf(
        ParkFlowRoutes.HOME,
        ParkFlowRoutes.TICKET,
        ParkFlowRoutes.HISTORY,
        ParkFlowRoutes.PROFILE,
        ParkFlowRoutes.MY_VEHICLES,
        ParkFlowRoutes.ADD_VEHICLE,
        ParkFlowRoutes.EDIT_VEHICLE,
        ParkFlowRoutes.SELECT_VEHICLE,
        ParkFlowRoutes.SELECT_FLOOR,
        ParkFlowRoutes.PARKING_LAYOUT,
        ParkFlowRoutes.BOOKING_CONFIRM,
        ParkFlowRoutes.EDIT_PROFILE,
        ParkFlowRoutes.CHANGE_EMAIL
    )
    LaunchedEffect(currentRoute, uiState.isAuthenticated, uiState.isAuthInitializing) {
        if (uiState.isAuthInitializing || !uiState.isAuthenticated || currentRoute !in supabaseRefreshRoutes) {
            return@LaunchedEffect
        }
        viewModel.refreshAllSupabaseData()
        if (currentRoute == ParkFlowRoutes.PARKING_LAYOUT) {
            while (true) {
                delay(30_000L)
                viewModel.refreshAllSupabaseData()
            }
        }
    }
    val showBottomBar = currentRoute in bottomNavRoutes

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MainBackground,
            bottomBar = {
                if (showBottomBar) {
                    ParkFlowBottomBar(
                        currentRoute = if (currentRoute == ParkFlowRoutes.BOOKING_SUCCESS) {
                            ParkFlowRoutes.HOME
                        } else {
                            currentRoute
                        },
                        hasActiveBooking = uiState.activeBooking != null,
                        onNavigate = { target ->
                            navController.navigate(target) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ParkFlowRoutes.SPLASH,
                enterTransition = { fadeIn(tween(200)) },
                exitTransition = { fadeOut(tween(180)) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding() * 0f)
            ) {
                composable(ParkFlowRoutes.SPLASH) {
                    SplashScreen(
                        isAuthenticated = uiState.isAuthenticated,
                        isInitializing = uiState.isAuthInitializing,
                        onFinished = { loggedIn ->
                            val next = if (loggedIn) ParkFlowRoutes.HOME else ParkFlowRoutes.WELCOME
                            navController.navigate(next) {
                                popUpTo(ParkFlowRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(ParkFlowRoutes.WELCOME) {
                    WelcomeScreen(
                        onGetStarted = { navController.navigate(ParkFlowRoutes.REGISTER) },
                        onNavigateToLogin = { navController.navigate(ParkFlowRoutes.LOGIN) }
                    )
                }

                composable(ParkFlowRoutes.LOGIN) {
                    LoginScreen(
                        onLoginAttempt = { user, pass -> viewModel.login(user, pass) },
                        onLoginSuccess = {
                            navController.navigate(ParkFlowRoutes.HOME) {
                                popUpTo(ParkFlowRoutes.WELCOME) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(ParkFlowRoutes.REGISTER) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(ParkFlowRoutes.REGISTER) {
                    RegisterScreen(
                        onRegisterAttempt = { email, fullName, username, phone, pass ->
                            viewModel.register(email, fullName, username, phone, pass)
                        },
                        onRegisterSuccess = {
                            navController.navigate(ParkFlowRoutes.HOME) {
                                popUpTo(ParkFlowRoutes.WELCOME) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = {
                            navController.navigate(ParkFlowRoutes.LOGIN) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // Bottom Tab 1: Home Dashboard
                composable(ParkFlowRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onBookParkingClick = {
                            val active = uiState.selectedVehicle
                            if (active == null || active.plateNumber.isBlank()) {
                                viewModel.showToast("Isi nomor plat mobil terlebih dahulu sebelum memesan.")
                                navController.navigate(ParkFlowRoutes.addVehicle("select_floor"))
                            } else {
                                navController.navigate(ParkFlowRoutes.SELECT_FLOOR)
                            }
                        },
                        onOpenTicketClick = {
                            navController.navigate(ParkFlowRoutes.TICKET) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onOpenActiveParkingClick = {
                            navController.navigate(ParkFlowRoutes.TICKET) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onChangeVehicleClick = {
                            if (uiState.vehicles.isEmpty()) {
                                navController.navigate(ParkFlowRoutes.addVehicle())
                            } else {
                                navController.navigate(ParkFlowRoutes.SELECT_VEHICLE)
                            }
                        },
                        onAddVehicleClick = {
                            navController.navigate(ParkFlowRoutes.addVehicle())
                        },
                        onFloorDirectClick = { floor ->
                            val active = uiState.selectedVehicle
                            if (active == null || active.plateNumber.isBlank()) {
                                viewModel.showToast("Isi nomor plat mobil terlebih dahulu sebelum memilih slot.")
                                navController.navigate(ParkFlowRoutes.addVehicle("layout_${floor.code}"))
                            } else {
                                viewModel.selectFloor(floor)
                                navController.navigate(ParkFlowRoutes.PARKING_LAYOUT)
                            }
                        },
                        onProfileAvatarClick = {
                            navController.navigate(BottomNavTab.PROFILE.route) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onRetryNetwork = { viewModel.refreshAllSupabaseData() }
                    )
                }

                // Bottom Tab 2: Digital Ticket / Active Parking
                composable(ParkFlowRoutes.TICKET) {
                    TicketTabScreen(
                        uiState = uiState,
                        onBookNow = {
                            val active = uiState.selectedVehicle
                            if (active == null || active.plateNumber.isBlank()) {
                                viewModel.showToast("Isi nomor plat mobil terlebih dahulu sebelum memesan.")
                                navController.navigate(ParkFlowRoutes.addVehicle("select_floor"))
                            } else {
                                navController.navigate(ParkFlowRoutes.SELECT_FLOOR)
                            }
                        },
                        onViewParkingLayout = {
                            uiState.activeBooking?.let { viewModel.selectFloor(it.floor) }
                            navController.navigate(ParkFlowRoutes.PARKING_LAYOUT)
                        },
                        onCopyBookingCode = { code ->
                            viewModel.showToast("Kode booking $code berhasil disalin.")
                        },
                        onCancelBooking = {
                            viewModel.cancelActiveBooking()
                        },
                        onRetry = { viewModel.refreshAllSupabaseData() }
                    )
                }

                // Bottom Tab 3: Parking History
                composable(ParkFlowRoutes.HISTORY) {
                    ParkingHistoryScreen(
                        transactions = uiState.filteredHistory,
                        selectedFilter = uiState.selectedHistoryFilter,
                        locationName = uiState.locationName,
                        isLoading = uiState.isLoadingSkeleton,
                        loadError = uiState.dataError,
                        onSelectFilter = { viewModel.setHistoryFilter(it) },
                        onOpenTransaction = { trx ->
                            viewModel.openTransactionDetail(trx)
                            navController.navigate(ParkFlowRoutes.TRANSACTION_DETAIL)
                        },
                        onBookParking = {
                            if (uiState.activeBooking != null) {
                                viewModel.showToast("Selesaikan atau batalkan tiket aktif sebelum memesan lagi.")
                            } else if (uiState.selectedVehicle == null || uiState.selectedVehicle?.plateNumber.isNullOrBlank()) {
                                viewModel.showToast("Isi nomor plat mobil terlebih dahulu sebelum memesan.")
                                navController.navigate(ParkFlowRoutes.addVehicle("select_floor"))
                            } else {
                                navController.navigate(ParkFlowRoutes.SELECT_FLOOR)
                            }
                        },
                        onRetry = { viewModel.refreshAllSupabaseData() }
                    )
                }

                // Bottom Tab 4: Profile
                composable(ParkFlowRoutes.PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onEditProfile = { navController.navigate(ParkFlowRoutes.EDIT_PROFILE) },
                        onChangeEmail = { navController.navigate(ParkFlowRoutes.CHANGE_EMAIL) },
                        onMyVehicles = { navController.navigate(ParkFlowRoutes.MY_VEHICLES) },
                        onChangePassword = { navController.navigate(ParkFlowRoutes.CHANGE_PASSWORD) },
                        onLogout = { viewModel.logout() }
                    )
                }

                // Screen 06: My Vehicles
                composable(ParkFlowRoutes.MY_VEHICLES) {
                    MyVehiclesScreen(
                        vehicles = uiState.vehicles,
                        selectedVehicleId = uiState.selectedVehicleId,
                        isLoading = uiState.isLoadingSkeleton,
                        loadError = uiState.dataError,
                        onBack = { navController.popBackStack() },
                        onSelectVehicle = { viewModel.selectVehicle(it) },
                        onAddVehicle = { navController.navigate(ParkFlowRoutes.addVehicle()) },
                        onEditVehicle = { id -> navController.navigate(ParkFlowRoutes.editVehicle(id)) },
                        onDeleteVehicle = { viewModel.deleteVehicle(it) },
                        onRetry = { viewModel.refreshAllSupabaseData() }
                    )
                }

                // Screen 07: Add Vehicle
                composable(
                    route = ParkFlowRoutes.ADD_VEHICLE,
                    arguments = listOf(
                        navArgument("next") {
                            type = NavType.StringType
                            defaultValue = "none"
                        }
                    )
                ) { entry ->
                    val nextTarget = entry.arguments?.getString("next") ?: "none"
                    AddEditVehicleScreen(
                        existingVehicle = null,
                        hourlyRates = uiState.catalog?.hourlyRates.orEmpty(),
                        requireBeforeBooking = nextTarget != "none",
                        onBack = { navController.popBackStack() },
                        onSaveVehicle = { type, plate, brand, model ->
                            val result = viewModel.addVehicle(type, plate, brand, model).map { true }
                            if (result.isSuccess) {
                                when (nextTarget) {
                                    "select_floor" -> {
                                        navController.navigate(ParkFlowRoutes.SELECT_FLOOR) {
                                            popUpTo(ParkFlowRoutes.HOME)
                                        }
                                    }
                                    "layout_B1" -> {
                                        viewModel.selectFloor(com.example.model.FloorId.B1)
                                        navController.navigate(ParkFlowRoutes.PARKING_LAYOUT) {
                                            popUpTo(ParkFlowRoutes.HOME)
                                        }
                                    }
                                    "layout_B2" -> {
                                        viewModel.selectFloor(com.example.model.FloorId.B2)
                                        navController.navigate(ParkFlowRoutes.PARKING_LAYOUT) {
                                            popUpTo(ParkFlowRoutes.HOME)
                                        }
                                    }
                                    else -> navController.popBackStack()
                                }
                            }
                            result
                        }
                    )
                }

                // Screen 07 (Edit variant)
                composable(
                    route = ParkFlowRoutes.EDIT_VEHICLE,
                    arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
                ) { entry ->
                    val vehicleId = entry.arguments?.getString("vehicleId").orEmpty()
                    val existing = uiState.vehicles.firstOrNull { it.id == vehicleId }
                    AddEditVehicleScreen(
                        existingVehicle = existing,
                        hourlyRates = uiState.catalog?.hourlyRates.orEmpty(),
                        onBack = { navController.popBackStack() },
                        onSaveVehicle = { type, plate, brand, model ->
                            val result = if (existing != null) {
                                viewModel.updateVehicle(existing.id, type, plate, brand, model)
                            } else {
                                viewModel.addVehicle(type, plate, brand, model).map { true }
                            }
                            if (result.isSuccess) navController.popBackStack()
                            result
                        }
                    )
                }

                // Screen 08: Select Vehicle
                composable(ParkFlowRoutes.SELECT_VEHICLE) {
                    SelectVehicleScreen(
                        vehicles = uiState.vehicles,
                        selectedVehicleId = uiState.selectedVehicleId,
                        isLoading = uiState.isLoadingSkeleton,
                        loadError = uiState.dataError,
                        onBack = { navController.popBackStack() },
                        onSelectVehicle = { viewModel.selectVehicle(it) },
                        onAddVehicle = { navController.navigate(ParkFlowRoutes.addVehicle()) },
                        onContinue = { navController.navigate(ParkFlowRoutes.SELECT_FLOOR) },
                        onRetry = { viewModel.refreshAllSupabaseData() }
                    )
                }

                // Screen 09: Select Floor
                composable(ParkFlowRoutes.SELECT_FLOOR) {
                    SelectFloorScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectFloor = { viewModel.selectFloor(it) },
                        onContinueToLayout = { navController.navigate(ParkFlowRoutes.PARKING_LAYOUT) }
                    )
                }

                // Screen 10: Interactive 2D Parking Layout
                composable(ParkFlowRoutes.PARKING_LAYOUT) {
                    ParkingLayoutScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSwitchFloor = { viewModel.switchLayoutFloor(it) },
                        onSelectSlot = { viewModel.selectSlot(it) },
                        onProceedToConfirm = { navController.navigate(ParkFlowRoutes.BOOKING_CONFIRM) }
                    )
                }

                // Screen 11: Booking Confirmation
                composable(ParkFlowRoutes.BOOKING_CONFIRM) {
                    BookingConfirmationScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onChangeSlot = { navController.popBackStack() },
                        onSelectPaymentMethod = { method -> viewModel.setPaymentMethod(method) },
                        onConfirmBooking = { viewModel.confirmBooking() },
                        onBookingConfirmed = {
                            navController.navigate(ParkFlowRoutes.BOOKING_SUCCESS) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = false }
                            }
                        },
                        onSlotConflictReturn = {
                            navController.popBackStack()
                        }
                    )
                }

                // Screen 12: Booking Success
                composable(ParkFlowRoutes.BOOKING_SUCCESS) {
                    BookingSuccessScreen(
                        booking = uiState.activeBooking,
                        onViewTicket = {
                            navController.navigate(ParkFlowRoutes.TICKET) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = false }
                                launchSingleTop = true
                            }
                        },
                        onBackToHome = {
                            val returnedToHome = navController.popBackStack(ParkFlowRoutes.HOME, inclusive = false)
                            if (!returnedToHome) {
                                navController.navigate(ParkFlowRoutes.HOME) {
                                    popUpTo(ParkFlowRoutes.BOOKING_SUCCESS) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                // Screen 16: Booking Expired
                composable(ParkFlowRoutes.BOOKING_EXPIRED) {
                    BookingExpiredScreen(
                        expiredBookingCode = uiState.recentlyExpiredBookingCode,
                        expiredSlotId = uiState.recentlyExpiredSlotId,
                        onBookAgain = {
                            navController.navigate(ParkFlowRoutes.SELECT_FLOOR) {
                                popUpTo(ParkFlowRoutes.HOME) { saveState = false }
                            }
                        },
                        onBackHome = {
                            navController.navigate(ParkFlowRoutes.HOME) {
                                popUpTo(ParkFlowRoutes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                // Screen 18: Transaction Detail
                composable(ParkFlowRoutes.TRANSACTION_DETAIL) {
                    TransactionDetailScreen(
                        transaction = uiState.selectedTransaction,
                        onBack = { navController.popBackStack() },
                        onBackToHome = {
                            navController.navigate(ParkFlowRoutes.HOME) {
                                popUpTo(ParkFlowRoutes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                // Screen 20: Edit Profile
                composable(ParkFlowRoutes.EDIT_PROFILE) {
                    EditProfileScreen(
                        user = uiState.user,
                        onBack = { navController.popBackStack() },
                        onSave = { fullName, phone ->
                            val result = viewModel.updateProfile(fullName, phone).map { true }
                            if (result.isSuccess) navController.popBackStack()
                            result
                        }
                    )
                }

                // Screen 21: Change Password
                composable(ParkFlowRoutes.CHANGE_EMAIL) {
                    ChangeEmailScreen(
                        currentEmail = uiState.user.email,
                        onBack = { navController.popBackStack() },
                        onSave = { email -> viewModel.updateEmail(email) }
                    )
                }

                composable(ParkFlowRoutes.CHANGE_PASSWORD) {
                    ChangePasswordScreen(
                        onBack = { navController.popBackStack() },
                        onChangePassword = { newPass -> viewModel.changePassword(newPass) },
                        onSuccessDone = { navController.popBackStack() }
                    )
                }

            }
        }

        ParkFlowToastHost(
            message = uiState.toastMessage,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
