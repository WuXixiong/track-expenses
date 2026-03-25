package com.example.ledgerapp.ui.screen.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.ui.screen.stats.model.CategoryStatsItem
import com.example.ledgerapp.ui.screen.stats.model.DailyStatsItem
import com.example.ledgerapp.ui.screen.stats.viewmodel.StatsViewModel

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text(text = uiState.monthTitle, style = MaterialTheme.typography.headlineSmall)
        }
        item {
            StatsSummaryCard(totalExpenseInCents = uiState.totalExpenseInCents)
        }
        item {
            if (uiState.hasData) {
                CategoryBreakdownCard(items = uiState.categoryItems)
            } else {
                EmptyStatsCard()
            }
        }
        item {
            DailyTrendCard(items = uiState.dailyItems)
        }
    }
}

@Composable
private fun StatsSummaryCard(
    totalExpenseInCents: Long,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "本月总支出", style = MaterialTheme.typography.titleMedium)
            Text(
                text = formatCents(totalExpenseInCents),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(text = "以下内容按本月支出数据实时聚合", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CategoryBreakdownCard(items: List<CategoryStatsItem>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "分类支出占比", style = MaterialTheme.typography.titleMedium)
            items.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${item.categoryName} · ${formatCents(item.amountInCents)} · ${item.percent}%",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    LinearProgressIndicator(
                        progress = { item.percent.coerceAtMost(100).toFloat() / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyTrendCard(items: List<DailyStatsItem>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "每日支出趋势", style = MaterialTheme.typography.titleMedium)
            if (items.isEmpty()) {
                Text(text = "本月还没有可统计的支出数据", style = MaterialTheme.typography.bodyMedium)
            } else {
                items.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${item.label} · ${formatCents(item.amountInCents)}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        LinearProgressIndicator(
                            progress = { item.fraction.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStatsCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "分类支出占比", style = MaterialTheme.typography.titleMedium)
            Text(text = "本月还没有可统计的支出数据", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
