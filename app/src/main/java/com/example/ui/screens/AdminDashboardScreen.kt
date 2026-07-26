package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CarLogTelemetryCard
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun AdminDashboardScreen(
    currentSurge: Double,
    onSurgeMultiplierChanged: (Double) -> Unit,
    onLogoutAdmin: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Overview") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_admin_dashboard"),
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
                        text = "Admin Global Command HQ",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live platform telemetry, fleet car logs & AI pricing engine",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Admin Session Locked", Toast.LENGTH_SHORT).show()
                        onLogoutAdmin()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("btn_lock_admin_hq")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock", tint = ErrorRed, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lock HQ", color = ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Admin Identity Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                backgroundColor = DarkSurface,
                modifier = Modifier.testTag("admin_identity_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = CyberCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Awnit Sharma",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SuccessGreen)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ROOT ADMIN", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = "awnitkumarjkiapt14@gmail.com",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Verified",
                        tint = SuccessGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Car Logs & Telematics Section ("Car ka log lagana")
        item {
            CarLogTelemetryCard()
        }

        // Global Platform Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard(
                        title = "Daily Rides",
                        value = "12,480",
                        change = "+14.2%",
                        icon = Icons.Default.DirectionsCar,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = "Total Revenue",
                        value = "$284,500",
                        change = "+22.5%",
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminStatCard(
                        title = "Active Drivers",
                        value = "1,842",
                        change = "Online Now",
                        icon = Icons.Default.PersonPin,
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        title = "Completion Rate",
                        value = "99.4%",
                        change = "Optimal",
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Surge Pricing Control & Monitor
        item {
            GlassCard(
                borderColor = CyberCyan,
                modifier = Modifier.testTag("surge_monitor_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Surge Pricing Monitor", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCyan)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${String.format("%.1f", currentSurge)}x MULTIPLIER",
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text("Manual Surge Override Slider", color = TextMuted, fontSize = 11.sp)

                    Slider(
                        value = currentSurge.toFloat(),
                        onValueChange = { onSurgeMultiplierChanged(it.toDouble()) },
                        valueRange = 1.0f..3.0f,
                        steps = 20,
                        colors = SliderDefaults.colors(
                            thumbColor = CyberCyan,
                            activeTrackColor = CyberCyan,
                            inactiveTrackColor = GlassBorder
                        ),
                        modifier = Modifier.testTag("slider_surge_multiplier")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("1.0x (Normal)", color = TextMuted, fontSize = 10.sp)
                        Text("2.0x (High Demand)", color = TextMuted, fontSize = 10.sp)
                        Text("3.0x (Extreme Surge)", color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }

        // User & Driver Management Tabs
        item {
            GlassCard(modifier = Modifier.testTag("user_driver_mgmt_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("System Management", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceVariant)
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedTab == "Overview") CyberCyan else Color.Transparent)
                                .clickable { selectedTab = "Overview" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Active Drivers", color = if (selectedTab == "Overview") Color.Black else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedTab == "Users") CyberCyan else Color.Transparent)
                                .clickable { selectedTab = "Users" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Registered Users", color = if (selectedTab == "Users") Color.Black else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Sample Account Item
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Marcus Sterling (Tesla Model Y)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("License: NX-8820 • Rating: 4.96 ★", color = TextMuted, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { Toast.makeText(context, "Driver Account Verified", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("VERIFIED", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    change: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = CyberCyan, modifier = Modifier.size(20.dp))
                Text(change, color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(title, color = TextMuted, fontSize = 10.sp)
        }
    }
}
