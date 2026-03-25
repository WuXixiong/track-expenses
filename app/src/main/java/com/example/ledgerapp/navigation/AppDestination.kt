package com.example.ledgerapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Home : AppDestination("home", "首页", Icons.Default.Home)
    data object Transactions : AppDestination("transactions", "明细", Icons.Default.Home)
    data object AutoImportReview : AppDestination("autoImportReview", "自动导入审核", Icons.Default.Settings)
    data object Add : AppDestination("add", "记账", Icons.Default.AddCircle)
    data object EditTransaction : AppDestination("editTransaction/{transactionId}", "编辑记账", Icons.Default.AddCircle) {
        fun createRoute(transactionId: Long): String = "editTransaction/$transactionId"
    }
    data object Stats : AppDestination("stats", "统计", Icons.Default.BarChart)
    data object Settings : AppDestination("settings", "设置", Icons.Default.Settings)
}

val bottomDestinations = listOf(
    AppDestination.Home,
    AppDestination.Add,
    AppDestination.Stats,
    AppDestination.Settings,
)
