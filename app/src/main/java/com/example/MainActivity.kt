package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.*
import com.example.ui.components.BottomNavBar
import com.example.ui.components.TopBar
import com.example.ui.screens.*
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.NexaRiderTheme

import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {

    private val viewModel: NexaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val systemInDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemInDark
            }

            NexaRiderTheme(darkTheme = isDark) {
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val currentRole by viewModel.activeRole.collectAsStateWithLifecycle()
                val userState by viewModel.user.collectAsStateWithLifecycle()
                val driverState by viewModel.driver.collectAsStateWithLifecycle()
                val activeRideState by viewModel.activeRide.collectAsStateWithLifecycle()
                val userRidesState by viewModel.userRides.collectAsStateWithLifecycle()
                val pendingRequestsState by viewModel.pendingRequests.collectAsStateWithLifecycle()
                val paymentsState by viewModel.payments.collectAsStateWithLifecycle()
                val bookingUiState by viewModel.bookingState.collectAsStateWithLifecycle()
                val driverHotspotText by viewModel.driverHotspotText.collectAsStateWithLifecycle()
                val adminSurgeOverride by viewModel.adminSurgeOverride.collectAsStateWithLifecycle()
                val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
                val adminAuthError by viewModel.adminAuthError.collectAsStateWithLifecycle()
                val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
                val isChatBotThinking by viewModel.isChatBotThinking.collectAsStateWithLifecycle()

                Scaffold(
                    topBar = {
                        TopBar(
                            currentRole = currentRole,
                            walletBalance = userState?.walletBalance ?: 250.00,
                            selectedCurrency = selectedCurrency,
                            themeMode = themeMode,
                            onRoleSelected = { viewModel.switchRole(it) },
                            onWalletClicked = { viewModel.navigateTo(AppNavDestination.PAYMENT_WALLET) },
                            onToggleCurrency = { viewModel.toggleCurrency() },
                            onCycleThemeMode = { viewModel.cycleThemeMode() }
                        )
                    },
                    bottomBar = {
                        BottomNavBar(
                            currentRole = currentRole,
                            currentScreen = currentScreen,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkBackground)
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                            when (screen) {
                                AppNavDestination.RIDER_HOME -> HomeScreen(
                                    user = userState,
                                    activeRide = activeRideState,
                                    bookingState = bookingUiState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onSelectVehicleTier = { viewModel.updateVehicleTier(it) },
                                    onPickupChanged = { viewModel.updatePickupAddress(it) },
                                    onDestinationChanged = { viewModel.updateDestinationAddress(it) }
                                )

                                AppNavDestination.RIDE_BOOKING -> RideBookingScreen(
                                    bookingState = bookingUiState,
                                    selectedCurrency = selectedCurrency.code,
                                    onPickupChanged = { viewModel.updatePickupAddress(it) },
                                    onDestinationChanged = { viewModel.updateDestinationAddress(it) },
                                    onSelectVehicleTier = { viewModel.updateVehicleTier(it) },
                                    onWeatherChanged = { viewModel.updateWeatherCondition(it) },
                                    onTrafficChanged = { viewModel.updateTrafficDensity(it) },
                                    onDemandSurgeChanged = { viewModel.updateDemandSurge(it) },
                                    onToggleSharedRide = { viewModel.toggleSharedRide(it) },
                                    onRequestAiInsights = { viewModel.fetchAiRouteInsights() },
                                    onConfirmBooking = { viewModel.confirmAndBookRide() }
                                )

                                AppNavDestination.RIDE_TRACKING -> RideTrackingScreen(
                                    activeRide = activeRideState,
                                    selectedCurrency = selectedCurrency.code,
                                    onCancelRide = { viewModel.cancelActiveRide(it) },
                                    onRateRide = { rideId, rating, feedback ->
                                        viewModel.rateRide(rideId, rating, feedback)
                                    }
                                )

                                AppNavDestination.PAYMENT_WALLET -> PaymentWalletScreen(
                                    walletBalance = userState?.walletBalance ?: 250.00,
                                    paymentsList = paymentsState,
                                    selectedCurrency = selectedCurrency,
                                    onCurrencySelected = { viewModel.setCurrency(it) },
                                    onTopUpWallet = { viewModel.topUpWalletBalance(it) },
                                    onTopUpInSelectedCurrency = { viewModel.topUpWalletInSelectedCurrency(it) }
                                )

                                AppNavDestination.RIDE_HISTORY -> RideHistoryScreen(
                                    ridesList = userRidesState,
                                    selectedCurrency = selectedCurrency.code,
                                    onRateRide = { rideId, rating, feedback ->
                                        viewModel.rateRide(rideId, rating, feedback)
                                    }
                                )

                                AppNavDestination.USER_PROFILE -> UserProfileScreen(
                                    user = userState,
                                    themeMode = themeMode,
                                    onThemeModeSelected = { viewModel.setThemeMode(it) }
                                )

                                AppNavDestination.AI_CHATBOT -> AiChatBotScreen(
                                    messages = chatMessages,
                                    isThinking = isChatBotThinking,
                                    onSendMessage = { viewModel.sendChatMessage(it) }
                                )

                                AppNavDestination.DRIVER_DASHBOARD -> DriverDashboardScreen(
                                    driver = driverState,
                                    pendingRequests = pendingRequestsState,
                                    activeRide = activeRideState,
                                    driverHotspotText = driverHotspotText,
                                    onAcceptRide = { viewModel.acceptPendingRide(it) },
                                    onAdvanceRideStatus = { rideId, currentStatus ->
                                        viewModel.advanceActiveRideStatus(rideId, currentStatus)
                                    }
                                )

                                AppNavDestination.DRIVER_EARNINGS -> DriverEarningsScreen(
                                    driver = driverState
                                )

                                AppNavDestination.ADMIN_LOGIN -> AdminLoginScreen(
                                    errorMessage = adminAuthError,
                                    onAuthenticate = { email, pin -> viewModel.authenticateAdmin(email, pin) },
                                    onCancel = { viewModel.switchRole(com.example.data.local.UserRole.USER) }
                                )

                                AppNavDestination.ADMIN_DASHBOARD -> AdminDashboardScreen(
                                    currentSurge = adminSurgeOverride,
                                    onSurgeMultiplierChanged = { viewModel.updateAdminSurgeMultiplier(it) },
                                    onLogoutAdmin = { viewModel.logoutAdmin() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
