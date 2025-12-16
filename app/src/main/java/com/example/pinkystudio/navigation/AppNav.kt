package com.example.pinkystudio.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.pinkystudio.ui.screen.auth.LoginScreen
import com.example.pinkystudio.ui.screen.auth.RegisterScreen
import com.example.pinkystudio.ui.screen.admin.*
import com.example.pinkystudio.ui.screen.auth.ChangePasswordScreen
import com.example.pinkystudio.ui.screen.auth.ForgotPasswordScreen
import com.example.pinkystudio.ui.screen.user.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ConceptDetail : Screen("conceptDetail/{conceptId}") {
        fun createRoute(conceptId: String) = "conceptDetail/$conceptId"
    }
    object AccountDetail : Screen("accountdetail")
    object Favorite : Screen("favorite")
    object Booking : Screen("booking")
    object ChangePasswordScreen : Screen("changePassword")
    object ForgotPasswordScreen : Screen("forgotPasswordScreen")
    object PaymenScreen : Screen("payment_screen")
    object ConceptManager : Screen("admin/concept_manager")
    object TopicManager : Screen("admin/topic_manager")
    object BookingManager : Screen("admin/booking_manager")
    object UserManager : Screen("admin/user_manager")
    object BannerManager : Screen("admin/banner_manager")
    object Admin : Screen("admin/TrangChu")
    object Dashboard : Screen("dashboard")
    object ChatScreen : Screen("chat_screen/{chatId}") {
        fun createRoute(chatId: String) = "chat_screen/$chatId"
    }
}

@Composable
fun AppNav(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        composable(Screen.ChangePasswordScreen.route){
            ChangePasswordScreen(navController)
        }
        composable(Screen.ForgotPasswordScreen.route){
            ForgotPasswordScreen(navController)
        }
        composable(Screen.ConceptDetail.route) { backStackEntry ->
            val conceptId = backStackEntry.arguments?.getString("conceptId") ?: ""
            ConceptDetailScreen(navController, conceptId)
        }
        composable(Screen.Favorite.route) {
            FavoriteScreen(navController)
        }
        composable(Screen.Booking.route) {
            BookingScreen(navController)
        }
        composable("payment_screen/{conceptId}/{userName}/{userEmail}/{userPhone}") { backStackEntry ->
            val conceptId = backStackEntry.arguments?.getString("conceptId") ?: ""
            val userName = backStackEntry.arguments?.getString("userName") ?: ""
            val userEmail = backStackEntry.arguments?.getString("userEmail") ?: ""
            val userPhone = backStackEntry.arguments?.getString("userPhone") ?: ""
            PaymentScreen(navController, conceptId, userName, userEmail, userPhone)
        }
        composable(Screen.AccountDetail.route) {
            AccountDetailScreen(navController)
        }
        composable(Screen.UserManager.route) {
            UserManagerScreen(navController)
        }
        composable(Screen.ConceptManager.route) {
            ConceptManagerScreen(navController)
        }
        composable(Screen.TopicManager.route) {
            TopicManagerScreen(navController)
        }
        composable(Screen.BookingManager.route) {
            BookingManagerScreen(navController)
        }
        composable(Screen.BannerManager.route) {
            BannerManagerScreen(navController)
        }
        composable(Screen.Admin.route) {
            HomeAdminScreen(navController)
        }
        composable(Screen.ChatScreen.route) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            ChatScreen(navController, chatId)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController)
        }
    }
}
