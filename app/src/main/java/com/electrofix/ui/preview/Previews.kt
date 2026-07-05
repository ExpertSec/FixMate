package com.electrofix.ui.preview

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Devices
import com.electrofix.navigation.Routes
import com.electrofix.ui.screens.customer.*
import com.electrofix.ui.screens.shared.*
import com.electrofix.ui.screens.technician.*
import com.electrofix.ui.theme.ElectroFixTheme

// ════════════════════════════════════════════════
//  SHARED
// ════════════════════════════════════════════════

@Preview(name = "Splash — Dark", showBackground = true, backgroundColor = 0xFF070E1A)
@Composable
private fun PreviewSplash() = ElectroFixTheme(darkTheme = true) {
    SplashScreen(onNavigate = {})
}

@Preview(name = "Role Select — Dark", showBackground = true)
@Composable
private fun PreviewRoleSelect() = ElectroFixTheme(darkTheme = true) {
    RoleSelectScreen(onCustomerSelected = {}, onTechnicianSelected = {})
}

@Preview(name = "Chat — Dark", showBackground = true)
@Composable
private fun PreviewChat() = ElectroFixTheme(darkTheme = true) {
    ChatScreen(orderId = "EFX-0091", isCustomer = true, onBack = {})
}

@Preview(name = "Notifications — Light", showBackground = true)
@Composable
private fun PreviewNotifications() = ElectroFixTheme(darkTheme = false) {
    NotificationsScreen(isCustomer = true, onBack = {})
}

// ════════════════════════════════════════════════
//  CUSTOMER
// ════════════════════════════════════════════════

@Preview(name = "Customer Home — Dark", showBackground = true)
@Composable
private fun PreviewCustomerHome() = ElectroFixTheme(darkTheme = true) {
    CustomerHomeScreen(
        onNewOrder = {}, onOrderClick = {}, onChatClick = {},
        onProfileClick = {}, onNotifClick = {}, onOrdersClick = {}
    )
}

@Preview(name = "Customer Home — Light", showBackground = true)
@Composable
private fun PreviewCustomerHomeLight() = ElectroFixTheme(darkTheme = false) {
    CustomerHomeScreen(
        onNewOrder = {}, onOrderClick = {}, onChatClick = {},
        onProfileClick = {}, onNotifClick = {}, onOrdersClick = {}
    )
}

@Preview(name = "New Order Form — Dark", showBackground = true)
@Composable
private fun PreviewNewOrder() = ElectroFixTheme(darkTheme = true) {
    CustomerNewOrderScreen(onSubmit = {}, onBack = {})
}

@Preview(name = "Tracking — Dark", showBackground = true)
@Composable
private fun PreviewTracking() = ElectroFixTheme(darkTheme = true) {
    CustomerTrackingScreen(orderId = "EFX-0091", onChatClick = {}, onRateClick = {}, onBack = {})
}

@Preview(name = "Rating — Dark", showBackground = true)
@Composable
private fun PreviewRating() = ElectroFixTheme(darkTheme = true) {
    CustomerRatingScreen(orderId = "EFX-0091", onDone = {}, onBack = {})
}

@Preview(name = "Orders List — Light", showBackground = true)
@Composable
private fun PreviewOrdersList() = ElectroFixTheme(darkTheme = false) {
    CustomerOrdersScreen(onOrderClick = {}, onBack = {})
}

@Preview(name = "Customer Profile — Dark", showBackground = true)
@Composable
private fun PreviewProfile() = ElectroFixTheme(darkTheme = true) {
    CustomerProfileScreen(isDarkTheme = true, onThemeToggle = {}, onPaymentClick = {}, onLogout = {}, onBack = {})
}

// ════════════════════════════════════════════════
//  TECHNICIAN
// ════════════════════════════════════════════════

@Preview(name = "Tech Home — Dark", showBackground = true)
@Composable
private fun PreviewTechHome() = ElectroFixTheme(darkTheme = true) {
    TechnicianHomeScreen(onOrderClick = {}, onQueueClick = {}, onNotifClick = {}, onProfileClick = {})
}

@Preview(name = "Tech Queue — Dark", showBackground = true)
@Composable
private fun PreviewTechQueue() = ElectroFixTheme(darkTheme = true) {
    TechnicianQueueScreen(onOrderClick = {}, onBack = {})
}

@Preview(name = "Tech Order Detail — Dark", showBackground = true)
@Composable
private fun PreviewTechOrderDetail() = ElectroFixTheme(darkTheme = true) {
    TechnicianOrderDetailScreen(orderId = "EFX-0091", onChatClick = {}, onBack = {})
}

@Preview(name = "Tech History — Dark", showBackground = true)
@Composable
private fun PreviewTechHistory() = ElectroFixTheme(darkTheme = true) {
    TechnicianHistoryScreen(onBack = {})
}

@Preview(name = "Tech Profile — Light", showBackground = true)
@Composable
private fun PreviewTechProfile() = ElectroFixTheme(darkTheme = false) {
    TechnicianProfileScreen(isDarkTheme = false, onThemeToggle = {}, onLogout = {}, onBack = {})
}

// ════════════════════════════════════════════════
//  TABLET PREVIEWS (Pixel Tablet / Nexus 10)
// ════════════════════════════════════════════════

@Preview(name = "Customer Home — Tablet", device = Devices.PIXEL_TABLET, showBackground = true)
@Composable
private fun PreviewCustomerHomeTablet() = ElectroFixTheme(darkTheme = true) {
    CustomerHomeScreen(
        onNewOrder = {}, onOrderClick = {}, onChatClick = {},
        onProfileClick = {}, onNotifClick = {}, onOrdersClick = {}
    )
}

@Preview(name = "Tech Home — Tablet", device = Devices.PIXEL_TABLET, showBackground = true)
@Composable
private fun PreviewTechHomeTablet() = ElectroFixTheme(darkTheme = true) {
    TechnicianHomeScreen(onOrderClick = {}, onQueueClick = {}, onNotifClick = {}, onProfileClick = {})
}
