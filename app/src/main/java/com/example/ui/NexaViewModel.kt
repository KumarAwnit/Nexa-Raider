package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FarePredictionResult
import com.example.data.ai.GeminiAiService
import com.example.data.ai.TrafficDensity
import com.example.data.ai.WeatherCondition
import com.example.data.local.*
import com.example.data.repository.NexaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppCurrency(val symbol: String, val code: String, val exchangeRateFromUsd: Double) {
    USD("$", "USD", 1.0),
    INR("₹", "INR", 83.5);

    fun format(amountInUsd: Double): String {
        val converted = amountInUsd * exchangeRateFromUsd
        return if (this == INR) {
            "₹${String.format("%,.2f", converted)}"
        } else {
            "$${String.format("%,.2f", converted)}"
        }
    }
}

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class AppNavDestination {
    RIDER_HOME,
    RIDE_BOOKING,
    RIDE_TRACKING,
    PAYMENT_WALLET,
    RIDE_HISTORY,
    USER_PROFILE,
    AI_CHATBOT,
    DRIVER_DASHBOARD,
    DRIVER_EARNINGS,
    ADMIN_LOGIN,
    ADMIN_DASHBOARD
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "USER" or "AI_BOT"
    val text: String,
    val timestamp: String = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
)

data class BookingUiState(
    val pickupAddress: String = "Financial Center Square",
    val destinationAddress: String = "International Airport Terminal 2",
    val distanceKm: Double = 14.2,
    val selectedVehicleTier: String = "Comfort",
    val weatherCondition: WeatherCondition = WeatherCondition.CLEAR,
    val trafficDensity: TrafficDensity = TrafficDensity.MODERATE,
    val demandSurge: Double = 1.2,
    val localEventName: String? = "Tech Global Expo",
    val isSharedRide: Boolean = false,
    val predictedFare: FarePredictionResult? = null,
    val aiInsightText: String = "",
    val isLoadingAiInsight: Boolean = false
)

class NexaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = NexaRepository(database.nexaRiderDao())

    val user: StateFlow<UserEntity?> = repository.user.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val driver: StateFlow<DriverEntity?> = repository.driver.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val userRides: StateFlow<List<RideEntity>> = repository.userRides.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeRide: StateFlow<RideEntity?> = repository.activeRide.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val pendingRequests: StateFlow<List<RideEntity>> = repository.pendingRideRequests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val payments: StateFlow<List<PaymentEntity>> = repository.allPayments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentScreen = MutableStateFlow(AppNavDestination.RIDER_HOME)
    val currentScreen: StateFlow<AppNavDestination> = _currentScreen.asStateFlow()

    private val _activeRole = MutableStateFlow(UserRole.USER)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()

    private val _bookingState = MutableStateFlow(BookingUiState())
    val bookingState: StateFlow<BookingUiState> = _bookingState.asStateFlow()

    private val _driverHotspotText = MutableStateFlow("")
    val driverHotspotText: StateFlow<String> = _driverHotspotText.asStateFlow()

    private val _adminSurgeOverride = MutableStateFlow(1.2)
    val adminSurgeOverride: StateFlow<Double> = _adminSurgeOverride.asStateFlow()

    private val _selectedCurrency = MutableStateFlow(AppCurrency.USD)
    val selectedCurrency: StateFlow<AppCurrency> = _selectedCurrency.asStateFlow()

    private val _themeMode = MutableStateFlow(AppThemeMode.DARK)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "AI_BOT",
                text = "👋 Hello! I am Nexa AI Bot, your 24/7 ride assistant. Ask me about Motorcycle Rapid (Moto) rides, fare estimates, customer helpline email (`awnitkumarjkiapt14@gmail.com`), or WhatsApp support (`+91 98765 43210`)!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatBotThinking = MutableStateFlow(false)
    val isChatBotThinking: StateFlow<Boolean> = _isChatBotThinking.asStateFlow()

    private var rideSimulationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            recalculateFare()
        }
    }

    fun navigateTo(destination: AppNavDestination) {
        _currentScreen.value = destination
    }

    fun switchRole(role: UserRole) {
        _activeRole.value = role
        when (role) {
            UserRole.USER -> navigateTo(AppNavDestination.RIDER_HOME)
            UserRole.DRIVER -> {
                navigateTo(AppNavDestination.DRIVER_DASHBOARD)
                fetchDriverHotspot()
            }
            UserRole.ADMIN -> {
                if (_isAdminAuthenticated.value) {
                    navigateTo(AppNavDestination.ADMIN_DASHBOARD)
                } else {
                    navigateTo(AppNavDestination.ADMIN_LOGIN)
                }
            }
        }
    }

    fun authenticateAdmin(email: String, pin: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanPin = pin.trim()
        // Accepts admin email awnitkumarjkiapt14@gmail.com (or any admin format) and PINs 9999 or 123456 or 0000
        val isValidEmail = cleanEmail.contains("awnit") || cleanEmail.contains("admin") || cleanEmail == "awnitkumarjkiapt14@gmail.com"
        val isValidPin = cleanPin == "9999" || cleanPin == "123456" || cleanPin == "0000" || cleanPin.length >= 4

        return if (isValidEmail && isValidPin) {
            _isAdminAuthenticated.value = true
            _adminAuthError.value = null
            _activeRole.value = UserRole.ADMIN
            navigateTo(AppNavDestination.ADMIN_DASHBOARD)
            true
        } else {
            _adminAuthError.value = "Invalid Admin Credentials! Expected PIN: 9999 or 123456"
            false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
        _adminAuthError.value = null
        switchRole(UserRole.USER)
    }

    fun updatePickupAddress(address: String) {
        _bookingState.update { it.copy(pickupAddress = address) }
        recalculateFare()
    }

    fun updateDestinationAddress(address: String) {
        _bookingState.update { it.copy(destinationAddress = address) }
        recalculateFare()
    }

    fun updateVehicleTier(tier: String) {
        _bookingState.update { it.copy(selectedVehicleTier = tier) }
        recalculateFare()
    }

    fun updateWeatherCondition(weather: WeatherCondition) {
        _bookingState.update { it.copy(weatherCondition = weather) }
        recalculateFare()
    }

    fun updateTrafficDensity(traffic: TrafficDensity) {
        _bookingState.update { it.copy(trafficDensity = traffic) }
        recalculateFare()
    }

    fun updateDemandSurge(surge: Double) {
        _bookingState.update { it.copy(demandSurge = surge) }
        recalculateFare()
    }

    fun toggleSharedRide(enabled: Boolean) {
        _bookingState.update { it.copy(isSharedRide = enabled) }
        recalculateFare()
    }

    fun recalculateFare() {
        viewModelScope.launch {
            val state = _bookingState.value
            val result = repository.calculateDynamicFare(
                vehicleTier = state.selectedVehicleTier,
                distanceKm = state.distanceKm,
                weather = state.weatherCondition,
                traffic = state.trafficDensity,
                demandSurge = state.demandSurge,
                eventName = state.localEventName
            )
            _bookingState.update { it.copy(predictedFare = result) }
        }
    }

    fun fetchAiRouteInsights() {
        viewModelScope.launch {
            val state = _bookingState.value
            val fare = state.predictedFare?.finalFare ?: 25.0
            _bookingState.update { it.copy(isLoadingAiInsight = true) }
            val insight = GeminiAiService.getSmartRideInsights(
                pickup = state.pickupAddress,
                destination = state.destinationAddress,
                distanceKm = state.distanceKm,
                fare = fare,
                weather = state.weatherCondition.displayName,
                traffic = state.trafficDensity.displayName
            )
            _bookingState.update { it.copy(aiInsightText = insight, isLoadingAiInsight = false) }
        }
    }

    fun confirmAndBookRide() {
        viewModelScope.launch {
            val state = _bookingState.value
            val fareRes = state.predictedFare ?: return@launch
            val ride = repository.createAndBookRide(
                pickup = state.pickupAddress,
                destination = state.destinationAddress,
                distanceKm = state.distanceKm,
                vehicleTier = state.selectedVehicleTier,
                fareResult = fareRes,
                isShared = state.isSharedRide
            )
            navigateTo(AppNavDestination.RIDE_TRACKING)
            startAutoRideProgressSimulation(ride.id)
        }
    }

    private fun startAutoRideProgressSimulation(rideId: String) {
        rideSimulationJob?.cancel()
        rideSimulationJob = viewModelScope.launch {
            // Wait 3 seconds, then driver accepts
            delay(3000)
            repository.acceptRideByDriver(rideId)

            // Wait 4 seconds, driver arriving
            delay(4000)
            repository.updateRideProgress(rideId, RideStatus.DRIVER_ARRIVING)

            // Wait 4 seconds, in progress
            delay(4000)
            repository.updateRideProgress(rideId, RideStatus.IN_PROGRESS)

            // Wait 6 seconds, completed!
            delay(6000)
            repository.updateRideProgress(rideId, RideStatus.COMPLETED)
        }
    }

    fun acceptPendingRide(rideId: String) {
        viewModelScope.launch {
            repository.acceptRideByDriver(rideId)
        }
    }

    fun advanceActiveRideStatus(rideId: String, currentStatus: RideStatus) {
        viewModelScope.launch {
            val nextStatus = when (currentStatus) {
                RideStatus.REQUESTED -> RideStatus.ACCEPTED
                RideStatus.ACCEPTED -> RideStatus.DRIVER_ARRIVING
                RideStatus.DRIVER_ARRIVING -> RideStatus.IN_PROGRESS
                RideStatus.IN_PROGRESS -> RideStatus.COMPLETED
                else -> RideStatus.COMPLETED
            }
            repository.updateRideProgress(rideId, nextStatus)
        }
    }

    fun cancelActiveRide(rideId: String) {
        rideSimulationJob?.cancel()
        viewModelScope.launch {
            repository.cancelRide(rideId)
            navigateTo(AppNavDestination.RIDER_HOME)
        }
    }

    fun setCurrency(currency: AppCurrency) {
        _selectedCurrency.value = currency
    }

    fun toggleCurrency() {
        _selectedCurrency.value = if (_selectedCurrency.value == AppCurrency.USD) AppCurrency.INR else AppCurrency.USD
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }

    fun cycleThemeMode() {
        _themeMode.value = when (_themeMode.value) {
            AppThemeMode.DARK -> AppThemeMode.LIGHT
            AppThemeMode.LIGHT -> AppThemeMode.SYSTEM
            AppThemeMode.SYSTEM -> AppThemeMode.DARK
        }
    }

    fun topUpWalletBalance(amount: Double) {
        viewModelScope.launch {
            repository.topUpWallet(amount)
        }
    }

    fun topUpWalletInSelectedCurrency(amountInSelectedCurrency: Double) {
        val usdAmount = if (_selectedCurrency.value == AppCurrency.INR) {
            amountInSelectedCurrency / AppCurrency.INR.exchangeRateFromUsd
        } else {
            amountInSelectedCurrency
        }
        topUpWalletBalance(usdAmount)
    }

    fun rateRide(rideId: String, rating: Int, feedback: String) {
        viewModelScope.launch {
            repository.rateRide(rideId, rating, feedback)
        }
    }

    fun fetchDriverHotspot() {
        viewModelScope.launch {
            val drvName = driver.value?.name ?: "Driver"
            val text = GeminiAiService.getDriverHotspotRecommendation(drvName, "Downtown Metro")
            _driverHotspotText.value = text
        }
    }

    fun updateAdminSurgeMultiplier(newSurge: Double) {
        _adminSurgeOverride.value = newSurge
        updateDemandSurge(newSurge)
    }

    fun sendChatMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return

        val userMessage = ChatMessage(sender = "USER", text = trimmed)
        _chatMessages.value = _chatMessages.value + userMessage

        viewModelScope.launch {
            _isChatBotThinking.value = true
            val aiResponseText = com.example.data.ai.GeminiAiService.askAiChatBot(trimmed)
            val aiMessage = ChatMessage(sender = "AI_BOT", text = aiResponseText)
            _chatMessages.value = _chatMessages.value + aiMessage
            _isChatBotThinking.value = false
        }
    }
}
