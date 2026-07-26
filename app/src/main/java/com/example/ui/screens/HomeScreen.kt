package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RideEntity
import com.example.data.local.RideStatus
import com.example.data.local.UserEntity
import com.example.ui.AppNavDestination
import com.example.ui.BookingUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveMapCanvas
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    user: UserEntity?,
    activeRide: RideEntity?,
    bookingState: BookingUiState,
    onNavigate: (AppNavDestination) -> Unit,
    onSelectVehicleTier: (String) -> Unit,
    onPickupChanged: (String) -> Unit,
    onDestinationChanged: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_home"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Welcome Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Where to, ${user?.name?.split(" ")?.firstOrNull() ?: "Rider"}?",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "AI Smart Fleet • 24 Autonomous Vehicles Online",
                        color = HighDensityCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassCardBackground)
                        .border(1.dp, GlassBorderSlate, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SURGE 1.1x",
                        color = WarningAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }


        // Active Ride Banner (if user has a ride in progress)
        if (activeRide != null && activeRide.status != RideStatus.COMPLETED && activeRide.status != RideStatus.CANCELLED) {
            item {
                GlassCard(
                    borderColor = CyberCyan,
                    onClick = { onNavigate(AppNavDestination.RIDE_TRACKING) },
                    modifier = Modifier.testTag("active_ride_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Active Ride in Progress",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${activeRide.pickupAddress} ➔ ${activeRide.destinationAddress}",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Button(
                            onClick = { onNavigate(AppNavDestination.RIDE_TRACKING) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Track", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Interactive Live Map View
        item {
            InteractiveMapCanvas(
                pickupText = bookingState.pickupAddress,
                destinationText = bookingState.destinationAddress,
                trafficLevel = bookingState.trafficDensity.displayName,
                rideStatus = activeRide?.status
            )
        }

        // Quick Search Box
        item {
            GlassCard(
                onClick = { onNavigate(AppNavDestination.RIDE_BOOKING) },
                modifier = Modifier.testTag("quick_search_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bookingState.destinationAddress.ifEmpty { "Search Destination..." },
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pickup: ${bookingState.pickupAddress}",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberCyan.copy(alpha = 0.2f))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Options",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Vehicle Tier Options
        item {
            Text(
                text = "Select Vehicle Tier",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            val tiers = listOf(
                VehicleTierItem("Moto", "Motorcycle Rapid", "$8.20", "2 min", Icons.Default.TwoWheeler),
                VehicleTierItem("Economy", "Fast & Affordable", "$18.50", "4 min", Icons.Default.DirectionsCar),
                VehicleTierItem("Comfort", "Tesla / Electric", "$24.20", "3 min", Icons.Default.ElectricCar),
                VehicleTierItem("Luxury", "Executive Autonomous", "$42.00", "5 min", Icons.Default.Stars),
                VehicleTierItem("Shared", "Smart Co-Ride (-35%)", "$12.80", "6 min", Icons.Default.Group)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tiers) { tier ->
                    val isSelected = bookingState.selectedVehicleTier == tier.name
                    GlassCard(
                        borderColor = if (isSelected) CyberCyan else GlassBorder,
                        backgroundColor = if (isSelected) GlassCardBackground else DarkSurface,
                        onClick = {
                            onSelectVehicleTier(tier.name)
                            onNavigate(AppNavDestination.RIDE_BOOKING)
                        },
                        modifier = Modifier
                            .width(140.dp)
                            .testTag("tier_card_${tier.name}")
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyberCyan else DarkSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tier.icon,
                                    contentDescription = tier.name,
                                    tint = if (isSelected) Color.Black else CyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = tier.name,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tier.subtitle,
                                color = TextMuted,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tier.price,
                                    color = CyberCyan,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tier.eta,
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // AI Support Bot & Helpline Quick Access Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                backgroundColor = DarkSurface,
                onClick = { onNavigate(AppNavDestination.AI_CHATBOT) },
                modifier = Modifier.testTag("home_ai_bot_card")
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
                                    .background(CyberCyan.copy(alpha = 0.2f))
                                    .border(1.dp, CyberCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = "AI Bot", tint = CyberCyan, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Nexa AI Bot & Helpline", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SuccessGreen)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("24/7", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Ask AI • Mail Helpline • WhatsApp Support", color = TextMuted, fontSize = 11.sp)
                            }
                        }

                        Icon(Icons.Default.ChevronRight, contentDescription = "Open AI Bot", tint = CyberCyan, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Saved Locations Shortcuts
        item {
            Text(
                text = "Saved Locations",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SavedLocationRow(
                    title = "Work Place",
                    address = user?.workAddress ?: "Innovation Tower, Floor 18",
                    icon = Icons.Default.Work,
                    testTag = "saved_loc_work",
                    onClick = {
                        onDestinationChanged(user?.workAddress ?: "Innovation Tower")
                        onNavigate(AppNavDestination.RIDE_BOOKING)
                    }
                )

                SavedLocationRow(
                    title = "Home Address",
                    address = user?.homeAddress ?: "742 Cyberpunk Blvd",
                    icon = Icons.Default.Home,
                    testTag = "saved_loc_home",
                    onClick = {
                        onDestinationChanged(user?.homeAddress ?: "742 Cyberpunk Blvd")
                        onNavigate(AppNavDestination.RIDE_BOOKING)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

private data class VehicleTierItem(
    val name: String,
    val subtitle: String,
    val price: String,
    val eta: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun SavedLocationRow(
    title: String,
    address: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = address,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Select",
                tint = TextMuted
            )
        }
    }
}
