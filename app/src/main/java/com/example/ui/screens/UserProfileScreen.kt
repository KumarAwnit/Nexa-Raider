package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.local.UserEntity
import com.example.ui.AppThemeMode
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun UserProfileScreen(
    user: UserEntity?,
    themeMode: AppThemeMode = AppThemeMode.DARK,
    onThemeModeSelected: (AppThemeMode) -> Unit = {}
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_user_profile"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            Text(
                text = "Profile & System Settings",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Profile Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                modifier = Modifier.testTag("profile_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Avatar",
                            tint = CyberCyan,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user?.name ?: "Awnit Sharma",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "System Admin & Fleet Director",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(Icons.Default.Star, contentDescription = "Rating", tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Text("${user?.rating ?: 4.95}", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Theme Mode Selector Card (Dark, Light, System Mode)
        item {
            GlassCard(
                borderColor = GlassBorder,
                modifier = Modifier.testTag("theme_selector_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DisplaySettings,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "System Appearance / Theme Mode",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Select dark, light, or auto system theme mode",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkBackground)
                            .border(1.dp, GlassBorderSlate, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Dark Option
                        ThemePillOption(
                            label = "Dark Mode",
                            icon = Icons.Default.DarkMode,
                            isSelected = themeMode == AppThemeMode.DARK,
                            onClick = { onThemeModeSelected(AppThemeMode.DARK) },
                            modifier = Modifier.weight(1f)
                        )

                        // Light Option
                        ThemePillOption(
                            label = "Light Mode",
                            icon = Icons.Default.LightMode,
                            isSelected = themeMode == AppThemeMode.LIGHT,
                            onClick = { onThemeModeSelected(AppThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )

                        // System Option
                        ThemePillOption(
                            label = "System Auto",
                            icon = Icons.Default.SettingsSystemDaydream,
                            isSelected = themeMode == AppThemeMode.SYSTEM,
                            onClick = { onThemeModeSelected(AppThemeMode.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // User Details Card
        item {
            GlassCard(modifier = Modifier.testTag("profile_details_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Account Information", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    ProfileDetailRow("Admin Email", user?.email ?: "awnitkumarjkiapt14@gmail.com", Icons.Default.Email)
                    ProfileDetailRow("Phone", user?.phone ?: "+91 98765 43210", Icons.Default.Phone)
                    ProfileDetailRow("Security Clearance", "Level 5 • Full Root Access", Icons.Default.Security)
                }
            }
        }

        // Customer Support, Email Helpline & WhatsApp Integration Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                backgroundColor = DarkSurface,
                modifier = Modifier.testTag("helpline_whatsapp_card")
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
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SupportAgent, contentDescription = "Support", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Helpline & Direct Support", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Contact Admin Awnit Sharma • 24/7 Active", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = GlassBorder)

                    // Email Helpline Direct Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Customer Support Email", color = TextMuted, fontSize = 11.sp)
                            Text("awnitkumarjkiapt14@gmail.com", color = CyberCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val emailIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                    data = android.net.Uri.parse("mailto:awnitkumarjkiapt14@gmail.com")
                                    putExtra(android.content.Intent.EXTRA_SUBJECT, "NexaRider Support Inquiry")
                                }
                                try {
                                    context.startActivity(emailIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Email: awnitkumarjkiapt14@gmail.com", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = InfoBlue.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, InfoBlue),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("btn_email_helpline_profile")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Mail, contentDescription = "Mail", tint = InfoBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send Mail", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // WhatsApp Direct Chat Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("WhatsApp Direct Chat", color = TextMuted, fontSize = 11.sp)
                            Text("+91 98765 43210", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val waUrl = "https://wa.me/919876543210?text=Hello%20Nexa%20Support%20Team%2C%20I%20need%20assistance."
                                val waIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(waUrl))
                                try {
                                    context.startActivity(waIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "WhatsApp Support: +91 98765 43210", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("btn_whatsapp_profile")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open WhatsApp", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Saved Places Settings Card
        item {
            GlassCard(modifier = Modifier.testTag("saved_places_card")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Saved Locations", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    ProfileDetailRow("Home", user?.homeAddress ?: "742 Tech Park Blvd", Icons.Default.Home)
                    ProfileDetailRow("Work HQ", user?.workAddress ?: "Nexa Command HQ", Icons.Default.Work)
                }
            }
        }

        // Action Buttons
        item {
            Button(
                onClick = { Toast.makeText(context, "System Settings Saved!", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Profile Changes", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun ThemePillOption(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CyberCyan else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.Black else TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = if (isSelected) Color.Black else TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileDetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = CyberCyan, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, color = TextMuted, fontSize = 11.sp)
            Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
