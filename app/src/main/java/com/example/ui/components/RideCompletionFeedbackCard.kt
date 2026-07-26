package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.ui.theme.*

@Composable
fun RideCompletionFeedbackCard(
    ride: RideEntity,
    selectedCurrency: String = "USD",
    onRatingSubmitted: (rating: Int, feedback: String, tipAmount: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedRating by remember { mutableStateOf(ride.userRating ?: 5) }
    var feedbackText by remember { mutableStateOf(ride.userFeedback ?: "") }
    var selectedTipUsd by remember { mutableStateOf(2.0) }
    var isSubmitted by remember { mutableStateOf(ride.userRating != null) }

    val quickTags = remember {
        listOf(
            "🌟 Excellent Service",
            "🛡️ Safe Driving",
            "✨ Clean Vehicle",
            "⏱️ Punctual Arrival",
            "💬 Polite Driver",
            "🏍️ Helmet Provided"
        )
    }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }

    val currencySymbol = if (selectedCurrency == "INR") "₹" else "$"
    val conversionRate = if (selectedCurrency == "INR") 83.0 else 1.0
    val displayFare = ride.finalFare * conversionRate

    GlassCard(
        borderColor = CyberCyan,
        backgroundColor = DarkSurface,
        modifier = modifier.testTag("ride_completion_feedback_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen.copy(alpha = 0.2f))
                            .border(1.dp, SuccessGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Ride Complete",
                            tint = SuccessGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Trip Completed!",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Destination reached safely",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                // Fare Badge
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$currencySymbol${String.format("%.2f", displayFare)}",
                        color = CyberCyan,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Total Paid",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            HorizontalDivider(color = GlassBorder)

            // Driver Details Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.2f))
                        .border(1.dp, CyberCyan, CircleShape),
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ride.driverName ?: "Marcus Sterling",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${ride.vehicleType} • ${ride.vehiclePlate ?: "NX-8820"}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${ride.driverRating ?: 4.98} Driver Rating",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            if (isSubmitted) {
                // Success Rating Summary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.15f))
                        .border(1.dp, SuccessGreen, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) { index ->
                                Icon(
                                    imageVector = if (index < selectedRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Thank you for rating your driver!",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (feedbackText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"$feedbackText\"",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            } else {
                // Rating Selection Section
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "How was your ride with ${ride.driverName ?: "your driver"}?",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 5-Star Interactive Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { starIndex ->
                            val isFilled = starIndex <= selectedRating
                            Icon(
                                imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Rate $starIndex Stars",
                                tint = if (isFilled) WarningAmber else TextMuted,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedRating = starIndex }
                                    .padding(2.dp)
                                    .testTag("star_rating_$starIndex")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = when (selectedRating) {
                            1 -> "Poor 😞"
                            2 -> "Fair 😐"
                            3 -> "Good 🙂"
                            4 -> "Great! 😊"
                            else -> "Excellent! 🌟"
                        },
                        color = WarningAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quick Tag Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Feedback Tags",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    OptInFlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalSpacing = 6.dp,
                        verticalSpacing = 6.dp
                    ) {
                        quickTags.forEach { tag ->
                            val isSelected = selectedTags.contains(tag)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) CyberCyan.copy(alpha = 0.25f) else DarkSurfaceVariant)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CyberCyan else GlassBorder,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable {
                                        selectedTags = if (isSelected) {
                                            selectedTags - tag
                                        } else {
                                            selectedTags + tag
                                        }
                                        // Update text field with selected tags if empty or append
                                        val tagsCombined = selectedTags.joinToString(", ")
                                        feedbackText = if (tagsCombined.isNotEmpty()) "Tags: $tagsCombined" else ""
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("feedback_tag_$tag")
                            ) {
                                Text(
                                    text = tag,
                                    color = if (isSelected) CyberCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Written Feedback Text Field
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text("Write Driver Review & Feedback", color = TextMuted, fontSize = 12.sp) },
                    placeholder = { Text("Describe your ride experience, vehicle cleanliness, route, driver courtesy...", color = TextMuted, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant
                    ),
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_driver_feedback")
                )

                // Add Driver Tip Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Add Driver Tip (Optional)",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    val tipOptions = listOf(0.0, 1.0, 2.0, 5.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tipOptions.forEach { tipUsd ->
                            val isTipSelected = selectedTipUsd == tipUsd
                            val displayTip = tipUsd * conversionRate

                            Button(
                                onClick = { selectedTipUsd = tipUsd },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTipSelected) CyberCyan else DarkSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isTipSelected) CyberCyan else GlassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .testTag("tip_option_$tipUsd"),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = if (tipUsd == 0.0) "No Tip" else "$currencySymbol${String.format("%.1f", displayTip)}",
                                    color = if (isTipSelected) Color.Black else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Submit Rating Button
                Button(
                    onClick = {
                        val finalFeedback = if (feedbackText.isBlank() && selectedTags.isNotEmpty()) {
                            "Tags: ${selectedTags.joinToString(", ")}"
                        } else {
                            feedbackText
                        }

                        onRatingSubmitted(selectedRating, finalFeedback, selectedTipUsd)
                        isSubmitted = true
                        Toast.makeText(context, "Rating & feedback submitted successfully!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_submit_rating")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Submit",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Submit Rating & Review",
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptInFlowRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: androidx.compose.ui.unit.Dp = 6.dp,
    verticalSpacing: androidx.compose.ui.unit.Dp = 6.dp,
    content: @Composable () -> Unit
) {
    // Custom compact layout wrapper for wrapping tag chips
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val hSpacingPx = horizontalSpacing.roundToPx()
        val vSpacingPx = verticalSpacing.roundToPx()

        val rows = mutableListOf<MutableList<androidx.compose.ui.layout.Placeable>>()
        val rowHeights = mutableListOf<Int>()

        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentWidth = 0
        var currentMaxHeight = 0

        measurables.forEach { measurable ->
            val placeable = measurable.measure(constraints)
            if (currentWidth + placeable.width > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                rowHeights.add(currentMaxHeight)
                currentRow = mutableListOf()
                currentWidth = 0
                currentMaxHeight = 0
            }
            currentRow.add(placeable)
            currentWidth += placeable.width + hSpacingPx
            currentMaxHeight = maxOf(currentMaxHeight, placeable.height)
        }

        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
            rowHeights.add(currentMaxHeight)
        }

        val totalHeight = rowHeights.sum() + (rowHeights.size - 1).coerceAtLeast(0) * vSpacingPx

        layout(constraints.maxWidth, totalHeight) {
            var y = 0
            rows.forEachIndexed { rowIndex, row ->
                var x = 0
                row.forEach { placeable ->
                    placeable.placeRelative(x, y)
                    x += placeable.width + hSpacingPx
                }
                y += rowHeights[rowIndex] + vSpacingPx
            }
        }
    }
}
