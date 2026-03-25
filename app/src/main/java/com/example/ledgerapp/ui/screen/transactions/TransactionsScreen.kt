package com.example.ledgerapp.ui.screen.transactions

import android.app.DatePickerDialog
import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.data.local.model.TransactionListItem
import com.example.ledgerapp.ui.screen.transactions.model.CategoryFilterOption
import com.example.ledgerapp.ui.screen.transactions.model.TransactionsUiState
import com.example.ledgerapp.ui.screen.transactions.viewmodel.TransactionsViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun TransactionsScreen(
    onEditTransaction: (Long) -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val groupedTransactions = uiState.transactions.groupByDay()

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
            TypeFilterRow(
                selectedType = uiState.selectedType,
                onSelected = viewModel::onTypeSelected,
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
            DateRangeFilterCard(
                uiState = uiState,
                onPickStartDate = {
                    showDatePicker(
                        context = context,
                        initialDateMillis = uiState.startDateMillis ?: uiState.monthStartAt,
                        minDateMillis = uiState.monthStartAt,
                        maxDateMillis = uiState.monthEndAtExclusive - DAY_IN_MILLIS,
                        onDateSelected = viewModel::onStartDateSelected,
                    )
                },
                onPickEndDate = {
                    showDatePicker(
                        context = context,
                        initialDateMillis = uiState.endDateMillis ?: (uiState.monthEndAtExclusive - DAY_IN_MILLIS),
                        minDateMillis = uiState.monthStartAt,
                        maxDateMillis = uiState.monthEndAtExclusive - DAY_IN_MILLIS,
                        onDateSelected = viewModel::onEndDateSelected,
                    )
                },
                onResetRange = viewModel::resetDateRange,
            )
        }
        item {
            Text(
                text = "共 ${uiState.totalCount} 笔记录，按天分组展示",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (groupedTransactions.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "当前筛选条件下还没有记录。",
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(groupedTransactions, key = { it.dayStart }) { group ->
            DayGroupSection(
                group = group,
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
private fun TypeFilterRow(
    selectedType: String?,
    onSelected: (String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "收支筛选", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { onSelected(null) },
                    label = { Text("全部") },
                )
            }
            item {
                FilterChip(
                    selected = selectedType == TransactionType.EXPENSE,
                    onClick = { onSelected(TransactionType.EXPENSE) },
                    label = { Text("仅支出") },
                )
            }
            item {
                FilterChip(
                    selected = selectedType == TransactionType.INCOME,
                    onClick = { onSelected(TransactionType.INCOME) },
                    label = { Text("仅收入") },
                )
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
private fun DateRangeFilterCard(
    uiState: TransactionsUiState,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    onResetRange: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "日期范围", style = MaterialTheme.typography.titleMedium)
            Text(
                text = buildDateRangeSummary(uiState),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onPickStartDate) {
                    Text("开始：${formatDate(uiState.startDateMillis ?: uiState.monthStartAt)}")
                }
                TextButton(onClick = onPickEndDate) {
                    Text("结束：${formatDate(uiState.endDateMillis ?: (uiState.monthEndAtExclusive - DAY_IN_MILLIS))}")
                }
            }
            TextButton(onClick = onResetRange) {
                Text("重置为整月")
            }
        }
    }
}

@Composable
private fun DayGroupSection(
    group: DayGroup,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = group.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = group.summary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            group.transactions.forEach { item ->
                TransactionCard(
                    item = item,
                    onEditTransaction = onEditTransaction,
                    onDeleteTransaction = onDeleteTransaction,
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
    return DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()))
}

private fun formatDayHeader(timestamp: Long): String {
    return DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        .withLocale(Locale.getDefault())
        .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate())
}

private fun formatDate(timestamp: Long): String {
    return DateTimeFormatter.ofPattern("MM-dd", Locale.getDefault())
        .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate())
}

private fun startOfLocalDay(timestamp: Long): Long {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

private fun List<TransactionListItem>.groupByDay(): List<DayGroup> {
    return groupBy { startOfLocalDay(it.occurredAt) }
        .toSortedMap(compareByDescending { it })
        .map { (dayStart, items) ->
            val expense = items.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountInCents }
            val income = items.filter { it.type == TransactionType.INCOME }.sumOf { it.amountInCents }

            DayGroup(
                dayStart = dayStart,
                label = formatDayHeader(dayStart),
                summary = "支出 ${formatCents(expense)} · 收入 ${formatCents(income)} · ${items.size} 笔",
                transactions = items,
            )
        }
}

private fun buildDateRangeSummary(uiState: TransactionsUiState): String {
    val start = uiState.startDateMillis ?: uiState.monthStartAt
    val end = uiState.endDateMillis ?: (uiState.monthEndAtExclusive - DAY_IN_MILLIS)
    return "当前范围：${formatDate(start)} 至 ${formatDate(end)}"
}

private fun showDatePicker(
    context: Context,
    initialDateMillis: Long,
    minDateMillis: Long,
    maxDateMillis: Long,
    onDateSelected: (Long) -> Unit,
) {
    val initialDate = Instant.ofEpochMilli(initialDateMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selectedMillis = java.time.LocalDate.of(year, month + 1, dayOfMonth)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            onDateSelected(selectedMillis)
        },
        initialDate.year,
        initialDate.monthValue - 1,
        initialDate.dayOfMonth,
    ).apply {
        datePicker.minDate = minDateMillis
        datePicker.maxDate = maxDateMillis
    }.show()
}

private data class DayGroup(
    val dayStart: Long,
    val label: String,
    val summary: String,
    val transactions: List<TransactionListItem>,
)

private const val DAY_IN_MILLIS = 86_400_000L
