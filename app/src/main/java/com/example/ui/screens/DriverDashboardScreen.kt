package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.local.DriverEntity
import com.example.data.local.DriverStatus
import com.example.data.local.RideEntity
import com.example.data.local.RideStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveMapCanvas
import com.example.ui.theme.*

@Composable
fun DriverDashboardScreen(
    driver: DriverEntity?,
    pendingRequests: List<RideEntity>,
    activeRide: RideEntity?,
    driverHotspotText: String,
    onAcceptRide: (String) -> Unit,
    onAdvanceRideStatus: (String, RideStatus) -> Unit
) {
    val context = LocalContext.current
    var isOnline by remember { mutableStateOf(driver?.status != DriverStatus.OFFLINE) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_driver_dashboard"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // Driver Status Toggle Header
        item {
            GlassCard(
                borderColor = if (isOnline) SuccessGreen else GlassBorder,
                modifier = Modifier.testTag("driver_status_header")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) SuccessGreen else TextMuted)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOnline) "ONLINE • Ready for Rides" else "OFFLINE",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${driver?.name ?: "Marcus Sterling"} • ${driver?.vehicleType ?: "Tesla Model Y"}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = isOnline,
                        onCheckedChange = {
                            isOnline = it
                            Toast.makeText(context, if (it) "Driver is now ONLINE" else "Driver is now OFFLINE", Toast.LENGTH_SHORT).show()
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = SuccessGreen),
                        modifier = Modifier.testTag("switch_driver_online")
                    )
                }
            }
        }

        // Gemini AI Demand Hotspot Banner
        item {
            GlassCard(
                borderColor = CyberCyan,
                modifier = Modifier.testTag("driver_hotspot_banner")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Smart Zone Recommendation", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = driverHotspotText.ifEmpty { "🔥 High Demand in Downtown District (1.8x Surge). Move north 1.2 miles." },
                            color = TextPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Live Active Trip Navigation Screen (If driver is on an active trip)
        if (activeRide != null && activeRide.status != RideStatus.COMPLETED && activeRide.status != RideStatus.CANCELLED) {
            item {
                Text("Live Navigation Screen", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            item {
                InteractiveMapCanvas(
                    pickupText = activeRide.pickupAddress,
                    destinationText = activeRide.destinationAddress,
                    trafficLevel = activeRide.trafficCongestion,
                    rideStatus = activeRide.status
                )
            }

            item {
                GlassCard(
                    borderColor = CyberCyan,
                    modifier = Modifier.testTag("driver_navigation_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Active Trip in Progress", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Pickup: ${activeRide.pickupAddress}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Destination: ${activeRide.destinationAddress}", color = TextMuted, fontSize = 11.sp)
                            }

                            Text(
                                text = "$${String.format("%.2f", activeRide.finalFare)}",
                                color = CyberCyan,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { onAdvanceRideStatus(activeRide.id, activeRide.status) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_driver_next_step"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = when (activeRide.status) {
                                    RideStatus.ACCEPTED -> "Mark Arrived at Pickup"
                                    RideStatus.DRIVER_ARRIVING -> "Start Trip to Destination"
                                    RideStatus.IN_PROGRESS -> "Complete Trip & Collect $${String.format("%.2f", activeRide.finalFare)}"
                                    else -> "Advance Trip"
                                },
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Incoming Ride Requests List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Incoming Ride Requests",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${pendingRequests.size} Available",
                    color = CyberCyan,
                    fontSize = 12.sp
                )
            }
        }

        if (pendingRequests.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = if (isOnline) "Listening for nearby rider requests..." else "Go ONLINE to receive incoming ride requests.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(pendingRequests) { request ->
                GlassCard(
                    borderColor = CyberCyan,
                    modifier = Modifier.testTag("request_item_${request.id}")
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
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SuccessGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("HIGH PROFIT", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${request.distanceKm} km", color = TextMuted, fontSize = 12.sp)
                            }

                            Text(
                                text = "$${String.format("%.2f", request.finalFare)}",
                                color = CyberCyan,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Divider(color = GlassBorder)

                        Text("Pickup: ${request.pickupAddress}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Destination: ${request.destinationAddress}", color = TextMuted, fontSize = 12.sp)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { Toast.makeText(context, "Request Declined", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Decline")
                            }

                            Button(
                                onClick = { onAcceptRide(request.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_accept_request_${request.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Accept Ride", color = Color.Black, fontWeight = FontWeight.Bold)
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
}
