package com.example.moneybook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth

data class CalendarDay(
    val date: LocalDate?, // null이면 빈칸
    val isToday: Boolean
)

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    month: YearMonth,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    // 나중에 Room 집계 붙일 자리 (날짜별 지출/수입)
    dailyExpense: Map<LocalDate, Long> = emptyMap(),
    dailyIncome: Map<LocalDate, Long> = emptyMap(),
) {
    val days = remember(month) { buildMonthGridSundayStart(month) }

    Column(modifier = modifier.fillMaxSize()) {

        // ✅ 요일 라벨 (일~토)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            val labels = listOf("일", "월", "화", "수", "목", "금", "토")
            labels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Divider()

        // ✅ 달력 그리드 (7열)
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(days) { day ->
                CalendarDayCell(
                    day = day,
                    selected = (day.date == selectedDate),
                    expense = day.date?.let { dailyExpense[it] } ?: 0L,
                    income = day.date?.let { dailyIncome[it] } ?: 0L,
                    onClick = { d -> onSelectDate(d) }
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    selected: Boolean,
    expense: Long,
    income: Long,
    onClick: (LocalDate) -> Unit
) {
    val boxModifier = Modifier
        .aspectRatio(1f) // 정사각
        .padding(2.dp)

    // 빈칸
    if (day.date == null) {
        Box(boxModifier)
        return
    }

    val bg = when {
        selected -> MaterialTheme.colorScheme.primaryContainer
        day.isToday -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = boxModifier.clickable { onClick(day.date) },
        tonalElevation = if (selected) 2.dp else 0.dp,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(6.dp)
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.weight(1f))

            // 금액 표시(나중에 Room 붙이면 여기 자동으로 채워짐)
            if (income > 0) {
                Text(
                    text = "+${formatWonShort(income)}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (expense > 0) {
                Text(
                    text = "-${formatWonShort(expense)}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

/**
 * ✅ 일요일 시작 달력 그리드 생성
 * - LocalDate.dayOfWeek.value: Mon=1 ... Sun=7
 * - leadingBlanks는 Sun(7)->0, Mon(1)->1, ... Sat(6)->6 로 맞춤
 */
private fun buildMonthGridSundayStart(month: YearMonth): List<CalendarDay> {
    val first = month.atDay(1)
    val lastDay = month.lengthOfMonth()
    val today = LocalDate.now()

    val firstDow = first.dayOfWeek.value
    val leadingBlanks = (firstDow % 7) // ✅ Sunday start

    val result = ArrayList<CalendarDay>(42)

    repeat(leadingBlanks) {
        result.add(CalendarDay(date = null, isToday = false))
    }

    for (d in 1..lastDay) {
        val date = month.atDay(d)
        result.add(CalendarDay(date = date, isToday = (date == today)))
    }

    while (result.size % 7 != 0) {
        result.add(CalendarDay(date = null, isToday = false))
    }

    return result
}

// 간단한 원 단위 축약 표기(예: 12500 -> 1.2만)
private fun formatWonShort(value: Long): String {
    val abs = kotlin.math.abs(value)
    return when {
        abs >= 100_000_000L -> "${(value / 10_000_000L) / 10.0}억"
        abs >= 10_000L -> "${(value / 1_000L) / 10.0}만"
        else -> value.toString()
    }
}
