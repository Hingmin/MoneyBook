package com.example.moneybook.ui.screen.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.moneybook.ui.model.TxKind
import com.example.moneybook.ui.model.TxUi



data class TxUi(
    val id: Long,
    val kind: TxKind,
    val amount: Long,
    val date: LocalDate,
    val category: String,
    val method: String,
    val memo: String = ""
)

private fun fakeAllTx(today: LocalDate): List<TxUi> {
    fun e(id: Long, date: LocalDate, amt: Long, cat: String, method: String, memo: String = "") =
        TxUi(id, TxKind.EXPENSE, amt, date, cat, method, memo)
    fun i(id: Long, date: LocalDate, amt: Long, cat: String, method: String, memo: String = "") =
        TxUi(id, TxKind.INCOME, amt, date, cat, method, memo)
    fun t(id: Long, date: LocalDate, amt: Long, memo: String = "") =
        TxUi(id, TxKind.TRANSFER, amt, date, "이체", "계좌", memo)

    val d1 = today
    val d2 = today.minusDays(1)
    val d3 = today.minusDays(2)
    val d4 = today.minusDays(3)

    return listOf(
        e(1, d1, 12000, "식비", "카카오페이", "점심"),
        e(2, d1, 4500, "교통", "현금", "버스"),
        i(3, d1, 2500000, "월급", "계좌", "급여"),
        e(4, d2, 18000, "문화", "신용카드", "영화"),
        t(5, d2, 300000, "주계좌 → 적금"),
        e(6, d3, 9200, "카페", "체크카드", "아메리카노"),
        e(7, d4, 56000, "쇼핑", "신용카드", "옷"),
    ).sortedWith(compareByDescending<TxUi> { it.date }.thenByDescending { it.id })
}

private sealed class ListRow {
    data class Header(val date: LocalDate) : ListRow()
    data class Item(val tx: TxUi) : ListRow()
}

@Composable
fun TransactionsListScreen(
    modifier: Modifier = Modifier,
    transactions: List<TxUi>
) {
    val data = transactions

    // 날짜별 그룹핑 → Header + Item 형태로 펼치기
    val rows = remember(data) {
        val grouped = data.groupBy { it.date }
            .toSortedMap(compareByDescending { it })

        buildList {
            grouped.forEach { (date, items) ->
                add(ListRow.Header(date))
                items.forEach { add(ListRow.Item(it)) }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        items(rows) { row ->
            when (row) {
                is ListRow.Header -> DateHeader(row.date)
                is ListRow.Item -> {
                    TxRow(row.tx)
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun DateHeader(date: LocalDate) {
    val fmt = remember { DateTimeFormatter.ofPattern("M월 d일 (E)", java.util.Locale.KOREAN) }
    Text(
        text = date.format(fmt),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        style = MaterialTheme.typography.titleSmall
    )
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
    val s = java.text.NumberFormat.getNumberInstance(java.util.Locale.KOREA).format(value)
    return "${s}원"
}
