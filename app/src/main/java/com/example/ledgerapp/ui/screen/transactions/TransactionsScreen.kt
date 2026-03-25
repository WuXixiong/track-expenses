package com.example.ledgerapp.ui.screen.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.data.local.model.TransactionListItem
import com.example.ledgerapp.ui.screen.transactions.model.CategoryFilterOption
import com.example.ledgerapp.ui.screen.transactions.viewmodel.TransactionsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsScreen(
    onEditTransaction: (Long) -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel(),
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
            MonthSwitcher(
                monthTitle = uiState.monthTitle,
                onPreviousMonth = viewModel::showPreviousMonth,
                onNextMonth = viewModel::showNextMonth,
            )
        }
        item {
            CategoryFilterRow(
                options = uiState.categoryOptions,
                selectedCategoryId = uiState.selectedCategoryId,
                onSelected = viewModel::onCategorySelected,
            )
        }
        item {
            Text(
                text = "共 ${uiState.transactions.size} 笔记录",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (uiState.transactions.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "当前筛选条件下还没有记录。",
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(uiState.transactions, key = { it.id }) { item ->
            TransactionCard(
                item = item,
                onEditTransaction = onEditTransaction,
                onDeleteTransaction = viewModel::deleteTransaction,
            )
        }
    }
}

@Composable
private fun MonthSwitcher(
    monthTitle: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onPreviousMonth) {
                Text("上一月")
            }
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = onNextMonth) {
                Text("下一月")
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    options: List<CategoryFilterOption>,
    selectedCategoryId: Long?,
    onSelected: (Long?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "分类筛选", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options, key = { it.id ?: Long.MIN_VALUE }) { option ->
                FilterChip(
                    selected = option.id == selectedCategoryId,
                    onClick = { onSelected(option.id) },
                    label = { Text(option.label) },
                )
            }
        }
    }
}

@Composable
private fun TransactionCard(
    item: TransactionListItem,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
) {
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
                TextButton(onClick = { onDeleteTransaction(item.id) }) {
                    Text("删除")
                }
            }
        }
    }
}

private fun formatOccurredAt(timestamp: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}