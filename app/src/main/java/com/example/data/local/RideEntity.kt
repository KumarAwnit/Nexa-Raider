package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RideStatus {
    REQUESTED,
    ACCEPTED,
    DRIVER_ARRIVING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey val id: String,
    val userId: String = "usr_default_001",
    val driverId: String? = null,
    val driverName: String? = null,
    val driverPhone: String? = null,
    val driverRating: Double? = null,
    val vehicleType: String = "Comfort",
    val vehiclePlate: String? = null,
    val pickupAddress: String,
    val destinationAddress: String,
    val distanceKm: Double,
    val baseFare: Double,
    val surgeMultiplier: Double = 1.0,
    val weatherCondition: String = "Clear",
    val trafficCongestion: String = "Normal",
    val finalFare: Double,
    val status: RideStatus = RideStatus.REQUESTED,
    val etaMinutes: Int = 8,
    val isSharedRide: Boolean = false,
    val sharedMatchSavings: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val userRating: Int? = null,
    val userFeedback: String? = null
)
