package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.TrafficDensity
import com.example.data.ai.WeatherCondition
import com.example.ui.BookingUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.VehicleCategorySelector
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideBookingScreen(
    bookingState: BookingUiState,
    selectedCurrency: String = "USD",
    onPickupChanged: (String) -> Unit,
    onDestinationChanged: (String) -> Unit,
    onSelectVehicleTier: (String) -> Unit,
    onWeatherChanged: (WeatherCondition) -> Unit,
    onTrafficChanged: (TrafficDensity) -> Unit,
    onDemandSurgeChanged: (Double) -> Unit,
    onToggleSharedRide: (Boolean) -> Unit,
    onRequestAiInsights: () -> Unit,
    onConfirmBooking: () -> Unit
) {
    val fareResult = bookingState.predictedFare

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_ride_booking"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Book Your NexaRide",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "AI Dynamic Engine • Live Telemetry & Traffic Stream",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "AI V4.2",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }


        // Pickup & Destination Input Card
        item {
            GlassCard(modifier = Modifier.testTag("route_input_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Pickup Input
                    OutlinedTextField(
                        value = bookingState.pickupAddress,
                        onValueChange = { onPickupChanged(it) },
                        label = { Text("Pickup Location") },
                        leadingIcon = {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = SuccessGreen)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = CyberCyan
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_pickup")
                    )

                    // Destination Input
                    OutlinedTextField(
                        value = bookingState.destinationAddress,
                        onValueChange = { onDestinationChanged(it) },
                        label = { Text("Destination") },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = NeonPink)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = CyberCyan
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_destination")
                    )
                }
            }
        }

        // Vehicle Tier Selection Card (including Motorcycle, Economy Car, Premium SUV & EV)
        item {
            VehicleCategorySelector(
                selectedCategoryName = bookingState.selectedVehicleTier,
                selectedCurrency = selectedCurrency,
                onCategorySelected = { category ->
                    onSelectVehicleTier(category.name)
                }
            )
        }

        // AI Environmental Inputs Control (Weather & Traffic Factors)
        item {
            GlassCard(modifier = Modifier.testTag("ai_environment_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Dynamic Price Factors",
                            color = CyberCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(Icons.Default.Memory, contentDescription = null, tint = CyberCyan)
                    }

                    // Weather Condition Selector
                    Column {
                        Text("Weather Factor", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WeatherCondition.values().forEach { weather ->
                                val selected = bookingState.weatherCondition == weather
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) CyberCyan else DarkSurfaceVariant)
                                        .clickable { onWeatherChanged(weather) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = weather.displayName.split(" ").first(),
                                        color = if (selected) Color.Black else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Traffic Density Selector
                    Column {
                        Text("Traffic Density Factor", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TrafficDensity.values().forEach { traffic ->
                                val selected = bookingState.trafficDensity == traffic
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) CyberCyan else DarkSurfaceVariant)
                                        .clickable { onTrafficChanged(traffic) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = traffic.displayName.split(" ").first(),
                                        color = if (selected) Color.Black else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Smart Shared Ride Switch
        item {
            GlassCard(
                borderColor = if (bookingState.isSharedRide) SuccessGreen else GlassBorder,
                modifier = Modifier.testTag("shared_ride_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SuccessGreen)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Smart Shared Ride",
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save 35%",
                                color = SuccessGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Auto-match with nearby riders along route. Save carbon offset.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = bookingState.isSharedRide,
                        onCheckedChange = { onToggleSharedRide(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = SuccessGreen),
                        modifier = Modifier.testTag("switch_shared_ride")
                    )
                }
            }
        }

        // Dynamic Fare Breakdown Card
        item {
            GlassCard(modifier = Modifier.testTag("fare_breakdown_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "AI Fare Breakdown",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Divider(color = GlassBorder)

                    FareDetailRow("Base Fare", "$${fareResult?.baseFare ?: 5.50}")
                    FareDetailRow("Distance Charge (${fareResult?.distanceKm ?: 14.2} km)", "$${fareResult?.distanceCharge ?: 18.20}")
                    FareDetailRow("Weather Adjustment (${fareResult?.weatherName ?: "Clear"})", "${fareResult?.weatherMultiplier ?: 1.0}x")
                    FareDetailRow("Traffic Multiplier (${fareResult?.trafficStatus ?: "Normal"})", "${fareResult?.trafficMultiplier ?: 1.2}x")
                    FareDetailRow("Demand Surge Multiplier", "${fareResult?.demandSurgeMultiplier ?: 1.2}x")

                    if (bookingState.isSharedRide && fareResult != null) {
                        FareDetailRow("Smart Shared Ride Savings", "-$${String.format("%.2f", fareResult.finalFare - fareResult.sharedFareDiscounted)}", isDiscount = true)
                    }

                    Divider(color = GlassBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Fare",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$${String.format("%.2f", if (bookingState.isSharedRide) (fareResult?.sharedFareDiscounted ?: 22.50) else (fareResult?.finalFare ?: 32.50))}",
                            color = CyberCyan,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Gemini AI Insights Sheet/Card
        item {
            GlassCard(modifier = Modifier.testTag("gemini_insights_card")) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = CyberCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Gemini AI Route Advisor",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = onRequestAiInsights,
                            colors = ButtonDefaults.buttonColors(containerColor = GlassCardBackground),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_get_ai_insight")
                        ) {
                            Text("Analyze Route", color = CyberCyan, fontSize = 11.sp)
                        }
                    }

                    if (bookingState.isLoadingAiInsight) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = CyberCyan
                        )
                    } else if (bookingState.aiInsightText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = bookingState.aiInsightText,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Confirm & Book Button
        item {
            Button(
                onClick = onConfirmBooking,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("btn_confirm_booking"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm & Book NexaRide",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun FareDetailRow(label: String, value: String, isDiscount: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = if (isDiscount) SuccessGreen else TextSecondary, fontSize = 12.sp)
        Text(value, color = if (isDiscount) SuccessGreen else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
