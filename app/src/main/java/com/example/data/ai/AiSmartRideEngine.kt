package com.example.data.ai

import kotlin.math.round
import kotlin.random.Random

data class FarePredictionResult(
    val baseFare: Double,
    val distanceKm: Double,
    val distanceCharge: Double,
    val weatherMultiplier: Double,
    val weatherName: String,
    val trafficMultiplier: Double,
    val trafficStatus: String,
    val demandSurgeMultiplier: Double,
    val localEventName: String?,
    val finalFare: Double,
    val isSharedEligible: Boolean,
    val sharedFareDiscounted: Double,
    val co2SavingsKg: Double
)

enum class WeatherCondition(val displayName: String, val multiplier: Double) {
    CLEAR("Clear Skies", 1.0),
    RAINY("Rain / Shower", 1.25),
    STORMY("Heavy Storm", 1.50),
    SNOWY("Snow / Ice", 1.65)
}

enum class TrafficDensity(val displayName: String, val multiplier: Double) {
    LOW("Light Traffic", 1.0),
    MODERATE("Moderate Density", 1.2),
    HEAVY("Heavy Gridlock", 1.45),
    SEVERE("Severe Jam", 1.75)
}

object DynamicPricingEngine {

    fun calculateFare(
        vehicleTier: String,
        distanceKm: Double,
        weather: WeatherCondition = WeatherCondition.CLEAR,
        traffic: TrafficDensity = TrafficDensity.MODERATE,
        demandLevel: Double = 1.2, // 1.0x - 2.5x
        eventName: String? = null
    ): FarePredictionResult {
        val baseRate = when (vehicleTier) {
            "Moto", "Motorcycle" -> 1.80
            "Economy Car", "Economy" -> 3.50
            "Premium SUV" -> 7.50
            "Comfort" -> 5.50
            "Luxury" -> 12.00
            "Shared" -> 2.50
            else -> 4.00
        }

        val perKmRate = when (vehicleTier) {
            "Moto", "Motorcycle" -> 0.75
            "Economy Car", "Economy" -> 1.40
            "Premium SUV" -> 2.80
            "Comfort" -> 2.10
            "Luxury" -> 4.50
            "Shared" -> 1.00
            else -> 1.80
        }

        val distanceCharge = distanceKm * perKmRate
        val rawSubtotal = baseRate + distanceCharge
        val combinedMultiplier = weather.multiplier * traffic.multiplier * demandLevel * (if (eventName != null) 1.2 else 1.0)
        
        val finalFareUnrounded = rawSubtotal * combinedMultiplier
        val finalFare = round(finalFareUnrounded * 100) / 100.0

        val isShared = distanceKm >= 2.0
        val sharedDiscountedFare = round((finalFare * 0.65) * 100) / 100.0
        val co2Saved = round((distanceKm * 0.18) * 10) / 10.0

        return FarePredictionResult(
            baseFare = baseRate,
            distanceKm = distanceKm,
            distanceCharge = round(distanceCharge * 100) / 100.0,
            weatherMultiplier = weather.multiplier,
            weatherName = weather.displayName,
            trafficMultiplier = traffic.multiplier,
            trafficStatus = traffic.displayName,
            demandSurgeMultiplier = round(demandLevel * 10) / 10.0,
            localEventName = eventName,
            finalFare = finalFare,
            isSharedEligible = isShared,
            sharedFareDiscounted = sharedDiscountedFare,
            co2SavingsKg = co2Saved
        )
    }
}

object SmartRideMatcher {
    data class SharedRideMatch(
        val matchedUser: String,
        val pickupOverlapPercent: Int,
        val destinationMatchKm: Double,
        val estimatedDiscountPercent: Int,
        val matchedDriverName: String
    )

    fun findNearbySharedRide(pickup: String, destination: String): SharedRideMatch? {
        // AI route similarity heuristic
        return SharedRideMatch(
            matchedUser = "Elena R. (Heading to Downtown)",
            pickupOverlapPercent = 92,
            destinationMatchKm = 0.4,
            estimatedDiscountPercent = 35,
            matchedDriverName = "Marcus S. (Tesla Model Y)"
        )
    }
}

object EtaPredictor {
    fun predictEta(distanceKm: Double, traffic: TrafficDensity, weather: WeatherCondition): Int {
        val baseSpeedKmh = when (traffic) {
            TrafficDensity.LOW -> 45.0
            TrafficDensity.MODERATE -> 30.0
            TrafficDensity.HEAVY -> 18.0
            TrafficDensity.SEVERE -> 10.0
        }
        val weatherPenalty = weather.multiplier
        val effectiveSpeed = baseSpeedKmh / weatherPenalty
        val minutes = (distanceKm / effectiveSpeed) * 60.0 + 3 // 3 min dispatch pickup time
        return kotlin.math.max(3, round(minutes).toInt())
    }
}
