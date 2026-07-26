package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.local.RideStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveMapCanvas
import com.example.ui.components.RideCompletionFeedbackCard
import com.example.ui.theme.*

@Composable
fun RideTrackingScreen(
    activeRide: RideEntity?,
    selectedCurrency: String = "USD",
    onCancelRide: (String) -> Unit,
    onRateRide: (String, Int, String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current

    if (activeRide == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Active Ride",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Book a ride from the home screen to track in real-time.",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_ride_tracking"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // Status Top Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = when (activeRide.status) {
                            RideStatus.REQUESTED -> "Searching for nearby driver..."
                            RideStatus.ACCEPTED -> "Driver Accepted Trip"
                            RideStatus.DRIVER_ARRIVING -> "Driver Arriving in 2 mins"
                            RideStatus.IN_PROGRESS -> "On the way to Destination"
                            RideStatus.COMPLETED -> "Trip Arrived & Completed!"
                            else -> "Ride Active"
                        },
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ETA: ${activeRide.etaMinutes} mins • $${String.format("%.2f", activeRide.finalFare)}",
                        color = CyberCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            when (activeRide.status) {
                                RideStatus.IN_PROGRESS -> SuccessGreen
                                RideStatus.COMPLETED -> SuccessGreen
                                else -> WarningAmber
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = activeRide.status.name,
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Dedicated Ride Completion Rating & Feedback Component when ride finishes
        if (activeRide.status == RideStatus.COMPLETED) {
            item {
                RideCompletionFeedbackCard(
                    ride = activeRide,
                    selectedCurrency = selectedCurrency,
                    onRatingSubmitted = { rating, feedback, tip ->
                        onRateRide(activeRide.id, rating, feedback)
                    }
                )
            }
        }

        // Animated Map Canvas
        item {
            InteractiveMapCanvas(
                pickupText = activeRide.pickupAddress,
                destinationText = activeRide.destinationAddress,
                trafficLevel = activeRide.trafficCongestion,
                rideStatus = activeRide.status
            )
        }

        // Driver Info Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                modifier = Modifier.testTag("driver_info_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Driver Avatar",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = activeRide.driverName ?: "Marcus Sterling",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeRide.vehicleType,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = WarningAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${activeRide.driverRating ?: 4.98} • Plate: ${activeRide.vehiclePlate ?: "NX-8820"}",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Call & Message Action Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { Toast.makeText(context, "Calling Driver...", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = "Call", tint = CyberCyan)
                            }

                            IconButton(
                                onClick = { Toast.makeText(context, "Opening Driver Chat...", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant)
                            ) {
                                Icon(Icons.Default.Message, contentDescription = "Message", tint = CyberCyan)
                            }
                        }
                    }

                    Divider(color = GlassBorder)

                    // Trip Timeline Progression
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TimelineStep(label = "Requested", isDone = true)
                        TimelineStep(label = "Accepted", isDone = activeRide.status != RideStatus.REQUESTED)
                        TimelineStep(label = "Arrived", isDone = activeRide.status == RideStatus.DRIVER_ARRIVING || activeRide.status == RideStatus.IN_PROGRESS || activeRide.status == RideStatus.COMPLETED)
                        TimelineStep(label = "In Transit", isDone = activeRide.status == RideStatus.IN_PROGRESS || activeRide.status == RideStatus.COMPLETED)
                    }
                }
            }
        }

        // Safety & Share Link Card
        item {
            GlassCard(modifier = Modifier.testTag("safety_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = DangerRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Nexa Shield Safety Active",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Real-time AI telemetry monitoring trip route",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Button(
                        onClick = { Toast.makeText(context, "SOS Emergency Contact Alerted!", Toast.LENGTH_LONG).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_sos")
                    ) {
                        Text("SOS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Cancel Ride Option
        if (activeRide.status != RideStatus.COMPLETED) {
            item {
                OutlinedButton(
                    onClick = { onCancelRide(activeRide.id) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_cancel_ride"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel Ride")
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun TimelineStep(label: String, isDone: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (isDone) CyberCyan else TextMuted)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isDone) TextPrimary else TextMuted,
            fontSize = 9.sp,
            fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal
        )
    }
}
