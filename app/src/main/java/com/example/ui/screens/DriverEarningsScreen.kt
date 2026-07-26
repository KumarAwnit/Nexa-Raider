package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.data.local.DriverEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun DriverEarningsScreen(
    driver: DriverEntity?
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_driver_earnings"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            Text(
                text = "Earnings Analytics & Heatmaps",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Real-time AI revenue performance & surge zones",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Revenue Summary Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                modifier = Modifier.testTag("earnings_summary_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Total Weekly Payout", color = TextSecondary, fontSize = 13.sp)

                    Text(
                        text = "$${String.format("%.2f", driver?.totalEarnings ?: 3840.50)}",
                        color = CyberCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Divider(color = GlassBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EarningMetric("Total Trips", "${driver?.totalTrips ?: 1420}")
                        EarningMetric("Acceptance", "${driver?.acceptanceRatePercent ?: 98}%")
                        EarningMetric("Completion", "${driver?.completionRatePercent ?: 99}%")
                        EarningMetric("Rating", "${driver?.rating ?: 4.96} ★")
                    }
                }
            }
        }

        // Peak Hours Demand Chart Representation
        item {
            GlassCard(modifier = Modifier.testTag("demand_chart_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Peak Demand Hours", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("AI Hourly Prediction", color = CyberCyan, fontSize = 11.sp)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        HourlyBar("7 AM", 0.4f, "1.1x")
                        HourlyBar("8 AM", 0.95f, "2.2x")
                        HourlyBar("12 PM", 0.6f, "1.4x")
                        HourlyBar("5 PM", 1.0f, "2.5x")
                        HourlyBar("9 PM", 0.75f, "1.8x")
                        HourlyBar("11 PM", 0.5f, "1.3x")
                    }
                }
            }
        }

        // Best Driving Zones Heatmap Recommendations
        item {
            Text("Recommended High Demand Zones", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ZoneHeatmapCard(
                    zoneName = "Financial Center Square",
                    surgeMultiplier = "2.4x Surge",
                    estHourlyWage = "$52 / hr",
                    distance = "0.8 miles away",
                    isHot = true,
                    testTag = "zone_financial_center"
                )

                ZoneHeatmapCard(
                    zoneName = "International Airport Terminal 2",
                    surgeMultiplier = "1.9x Surge",
                    estHourlyWage = "$44 / hr",
                    distance = "3.2 miles away",
                    isHot = true,
                    testTag = "zone_airport"
                )

                ZoneHeatmapCard(
                    zoneName = "Tech Global Expo Center",
                    surgeMultiplier = "1.5x Surge",
                    estHourlyWage = "$38 / hr",
                    distance = "1.5 miles away",
                    isHot = false,
                    testTag = "zone_expo"
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun EarningMetric(label: String, value: String) {
    Column {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HourlyBar(hour: String, heightRatio: Float, surge: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(surge, color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height((70 * heightRatio).dp)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(if (heightRatio > 0.8f) SuccessGreen else CyberCyan)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(hour, color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun ZoneHeatmapCard(
    zoneName: String,
    surgeMultiplier: String,
    estHourlyWage: String,
    distance: String,
    isHot: Boolean,
    testTag: String
) {
    GlassCard(
        borderColor = if (isHot) WarningAmber else GlassBorder,
        modifier = Modifier.testTag(testTag)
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
                            .background(if (isHot) WarningAmber else DarkSurfaceVariant)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = surgeMultiplier,
                            color = if (isHot) Color.Black else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(distance, color = TextMuted, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(zoneName, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Text(estHourlyWage, color = CyberCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
