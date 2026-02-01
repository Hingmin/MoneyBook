package com.example.moneybook.ui.screen.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneybook.ui.screen.CalendarScreen
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import com.example.moneybook.ui.model.TxKind
import com.example.moneybook.ui.model.TxUi

@Composable
fun CalendarWithListScreen(
    modifier: Modifier = Modifier,
    month: YearMonth,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    transactions: List<TxUi>
) {
    // ✅ 공용 거래 리스트를 날짜별로 그룹핑
    val txByDate = remember(transactions) { transactions.groupBy { it.date } }

    val list = txByDate[selectedDate].orEmpty()
    val incomeSum = list.filter { it.kind == TxKind.INCOME }.sumOf { it.amount }
    val expenseSum = list.filter { it.kind == TxKind.EXPENSE }.sumOf { it.amount }

// ✅ 달력 칸에 날짜별 합계 표시용
    val dailyExpense = remember(txByDate) {
        txByDate.mapValues { (_, items) ->
            items.filter { it.kind == TxKind.EXPENSE }.sumOf { it.amount }
        }
    }
    val dailyIncome = remember(txByDate) {
        txByDate.mapValues { (_, items) ->
            items.filter { it.kind == TxKind.INCOME }.sumOf { it.amount }
        }
    }


    Column(modifier = modifier.fillMaxSize()) {
        // ✅ 위: 달력
        CalendarScreen(
            modifier = Modifier.fillMaxWidth(),
            month = month,
            selectedDate = selectedDate,
            onSelectDate = onSelectDate,
            dailyExpense = dailyExpense,
            dailyIncome = dailyIncome
        )

        Divider()

        // ✅ 선택 날짜 요약
        val dateFmt = remember { DateTimeFormatter.ofPattern("M월 d일 (E)", java.util.Locale.KOREAN) }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(selectedDate.format(dateFmt), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Row {
                AssistChip(
                    onClick = {},
                    label = { Text("수입 ${formatWon(incomeSum)}") }
                )
                Spacer(Modifier.width(8.dp))
                AssistChip(
                    onClick = {},
                    label = { Text("지출 ${formatWon(expenseSum)}") }
                )
            }
        }

        // ✅ 아래: 선택 날짜 거래 리스트
        if (list.isEmpty()) {
            Text(
                text = "이 날짜에 거래가 없어요.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(list, key = { it.id }) { tx ->
                    TxRow(tx = tx)
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun TxRow(tx: TxUi) {
    val sign = when (tx.kind) {
        TxKind.INCOME -> "+"
        TxKind.EXPENSE -> "-"
        TxKind.TRANSFER -> "↔"
    }
    val title = when (tx.kind) {
        TxKind.TRANSFER -> "이체"
        else -> tx.category
    }

    ListItem(
        headlineContent = { Text("$title · ${tx.method}") },
        supportingContent = { if (tx.memo.isNotBlank()) Text(tx.memo) },
        trailingContent = { Text("$sign${formatWon(tx.amount)}") }
    )
}

private fun formatWon(value: Long): String {
    // 간단: 12345 -> 12,345원
    val s = java.text.NumberFormat.getNumberInstance(java.util.Locale.KOREA).format(value)
    return "${s}원"
}
