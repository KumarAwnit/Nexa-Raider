package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RideStatus
import com.example.ui.theme.*

@Composable
fun InteractiveMapCanvas(
    modifier: Modifier = Modifier,
    pickupText: String = "Financial Center",
    destinationText: String = "Airport Terminal",
    rideStatus: RideStatus? = null,
    trafficLevel: String = "Moderate"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Animated progression along route (0.0f to 1.0f)
    val carProgress by animateFloatAsState(
        targetValue = when (rideStatus) {
            RideStatus.REQUESTED -> 0.05f
            RideStatus.ACCEPTED -> 0.20f
            RideStatus.DRIVER_ARRIVING -> 0.35f
            RideStatus.IN_PROGRESS -> 0.70f
            RideStatus.COMPLETED -> 1.0f
            else -> 0.10f
        },
        animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
        label = "car_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DarkBackground)
            .border(1.dp, GlassBorderSlate, RoundedCornerShape(16.dp))
            .testTag("interactive_map_canvas")
    ) {

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Grid Background
            val gridSpacing = 40f
            var x = 0f
            while (x < width) {
                drawLine(
                    color = Color(0x1A00F0FF),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < height) {
                drawLine(
                    color = Color(0x1A00F0FF),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // 2. Secondary Roads
            val secRoadPath = Path().apply {
                moveTo(0f, height * 0.3f)
                lineTo(width * 0.4f, height * 0.3f)
                lineTo(width * 0.7f, height * 0.85f)
                lineTo(width, height * 0.85f)

                moveTo(width * 0.2f, 0f)
                lineTo(width * 0.2f, height)

                moveTo(width * 0.8f, 0f)
                lineTo(width * 0.8f, height)
            }
            drawPath(
                path = secRoadPath,
                color = Color(0x331E293B),
                style = Stroke(width = 12f)
            )

            // 3. Main Route Polyline
            val p0 = Offset(width * 0.15f, height * 0.75f) // Pickup
            val p1 = Offset(width * 0.35f, height * 0.35f)
            val p2 = Offset(width * 0.65f, height * 0.65f)
            val p3 = Offset(width * 0.85f, height * 0.25f) // Destination

            val mainRoutePath = Path().apply {
                moveTo(p0.x, p0.y)
                cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
            }

            // Outer route shadow glow
            drawPath(
                path = mainRoutePath,
                color = CyberCyan.copy(alpha = 0.25f),
                style = Stroke(width = 18f)
            )

            // Dynamic Traffic Congestion Segments
            val segment1Color = SuccessGreen // Clear start
            val segment2Color = if (trafficLevel.contains("Heavy") || trafficLevel.contains("Jam")) DangerRed else WarningAmber
            val segment3Color = SuccessGreen

            // Smooth route line with dashed glow
            drawPath(
                path = mainRoutePath,
                color = segment2Color,
                style = Stroke(
                    width = 8f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                )
            )

            // 4. Pickup Node (Green Pulse)
            drawCircle(
                color = SuccessGreen.copy(alpha = 0.25f),
                radius = pulseRadius,
                center = p0
            )
            drawCircle(
                color = SuccessGreen,
                radius = 10f,
                center = p0
            )
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = p0
            )

            // 5. Destination Node (Cyan/Red Glow)
            drawCircle(
                color = NeonPink.copy(alpha = 0.25f),
                radius = pulseRadius,
                center = p3
            )
            drawCircle(
                color = NeonPink,
                radius = 10f,
                center = p3
            )
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = p3
            )

            // 6. Calculate Animated Driver Position using Bezier interpolation
            val t = carProgress
            val invT = 1f - t
            val carX = invT * invT * invT * p0.x + 3 * invT * invT * t * p1.x + 3 * invT * t * t * p2.x + t * t * t * p3.x
            val carY = invT * invT * invT * p0.y + 3 * invT * invT * t * p1.y + 3 * invT * t * t * p2.y + t * t * t * p3.y
            val carOffset = Offset(carX, carY)

            // Animated Driver Pulse Node
            drawCircle(
                color = CyberCyan.copy(alpha = 0.4f),
                radius = 22f,
                center = carOffset
            )
            drawCircle(
                color = CyberCyan,
                radius = 12f,
                center = carOffset
            )
            drawCircle(
                color = Color.Black,
                radius = 5f,
                center = carOffset
            )
        }

        // Overlay Map Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Traffic Status Tag
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurface.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (trafficLevel.contains("Heavy")) DangerRed else SuccessGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI Traffic: $trafficLevel",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // GPS Live Satellite Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CyberCyan.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "GPS",
                    tint = CyberCyan,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "GPS LIVE TRACK",
                    color = CyberCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Bottom Route Pill (Pickup -> Destination)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(GlassCardBackground)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Pickup",
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = pickupText,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Text(
                    text = "➔",
                    color = CyberCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Destination",
                        tint = NeonPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = destinationText,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
