package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RideEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DateSortOrder(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First")
}

enum class PriceFilterRange(val label: String) {
    ALL("All Prices"),
    UNDER_5("Under $5.00"),
    BETWEEN_5_15("$5.00 - $15.00"),
    OVER_15("Over $15.00")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideHistoryScreen(
    ridesList: List<RideEntity>,
    selectedCurrency: String = "USD",
    onRateRide: (String, Int, String) -> Unit
) {
    val context = LocalContext.current
    var selectedRideForRating by remember { mutableStateOf<RideEntity?>(null) }
    var ratingStars by remember { mutableStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    // Filter & Sort States
    var sortOrder by remember { mutableStateOf(DateSortOrder.NEWEST_FIRST) }
    var selectedVehicleFilter by remember { mutableStateOf("ALL") }
    var selectedPriceFilter by remember { mutableStateOf(PriceFilterRange.ALL) }
    var isFilterExpanded by remember { mutableStateOf(true) }

    val vehicleCategories = listOf(
        "ALL" to "All Types",
        "MOTORCYCLE" to "Motorcycle",
        "ECONOMY" to "Economy Car",
        "SUV" to "Premium SUV",
        "ELECTRIC" to "Electric EV",
        "LUXURY" to "Luxury"
    )

    // Currency Conversion
    val currencySymbol = if (selectedCurrency == "INR") "₹" else "$"
    val conversionRate = if (selectedCurrency == "INR") 83.0 else 1.0

    // Filtered & Sorted List Calculation
    val filteredRides = remember(ridesList, sortOrder, selectedVehicleFilter, selectedPriceFilter) {
        ridesList.filter { ride ->
            val matchesVehicle = when (selectedVehicleFilter) {
                "ALL" -> true
                "MOTORCYCLE" -> ride.vehicleType.contains("Moto", ignoreCase = true) || ride.vehicleType.contains("Motorcycle", ignoreCase = true)
                "ECONOMY" -> ride.vehicleType.contains("Economy", ignoreCase = true) || ride.vehicleType.contains("Sedan", ignoreCase = true)
                "SUV" -> ride.vehicleType.contains("SUV", ignoreCase = true) || ride.vehicleType.contains("Shuttle", ignoreCase = true)
                "ELECTRIC" -> ride.vehicleType.contains("Electric", ignoreCase = true) || ride.vehicleType.contains("EV", ignoreCase = true) || ride.vehicleType.contains("Tesla", ignoreCase = true)
                "LUXURY" -> ride.vehicleType.contains("Luxury", ignoreCase = true) || ride.vehicleType.contains("Executive", ignoreCase = true)
                else -> true
            }

            val matchesPrice = when (selectedPriceFilter) {
                PriceFilterRange.ALL -> true
                PriceFilterRange.UNDER_5 -> ride.finalFare < 5.0
                PriceFilterRange.BETWEEN_5_15 -> ride.finalFare in 5.0..15.0
                PriceFilterRange.OVER_15 -> ride.finalFare > 15.0
            }

            matchesVehicle && matchesPrice
        }.sortedWith { a, b ->
            when (sortOrder) {
                DateSortOrder.NEWEST_FIRST -> b.timestamp.compareTo(a.timestamp)
                DateSortOrder.OLDEST_FIRST -> a.timestamp.compareTo(b.timestamp)
            }
        }
    }

    val isFilterActive = selectedVehicleFilter != "ALL" || selectedPriceFilter != PriceFilterRange.ALL || sortOrder != DateSortOrder.NEWEST_FIRST

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_ride_history"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            Text(
                text = "Ride History & Receipts",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Past trips, carbon stats, and driver ratings",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Filtering & Sorting Control Panel Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                backgroundColor = DarkSurface,
                modifier = Modifier.testTag("ride_history_filter_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Header Bar for Filter Panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Filter & Sort Trips",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (isFilterActive) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(CyberCyan)
                                        .size(8.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isFilterActive) {
                                TextButton(
                                    onClick = {
                                        selectedVehicleFilter = "ALL"
                                        selectedPriceFilter = PriceFilterRange.ALL
                                        sortOrder = DateSortOrder.NEWEST_FIRST
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("btn_reset_filters")
                                ) {
                                    Text("Reset All", color = WarningAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            IconButton(
                                onClick = { isFilterExpanded = !isFilterExpanded },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFilterExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Toggle Filters",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isFilterExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = GlassBorder)

                            // 1. Date Sorting Row
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "📅 Sort by Date",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DateSortOrder.values().forEach { order ->
                                        val isSelected = sortOrder == order
                                        Button(
                                            onClick = { sortOrder = order },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSelected) CyberCyan else DarkSurfaceVariant
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isSelected) CyberCyan else GlassBorder
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .testTag("sort_date_${order.name}"),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (order == DateSortOrder.NEWEST_FIRST) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.Black else TextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = order.label,
                                                    color = if (isSelected) Color.Black else TextPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. Vehicle Type Filter Row
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "🏎️ Vehicle Type",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(vehicleCategories) { (key, label) ->
                                        val isSelected = selectedVehicleFilter == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSelected) CyberCyan.copy(alpha = 0.25f) else DarkSurfaceVariant)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) CyberCyan else GlassBorder,
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .clickable { selectedVehicleFilter = key }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("filter_vehicle_$key")
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (isSelected) CyberCyan else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Price Range Filter Row
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "💰 Price Range",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(PriceFilterRange.values()) { range ->
                                        val isSelected = selectedPriceFilter == range
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSelected) SuccessGreen.copy(alpha = 0.25f) else DarkSurfaceVariant)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) SuccessGreen else GlassBorder,
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .clickable { selectedPriceFilter = range }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("filter_price_${range.name}")
                                        ) {
                                            Text(
                                                text = range.label,
                                                color = if (isSelected) SuccessGreen else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Results Counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Showing ${filteredRides.size} of ${ridesList.size} trips",
                            color = TextMuted,
                            fontSize = 11.sp
                        )

                        Text(
                            text = if (sortOrder == DateSortOrder.NEWEST_FIRST) "Sorted: Latest Trips Top" else "Sorted: Oldest Trips Top",
                            color = CyberCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (filteredRides.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No Results",
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No trips match your selected filters.", color = TextMuted, fontSize = 14.sp)
                        TextButton(onClick = {
                            selectedVehicleFilter = "ALL"
                            selectedPriceFilter = PriceFilterRange.ALL
                            sortOrder = DateSortOrder.NEWEST_FIRST
                        }) {
                            Text("Clear Filters", color = CyberCyan, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            items(filteredRides) { ride ->
                val formattedDate = remember(ride.timestamp) {
                    SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(ride.timestamp))
                }
                val displayFare = ride.finalFare * conversionRate

                GlassCard(
                    modifier = Modifier.testTag("history_item_${ride.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(DarkSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            ride.vehicleType.contains("Moto", ignoreCase = true) -> Icons.Default.TwoWheeler
                                            ride.vehicleType.contains("SUV", ignoreCase = true) -> Icons.Default.AirportShuttle
                                            ride.vehicleType.contains("Electric", ignoreCase = true) || ride.vehicleType.contains("EV", ignoreCase = true) -> Icons.Default.ElectricCar
                                            else -> Icons.Default.DirectionsCar
                                        },
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = ride.vehicleType,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$formattedDate • ${ride.distanceKm} km",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$currencySymbol${String.format("%.2f", displayFare)}",
                                    color = CyberCyan,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Paid",
                                    color = SuccessGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider(color = GlassBorder)

                        // Pickup -> Destination
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ride.pickupAddress, color = TextPrimary, fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = NeonPink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ride.destinationAddress, color = TextPrimary, fontSize = 12.sp)
                        }

                        // Driver & Rating Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Driver: ${ride.driverName ?: "Nexa Driver"}",
                                color = TextMuted,
                                fontSize = 11.sp
                            )

                            if (ride.userRating != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Rated: ", color = TextMuted, fontSize = 11.sp)
                                    repeat(ride.userRating) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedRideForRating = ride },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("btn_rate_ride_${ride.id}")
                                ) {
                                    Text("Rate Driver", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Rate Driver Dialog
    if (selectedRideForRating != null) {
        val currentRide = selectedRideForRating!!
        AlertDialog(
            onDismissRequest = { selectedRideForRating = null },
            containerColor = DarkSurface,
            title = {
                Text("Rate Your Driver", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Driver: ${currentRide.driverName ?: "Nexa Driver"}", color = TextSecondary, fontSize = 13.sp)

                    // Star Selector
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = if (star <= ratingStars) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "$star Stars",
                                tint = WarningAmber,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { ratingStars = star }
                                    .padding(4.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        label = { Text("Leave Feedback") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRateRide(currentRide.id, ratingStars, feedbackText)
                        Toast.makeText(context, "Thank you for your rating!", Toast.LENGTH_SHORT).show()
                        selectedRideForRating = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan)
                ) {
                    Text("Submit Rating", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRideForRating = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

