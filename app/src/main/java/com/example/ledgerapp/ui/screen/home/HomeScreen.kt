package com.example.ledgerapp.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.ui.screen.home.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onViewAllTransactions: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
    ) {
        item {
            SummaryCard(
                title = "本月支出",
                value = formatCents(uiState.monthlyExpenseInCents),
                subtitle = "当前来自本月真实汇总",
            )
        }
        item {
            SummaryCard(
                title = "本月收入",
                value = formatCents(uiState.monthlyIncomeInCents),
                subtitle = "当前来自本月真实汇总",
            )
        }
        item {
            BudgetCard(
                budgetInCents = uiState.monthlyBudgetInCents,
                budgetUsagePercent = uiState.budgetUsagePercent,
                budgetMessage = uiState.budgetMessage,
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "最近记账",
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onViewAllTransactions) {
                    Text("查看全部")
                }
            }
        }
        if (uiState.recentTransactions.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "还没有记账，先去“记账”页新增一笔。",
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(uiState.recentTransactions, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.note?.takeIf { it.isNotBlank() } ?: item.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = formatOccurredAt(item.occurredAt),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = if (item.type == TransactionType.EXPENSE) {
                            "-${formatCents(item.amountInCents)}"
                        } else {
                            "+${formatCents(item.amountInCents)}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onEditTransaction(item.id) }) {
                            Text("编辑")
                        }
                        TextButton(onClick = { viewModel.deleteTransaction(item.id) }) {
                            Text("删除")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetCard(
    budgetInCents: Long,
    budgetUsagePercent: Int?,
    budgetMessage: String,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "本月预算", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (budgetInCents > 0) formatCents(budgetInCents) else "未设置",
                style = MaterialTheme.typography.headlineMedium,
            )
            budgetUsagePercent?.let { percent ->
                LinearProgressIndicator(
                    progress = { percent.coerceAtMost(100).toFloat() / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "预算使用 $percent%",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(text = budgetMessage, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    subtitle: String,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = value, style = MaterialTheme.typography.headlineMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun formatOccurredAt(timestamp: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}
