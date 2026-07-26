package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class CarVehicleLog(
    val id: String,
    val name: String,
    val brandLogo: String, // E.g., Tesla, Waymo, Nexa
    val licensePlate: String,
    val driverName: String,
    val batteryPct: Int,
    val speedKmH: Int,
    val motorTempC: Int,
    val tirePressurePsi: Float,
    val autopilotStatus: String,
    val logs: List<CarLogEntry>
)

data class CarLogEntry(
    val timestamp: String,
    val category: String, // SYS_OK, AUTOPILOT, BATTERY, ROUTE, ADMIN
    val message: String,
    val severity: String // INFO, SUCCESS, WARN
)

@Composable
fun CarLogTelemetryCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val sampleVehicles = remember {
        listOf(
            CarVehicleLog(
                id = "car_001",
                name = "Tesla Model Y Performance",
                brandLogo = "TESLA EV",
                licensePlate = "NX-8820",
                driverName = "Marcus Sterling",
                batteryPct = 88,
                speedKmH = 42,
                motorTempC = 38,
                tirePressurePsi = 35.2f,
                autopilotStatus = "FSD V12 Active",
                logs = listOf(
                    CarLogEntry("07:01:15", "SYS_OK", "Dual Motors synced. Power output 280kW nominal.", "SUCCESS"),
                    CarLogEntry("07:00:58", "AUTOPILOT", "LiDAR Point Cloud: 128 obstacle vectors tracked.", "INFO"),
                    CarLogEntry("07:00:42", "ADMIN", "Admin Awnit Sharma (awnitkumarjkiapt14@gmail.com) verified surge 1.2x.", "INFO"),
                    CarLogEntry("07:00:15", "BATTERY", "Thermal pre-conditioning complete. Temp: 38°C.", "SUCCESS"),
                    CarLogEntry("06:59:48", "ROUTE", "Dynamic AI route recalibrated. Saved 4.2 mins.", "INFO")
                )
            ),
            CarVehicleLog(
                id = "car_002",
                name = "Waymo Jaguar I-Pace Autonomous",
                brandLogo = "WAYMO AI",
                licensePlate = "AI-900",
                driverName = "Sophia Chen (AI Co-pilot)",
                batteryPct = 94,
                speedKmH = 55,
                motorTempC = 36,
                tirePressurePsi = 36.0f,
                autopilotStatus = "L4 Autonomous Patrol",
                logs = listOf(
                    CarLogEntry("07:01:05", "AUTOPILOT", "360° Radar Array locked onto 24 pedestrian paths.", "SUCCESS"),
                    CarLogEntry("07:00:30", "SYS_OK", "Autonomous steering calibration 100% verified.", "SUCCESS"),
                    CarLogEntry("06:58:20", "BATTERY", "Regenerative braking active (+1.2 kWh harvested).", "INFO")
                )
            ),
            CarVehicleLog(
                id = "car_003",
                name = "Nexa CyberPod V4",
                brandLogo = "NEXA POD",
                licensePlate = "AP-204",
                driverName = "Autonomous Hub Pod",
                batteryPct = 62,
                speedKmH = 0,
                motorTempC = 32,
                tirePressurePsi = 34.5f,
                autopilotStatus = "Fast Charge Hub #4",
                logs = listOf(
                    CarLogEntry("07:01:20", "BATTERY", "Fast Charging 80kW connected. ETA 100%: 18 mins.", "WARN"),
                    CarLogEntry("06:59:10", "SYS_OK", "Self-diagnostic scan complete. Zero fault codes.", "SUCCESS")
                )
            ),
            CarVehicleLog(
                id = "car_004",
                name = "Hyundai Ioniq 5 EV",
                brandLogo = "IONIQ 5",
                licensePlate = "EV-102",
                driverName = "David Miller",
                batteryPct = 91,
                speedKmH = 0,
                motorTempC = 30,
                tirePressurePsi = 35.0f,
                autopilotStatus = "Standby Ready",
                logs = listOf(
                    CarLogEntry("07:00:00", "SYS_OK", "Vehicle unlocked & awaiting rider dispatch.", "INFO"),
                    CarLogEntry("06:55:12", "ADMIN", "Admin Awnit Sharma authorized fleet dispatch.", "INFO")
                )
            )
        )
    }

    var selectedVehicle by remember { mutableStateOf(sampleVehicles.first()) }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    GlassCard(
        borderColor = CyberCyan,
        backgroundColor = DarkSurface,
        modifier = modifier.testTag("car_log_telemetry_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Card Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Car Logs",
                        tint = CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Car Telematics & Activity Logs",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Admin: Awnit Sharma • Live Fleet Telemetry Stream",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Running diagnostic scan for ${selectedVehicle.name}...", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = GlassBorder)

            // Vehicle Horizontal Selector Chips with Car Logos / Badges
            Text("Select Fleet Vehicle:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(sampleVehicles) { vehicle ->
                    val isSelected = vehicle.id == selectedVehicle.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) CyberCyan else DarkSurfaceVariant)
                            .border(1.dp, if (isSelected) CyberCyan else GlassBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedVehicle = vehicle }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.Black else CyberCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = vehicle.brandLogo.take(1),
                                    color = if (isSelected) CyberCyan else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = vehicle.licensePlate,
                                    color = if (isSelected) Color.Black else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = vehicle.brandLogo,
                                    color = if (isSelected) Color.DarkGray else TextMuted,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            // Selected Vehicle Diagnostic Metrics Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkBackground)
                    .border(1.dp, GlassBorderSlate, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedVehicle.name,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Driver: ${selectedVehicle.driverName} • Plate: ${selectedVehicle.licensePlate}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SuccessGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = selectedVehicle.autopilotStatus,
                                color = SuccessGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Telemetry Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TelemetryMiniStat("Battery", "${selectedVehicle.batteryPct}%", Icons.Default.BatteryChargingFull, CyberCyan)
                        TelemetryMiniStat("Speed", "${selectedVehicle.speedKmH} km/h", Icons.Default.Speed, ElectricBlue)
                        TelemetryMiniStat("Motor Temp", "${selectedVehicle.motorTempC}°C", Icons.Default.Thermostat, WarningAmber)
                        TelemetryMiniStat("Tire Pressure", "${selectedVehicle.tirePressurePsi} PSI", Icons.Default.TireRepair, SuccessGreen)
                    }
                }
            }

            // Log Category Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Vehicle Logs (${selectedVehicle.logs.size})",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("ALL", "AUTOPILOT", "BATTERY", "ADMIN").forEach { category ->
                        val active = selectedCategoryFilter == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) CyberCyan else DarkSurfaceVariant)
                                .clickable { selectedCategoryFilter = category }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = category,
                                color = if (active) Color.Black else TextSecondary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Car Activity Logs List
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val filteredLogs = selectedVehicle.logs.filter {
                    selectedCategoryFilter == "ALL" || it.category == selectedCategoryFilter
                }

                if (filteredLogs.isEmpty()) {
                    Text(
                        text = "No logs matching category filter.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    filteredLogs.forEach { log ->
                        CarLogRow(log = log)
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniStat(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(label, color = TextMuted, fontSize = 8.sp)
            Text(value, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CarLogRow(log: CarLogEntry) {
    val severityColor = when (log.severity) {
        "SUCCESS" -> SuccessGreen
        "WARN" -> WarningAmber
        else -> CyberCyan
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkBackground)
            .border(0.5.dp, GlassBorderSlate, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = log.timestamp,
            color = TextMuted,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(55.dp)
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(severityColor.copy(alpha = 0.2f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = log.category,
                color = severityColor,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = log.message,
            color = TextPrimary,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
