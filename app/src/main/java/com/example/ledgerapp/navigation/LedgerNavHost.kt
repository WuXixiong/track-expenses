package com.example.ledgerapp.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ledgerapp.ui.screen.autoimportreview.AutoImportReviewScreen
import com.example.ledgerapp.ui.screen.home.HomeScreen
import com.example.ledgerapp.ui.screen.settings.SettingsScreen
import com.example.ledgerapp.ui.screen.stats.StatsScreen
import com.example.ledgerapp.ui.screen.transaction.AddTransactionScreen
import com.example.ledgerapp.ui.screen.transactions.TransactionsScreen

@Composable
fun LedgerAppRoot() {
    val navController = rememberNavController()
    val backStackEntry = navController.currentBackStackEntryAsState().value
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomDestinations.forEach { destination ->
                    val selected = currentDestination
                        ?.hierarchy
                        ?.any { it.route == destination.route } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label,
                            )
                        },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen(
                    onViewAllTransactions = {
                        navController.navigate(AppDestination.Transactions.route)
                    },
                    onEditTransaction = { transactionId ->
                        navController.navigate(AppDestination.EditTransaction.createRoute(transactionId))
                    },
                )
            }
            composable(AppDestination.Transactions.route) {
                TransactionsScreen(
                    onEditTransaction = { transactionId ->
                        navController.navigate(AppDestination.EditTransaction.createRoute(transactionId))
                    },
                )
            }
            composable(AppDestination.Add.route) {
                AddTransactionScreen()
            }
            composable(
                route = AppDestination.EditTransaction.route,
                arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
            ) {
                AddTransactionScreen()
            }
            composable(AppDestination.Stats.route) {
                StatsScreen()
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen(
                    onOpenAutoImportReview = {
                        navController.navigate(AppDestination.AutoImportReview.route)
                    },
                )
            }
            composable(AppDestination.AutoImportReview.route) {
                AutoImportReviewScreen(
                    onEditTransaction = { transactionId ->
                        navController.navigate(AppDestination.EditTransaction.createRoute(transactionId))
                    },
                )
            }
        }
    }
}
