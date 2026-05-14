package com.ksheerasagara.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ksheerasagara.app.ui.screens.AddCowScreen
import com.ksheerasagara.app.ui.screens.AddExpenseScreen
import com.ksheerasagara.app.ui.screens.AddIncomeScreen
import com.ksheerasagara.app.ui.screens.AnalyticsScreen
import com.ksheerasagara.app.ui.screens.CowDetailsScreen
import com.ksheerasagara.app.ui.screens.CowsScreen
import com.ksheerasagara.app.ui.screens.ExpenseListScreen
import com.ksheerasagara.app.ui.screens.FarmViewModel
import com.ksheerasagara.app.ui.screens.HelpScreen
import com.ksheerasagara.app.ui.screens.HomeScreen
import com.ksheerasagara.app.ui.screens.IncomeListScreen
import com.ksheerasagara.app.ui.screens.OnboardingScreen
import com.ksheerasagara.app.ui.screens.ReportsScreen
import com.ksheerasagara.app.ui.screens.SettingsScreen
import com.ksheerasagara.app.ui.screens.SplashScreen

object Routes {
    const val Splash = "splash"
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Cows = "cows"
    const val AddCow = "addCow"
    const val CowDetails = "cowDetails"
    const val AddIncome = "addIncome"
    const val Income = "income"
    const val AddExpense = "addExpense"
    const val Expense = "expense"
    const val Analytics = "analytics"
    const val Reports = "reports"
    const val Settings = "settings"
    const val Help = "help"
}

@Composable
fun KsheeraNavGraph() {
    val nav = rememberNavController()
    val vm: FarmViewModel = hiltViewModel()
    NavHost(navController = nav, startDestination = Routes.Splash) {
        composable(Routes.Splash) { SplashScreen { nav.navigate(Routes.Onboarding) { popUpTo(Routes.Splash) { inclusive = true } } } }
        composable(Routes.Onboarding) { OnboardingScreen { nav.navigate(Routes.Home) { popUpTo(Routes.Onboarding) { inclusive = true } } } }
        composable(Routes.Home) { HomeScreen(nav, vm) }
        composable(Routes.Cows) { CowsScreen(nav, vm) }
        composable(Routes.AddCow) { AddCowScreen(nav, vm) }
        composable("${Routes.CowDetails}/{id}") { CowDetailsScreen(nav, vm, it.arguments?.getString("id")?.toLongOrNull() ?: 0L) }
        composable(Routes.AddIncome) { AddIncomeScreen(nav, vm) }
        composable(Routes.Income) { IncomeListScreen(nav, vm) }
        composable(Routes.AddExpense) { AddExpenseScreen(nav, vm) }
        composable(Routes.Expense) { ExpenseListScreen(nav, vm) }
        composable(Routes.Analytics) { AnalyticsScreen(nav, vm) }
        composable(Routes.Reports) { ReportsScreen(nav, vm) }
        composable(Routes.Settings) { SettingsScreen(nav, vm) }
        composable(Routes.Help) { HelpScreen(nav) }
    }
}
