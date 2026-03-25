package com.example.ledgerapp.ui.screen.stats.model

data class StatsUiState(
    val monthTitle: String = "本月统计",
    val totalExpenseInCents: Long = 0,
    val categoryItems: List<CategoryStatsItem> = emptyList(),
    val dailyItems: List<DailyStatsItem> = emptyList(),
) {
    val hasData: Boolean
        get() = totalExpenseInCents > 0 || categoryItems.isNotEmpty() || dailyItems.isNotEmpty()
}

data class CategoryStatsItem(
    val categoryName: String,
    val amountInCents: Long,
    val percent: Int,
)

data class DailyStatsItem(
    val label: String,
    val amountInCents: Long,
    val fraction: Float,
)
