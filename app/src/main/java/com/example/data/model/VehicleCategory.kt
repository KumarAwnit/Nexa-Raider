package com.example.data.model

data class VehicleCategory(
    val id: String,
    val name: String,
    val description: String,
    val baseFareUsd: Double,
    val perKmRateUsd: Double,
    val capacitySeats: Int,
    val estimatedArrivalMins: Int,
    val iconType: CategoryIconType,
    val badgeTag: String? = null,
    val isHelmetIncluded: Boolean = false
)

enum class CategoryIconType {
    MOTORCYCLE,
    ECONOMY_CAR,
    PREMIUM_SUV,
    ELECTRIC_COMFORT,
    EXECUTIVE_LUXURY
}

object VehicleCategories {
    val DEFAULT_LIST = listOf(
        VehicleCategory(
            id = "motorcycle",
            name = "Motorcycle",
            description = "Fastest single-passenger rapid transit. Free helmet included.",
            baseFareUsd = 1.80,
            perKmRateUsd = 0.75,
            capacitySeats = 1,
            estimatedArrivalMins = 2,
            iconType = CategoryIconType.MOTORCYCLE,
            badgeTag = "FASTEST",
            isHelmetIncluded = true
        ),
        VehicleCategory(
            id = "economy_car",
            name = "Economy Car",
            description = "Affordable, comfortable 4-door sedan for everyday rides.",
            baseFareUsd = 3.50,
            perKmRateUsd = 1.40,
            capacitySeats = 4,
            estimatedArrivalMins = 4,
            iconType = CategoryIconType.ECONOMY_CAR,
            badgeTag = "POPULAR"
        ),
        VehicleCategory(
            id = "premium_suv",
            name = "Premium SUV",
            description = "Spacious, high-capacity luxury SUV for groups & luggage.",
            baseFareUsd = 7.50,
            perKmRateUsd = 2.80,
            capacitySeats = 6,
            estimatedArrivalMins = 5,
            iconType = CategoryIconType.PREMIUM_SUV,
            badgeTag = "SPACIOUS"
        ),
        VehicleCategory(
            id = "electric_comfort",
            name = "Electric Comfort",
            description = "Zero-emission Tesla / EV ride with whisper-quiet cabin.",
            baseFareUsd = 5.50,
            perKmRateUsd = 2.10,
            capacitySeats = 4,
            estimatedArrivalMins = 3,
            iconType = CategoryIconType.ELECTRIC_COMFORT,
            badgeTag = "ECO-FRIENDLY"
        )
    )
}
