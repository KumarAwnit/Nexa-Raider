package com.example.data.repository

import com.example.data.ai.DynamicPricingEngine
import com.example.data.ai.EtaPredictor
import com.example.data.ai.FarePredictionResult
import com.example.data.ai.SmartRideMatcher
import com.example.data.ai.TrafficDensity
import com.example.data.ai.WeatherCondition
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NexaRepository(private val dao: NexaRiderDao) {

    val user: Flow<UserEntity?> = dao.getUser()
    val driver: Flow<DriverEntity?> = dao.getDriver()
    val allRides: Flow<List<RideEntity>> = dao.getAllRides()
    val userRides: Flow<List<RideEntity>> = dao.getUserRides()
    val activeRide: Flow<RideEntity?> = dao.getActiveRide()
    val pendingRideRequests: Flow<List<RideEntity>> = dao.getPendingRideRequests()
    val allPayments: Flow<List<PaymentEntity>> = dao.getAllPayments()

    suspend fun seedInitialDataIfEmpty() {
        // Initialize default user if needed
        val defaultUser = UserEntity()
        dao.insertUser(defaultUser)

        // Initialize default driver
        val defaultDriver = DriverEntity()
        dao.insertDriver(defaultDriver)

        // Seed some past completed rides for history demo
        val pastRide1 = RideEntity(
            id = "ride_past_001",
            userId = defaultUser.id,
            driverId = defaultDriver.id,
            driverName = defaultDriver.name,
            driverPhone = defaultDriver.phone,
            driverRating = 4.98,
            vehicleType = "Comfort Electric",
            vehiclePlate = defaultDriver.licensePlate,
            pickupAddress = "Financial Center Square",
            destinationAddress = "International Airport Terminal 2",
            distanceKm = 18.5,
            baseFare = 5.50,
            surgeMultiplier = 1.3,
            finalFare = 42.80,
            status = RideStatus.COMPLETED,
            etaMinutes = 0,
            timestamp = System.currentTimeMillis() - 86400000 * 2,
            userRating = 5,
            userFeedback = "Super smooth Tesla ride logged by Admin Awnit Sharma!"
        )

        val pastRide2 = RideEntity(
            id = "ride_past_002",
            userId = defaultUser.id,
            driverId = "drv_002",
            driverName = "Sophia Chen",
            driverPhone = "+1 (555) 881-2233",
            driverRating = 4.92,
            vehicleType = "Luxury Autonomous",
            vehiclePlate = "AI-900",
            pickupAddress = "Metropolitan Museum",
            destinationAddress = "Skyline Heights Hotel",
            distanceKm = 8.2,
            baseFare = 12.00,
            surgeMultiplier = 1.0,
            finalFare = 38.50,
            status = RideStatus.COMPLETED,
            etaMinutes = 0,
            timestamp = System.currentTimeMillis() - 86400000 * 5,
            userRating = 5,
            userFeedback = "Futuristic luxury ride, highly recommended."
        )

        dao.insertRide(pastRide1)
        dao.insertRide(pastRide2)

        // Seed initial wallet payment
        val initialPayment = PaymentEntity(
            id = "pay_001",
            rideId = pastRide1.id,
            amount = 42.80,
            paymentMethod = "Nexa Wallet",
            type = "RIDE_PAYMENT",
            status = "COMPLETED",
            timestamp = System.currentTimeMillis() - 86400000 * 2
        )
        dao.insertPayment(initialPayment)
    }

    suspend fun calculateDynamicFare(
        vehicleTier: String,
        distanceKm: Double,
        weather: WeatherCondition,
        traffic: TrafficDensity,
        demandSurge: Double,
        eventName: String?
    ): FarePredictionResult {
        return DynamicPricingEngine.calculateFare(
            vehicleTier = vehicleTier,
            distanceKm = distanceKm,
            weather = weather,
            traffic = traffic,
            demandLevel = demandSurge,
            eventName = eventName
        )
    }

    suspend fun createAndBookRide(
        pickup: String,
        destination: String,
        distanceKm: Double,
        vehicleTier: String,
        fareResult: FarePredictionResult,
        isShared: Boolean
    ): RideEntity {
        val rideId = "ride_" + UUID.randomUUID().toString().take(8)
        val etaMinutes = EtaPredictor.predictEta(distanceKm, TrafficDensity.MODERATE, WeatherCondition.CLEAR)

        val ride = RideEntity(
            id = rideId,
            userId = "usr_default_001",
            vehicleType = vehicleTier,
            pickupAddress = pickup,
            destinationAddress = destination,
            distanceKm = distanceKm,
            baseFare = fareResult.baseFare,
            surgeMultiplier = fareResult.demandSurgeMultiplier,
            weatherCondition = fareResult.weatherName,
            trafficCongestion = fareResult.trafficStatus,
            finalFare = if (isShared) fareResult.sharedFareDiscounted else fareResult.finalFare,
            status = RideStatus.REQUESTED,
            etaMinutes = etaMinutes,
            isSharedRide = isShared,
            sharedMatchSavings = if (isShared) fareResult.finalFare - fareResult.sharedFareDiscounted else 0.0,
            timestamp = System.currentTimeMillis()
        )

        dao.insertRide(ride)
        return ride
    }

    suspend fun acceptRideByDriver(rideId: String, driverId: String = "drv_001") {
        val ride = dao.getRideById(rideId) ?: return
        val updatedRide = ride.copy(
            driverId = driverId,
            driverName = "Marcus Sterling",
            driverPhone = "+1 (555) 432-8765",
            driverRating = 4.96,
            vehiclePlate = "NX-8820",
            status = RideStatus.ACCEPTED
        )
        dao.insertRide(updatedRide)
        dao.updateDriverStatus(driverId, DriverStatus.ON_TRIP)
    }

    suspend fun updateRideProgress(rideId: String, newStatus: RideStatus) {
        dao.updateRideStatus(rideId, newStatus)
        if (newStatus == RideStatus.COMPLETED) {
            val ride = dao.getRideById(rideId)
            if (ride != null) {
                // Deduct wallet for rider
                dao.deductWallet(userId = ride.userId, amount = ride.finalFare)
                // Add earnings for driver
                if (ride.driverId != null) {
                    dao.addDriverEarnings(ride.driverId, ride.finalFare * 0.85) // 85% driver payout
                    dao.updateDriverStatus(ride.driverId, DriverStatus.ONLINE)
                }
                // Record payment
                dao.insertPayment(
                    PaymentEntity(
                        id = "pay_" + UUID.randomUUID().toString().take(8),
                        rideId = rideId,
                        amount = ride.finalFare,
                        paymentMethod = "Nexa Wallet",
                        type = "RIDE_PAYMENT",
                        status = "COMPLETED"
                    )
                )
            }
        }
    }

    suspend fun cancelRide(rideId: String) {
        dao.updateRideStatus(rideId, RideStatus.CANCELLED)
    }

    suspend fun topUpWallet(amount: Double) {
        dao.topUpWallet("usr_default_001", amount)
        dao.insertPayment(
            PaymentEntity(
                id = "pay_topup_" + UUID.randomUUID().toString().take(8),
                amount = amount,
                paymentMethod = "Credit Card (•••• 8892)",
                type = "WALLET_TOPUP",
                status = "COMPLETED"
            )
        )
    }

    suspend fun rateRide(rideId: String, rating: Int, feedback: String) {
        dao.rateRide(rideId, rating, feedback)
    }
}
