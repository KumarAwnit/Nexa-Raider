package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DriverStatus {
    ONLINE,
    OFFLINE,
    ON_TRIP
}

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey val id: String = "drv_001",
    val name: String = "Marcus Sterling",
    val email: String = "marcus.s@nexarider.ai",
    val phone: String = "+1 (555) 432-8765",
    val vehicleType: String = "Comfort Electric (Tesla Model Y)",
    val licensePlate: String = "NX-8820",
    val rating: Double = 4.96,
    val totalTrips: Int = 1420,
    val totalEarnings: Double = 3840.50,
    val status: DriverStatus = DriverStatus.ONLINE,
    val currentLat: Double = 37.7749,
    val currentLng: Double = -122.4194,
    val acceptanceRatePercent: Int = 98,
    val completionRatePercent: Int = 99
)
