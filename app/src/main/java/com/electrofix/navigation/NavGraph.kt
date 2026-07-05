package com.electrofix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.electrofix.data.model.UserRole
import com.electrofix.ui.screens.customer.*
import com.electrofix.ui.screens.shared.*
import com.electrofix.ui.screens.technician.*

// ── Route constants ───────────────────────────────────────

object Routes {
    // Auth
    const val SPLASH         = "splash"
    const val ROLE_SELECT    = "role_select"
    const val LOGIN          = "login/{role}"
    const val REGISTER       = "register/{role}"

    // Customer
    const val CUSTOMER_HOME      = "customer/home"
    const val CUSTOMER_ORDERS    = "customer/orders"
    const val CUSTOMER_NEW_ORDER = "customer/new_order"
    const val CUSTOMER_TRACKING  = "customer/tracking/{orderId}"
    const val CUSTOMER_CHAT      = "customer/chat/{orderId}"
    const val CUSTOMER_RATING    = "customer/rating/{orderId}"
    const val CUSTOMER_PROFILE   = "customer/profile"
    const val CUSTOMER_NOTIFICATIONS = "customer/notifications"
    const val CUSTOMER_PAYMENT_METHODS = "customer/payment_methods"

    // Technician
    const val TECH_HOME        = "technician/home"
    const val TECH_QUEUE       = "technician/queue"
    const val TECH_ORDER_DETAIL = "technician/order/{orderId}"
    const val TECH_CHAT        = "technician/chat/{orderId}"
    const val TECH_HISTORY     = "technician/history"
    const val TECH_PROFILE     = "technician/profile"
    const val TECH_NOTIFICATIONS = "technician/notifications"

    // Helpers to build routes with args
    fun login(role: UserRole) = "login/${role.name}"
    fun register(role: UserRole) = "register/${role.name}"
    fun customerTracking(orderId: String) = "customer/tracking/$orderId"
    fun customerChat(orderId: String) = "customer/chat/$orderId"
    fun customerRating(orderId: String) = "customer/rating/$orderId"
    fun techOrderDetail(orderId: String) = "technician/order/$orderId"
    fun techChat(orderId: String) = "technician/chat/$orderId"
}

// ── NavGraph ──────────────────────────────────────────────

@Composable
fun ElectroFixNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    NavHost(
        navController    = navController,
        startDestination = startDestination
    ) {
        // ── Auth ─────────────────────────────────────────
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigate = { navController.navigate(Routes.ROLE_SELECT) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }}
            )
        }

        composable(Routes.ROLE_SELECT) {
            RoleSelectScreen(
                onCustomerSelected    = { navController.navigate(Routes.login(UserRole.CUSTOMER)) },
                onTechnicianSelected  = { navController.navigate(Routes.login(UserRole.TECHNICIAN)) }
            )
        }

        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStack ->
            val role = UserRole.valueOf(backStack.arguments?.getString("role") ?: "CUSTOMER")
            LoginScreen(
                role       = role,
                onLogin    = {
                    val dest = if (role == UserRole.CUSTOMER) Routes.CUSTOMER_HOME else Routes.TECH_HOME
                    navController.navigate(dest) {
                        popUpTo(Routes.ROLE_SELECT) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Routes.register(role)) },
                onBack     = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.REGISTER,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStack ->
            val role = UserRole.valueOf(backStack.arguments?.getString("role") ?: "CUSTOMER")
            RegisterScreen(
                role    = role,
                onDone  = { navController.navigate(Routes.login(role)) { popUpTo(Routes.REGISTER) { inclusive = true } } },
                onBack  = { navController.popBackStack() }
            )
        }

        // ── Customer ──────────────────────────────────────
        composable(Routes.CUSTOMER_HOME) {
            CustomerHomeScreen(
                onNewOrder        = { navController.navigate(Routes.CUSTOMER_NEW_ORDER) },
                onOrderClick      = { navController.navigate(Routes.customerTracking(it)) },
                onChatClick       = { navController.navigate(Routes.customerChat(it)) },
                onProfileClick    = { navController.navigate(Routes.CUSTOMER_PROFILE) },
                onNotifClick      = { navController.navigate(Routes.CUSTOMER_NOTIFICATIONS) },
                onOrdersClick     = { navController.navigate(Routes.CUSTOMER_ORDERS) }
            )
        }

        composable(Routes.CUSTOMER_ORDERS) {
            CustomerOrdersScreen(
                onOrderClick = { navController.navigate(Routes.customerTracking(it)) },
                onBack       = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOMER_NEW_ORDER) {
            CustomerNewOrderScreen(
                onSubmit = { orderId ->
                    navController.navigate(Routes.customerTracking(orderId)) {
                        popUpTo(Routes.CUSTOMER_NEW_ORDER) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CUSTOMER_TRACKING,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            CustomerTrackingScreen(
                orderId    = orderId,
                onChatClick = { navController.navigate(Routes.customerChat(orderId)) },
                onRateClick  = { navController.navigate(Routes.customerRating(orderId)) },
                onBack       = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CUSTOMER_CHAT,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            ChatScreen(
                orderId      = orderId,
                isCustomer   = true,
                onBack       = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CUSTOMER_RATING,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            CustomerRatingScreen(
                orderId  = orderId,
                onDone   = { navController.navigate(Routes.CUSTOMER_HOME) {
                    popUpTo(Routes.CUSTOMER_HOME) { inclusive = true }
                }},
                onBack   = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOMER_PROFILE) {
            CustomerProfileScreen(
                isDarkTheme   = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onPaymentClick = { navController.navigate(Routes.CUSTOMER_PAYMENT_METHODS) },
                onLogout      = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOMER_PAYMENT_METHODS) {
            CustomerPaymentMethodsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CUSTOMER_NOTIFICATIONS) {
            NotificationsScreen(
                isCustomer = true,
                onBack     = { navController.popBackStack() }
            )
        }

        // ── Technician ────────────────────────────────────
        composable(Routes.TECH_HOME) {
            TechnicianHomeScreen(
                onOrderClick   = { navController.navigate(Routes.techOrderDetail(it)) },
                onQueueClick   = { navController.navigate(Routes.TECH_QUEUE) },
                onNotifClick   = { navController.navigate(Routes.TECH_NOTIFICATIONS) },
                onProfileClick = { navController.navigate(Routes.TECH_PROFILE) },
                onChatClick    = { navController.navigate(Routes.techChat(it)) }
            )
        }

        composable(Routes.TECH_QUEUE) {
            TechnicianQueueScreen(
                onOrderClick = { navController.navigate(Routes.techOrderDetail(it)) },
                onBack       = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TECH_ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            TechnicianOrderDetailScreen(
                orderId    = orderId,
                onChatClick = { navController.navigate(Routes.techChat(orderId)) },
                onBack      = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TECH_CHAT,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            ChatScreen(
                orderId    = orderId,
                isCustomer = false,
                onBack     = { navController.popBackStack() }
            )
        }

        composable(Routes.TECH_HISTORY) {
            TechnicianHistoryScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.TECH_PROFILE) {
            TechnicianProfileScreen(
                isDarkTheme   = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onLogout      = {
                    navController.navigate(Routes.SPLASH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TECH_NOTIFICATIONS) {
            NotificationsScreen(
                isCustomer = false,
                onBack     = { navController.popBackStack() }
            )
        }
    }
}
