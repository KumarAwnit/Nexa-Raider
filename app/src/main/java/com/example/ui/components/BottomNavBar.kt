package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserRole
import com.example.ui.AppNavDestination
import com.example.ui.theme.*

data class NavItem(
    val destination: AppNavDestination,
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun BottomNavBar(
    currentRole: UserRole,
    currentScreen: AppNavDestination,
    onNavigate: (AppNavDestination) -> Unit
) {
    val items = when (currentRole) {
        UserRole.USER -> listOf(
            NavItem(AppNavDestination.RIDER_HOME, "Home", Icons.Default.Home, "nav_home"),
            NavItem(AppNavDestination.RIDE_BOOKING, "Book", Icons.Default.DirectionsCar, "nav_book"),
            NavItem(AppNavDestination.AI_CHATBOT, "AI Bot", Icons.Default.SmartToy, "nav_ai_bot"),
            NavItem(AppNavDestination.RIDE_TRACKING, "Track", Icons.Default.Navigation, "nav_track"),
            NavItem(AppNavDestination.PAYMENT_WALLET, "Wallet", Icons.Default.AccountBalanceWallet, "nav_wallet"),
            NavItem(AppNavDestination.USER_PROFILE, "Profile", Icons.Default.Person, "nav_profile")
        )
        UserRole.DRIVER -> listOf(
            NavItem(AppNavDestination.DRIVER_DASHBOARD, "Requests", Icons.Default.LocalTaxi, "nav_driver_requests"),
            NavItem(AppNavDestination.DRIVER_EARNINGS, "Analytics", Icons.Default.ShowChart, "nav_driver_earnings"),
            NavItem(AppNavDestination.USER_PROFILE, "Profile", Icons.Default.Person, "nav_driver_profile")
        )
        UserRole.ADMIN -> listOf(
            NavItem(AppNavDestination.ADMIN_DASHBOARD, "Control HQ", Icons.Default.Dashboard, "nav_admin_dashboard"),
            NavItem(AppNavDestination.RIDE_HISTORY, "Global Rides", Icons.Default.FormatListNumbered, "nav_admin_rides")
        )
    }

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorderSlate)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_bottom_nav"),
        containerColor = HighDensitySurface,
        tonalElevation = 6.dp
    ) {
        items.forEach { item ->
            val isSelected = currentScreen == item.destination
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.destination) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (isSelected) HighDensityCyan else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        color = if (isSelected) HighDensityCyan else TextMuted,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = GlassCardBackground,
                    selectedIconColor = HighDensityCyan,
                    unselectedIconColor = TextMuted,
                    selectedTextColor = HighDensityCyan,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

