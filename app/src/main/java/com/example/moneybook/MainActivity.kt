package com.example.moneybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.moneybook.ui.model.TxKind
import com.example.moneybook.ui.model.TxUi
import com.example.moneybook.ui.screen.calendar.CalendarWithListScreen
import com.example.moneybook.ui.screen.transactions.TransactionsListScreen
import com.example.moneybook.ui.theme.MoneyBookTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import androidx.compose.ui.unit.dp



private enum class MainTab { LIST, CALENDAR, STATS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoneyBookTheme {
                MoneyBookApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyBookApp() {
    val today = LocalDate.now()
    var transactions by remember {
        mutableStateOf(
            listOf(
                TxUi(1, TxKind.EXPENSE, 12000, today, "식비", "카카오페이", "점심"),
                TxUi(2, TxKind.EXPENSE, 4500,  today, "교통", "현금", "버스"),
                TxUi(3, TxKind.INCOME, 2500000, today, "월급", "계좌", "급여"),
                TxUi(4, TxKind.EXPENSE, 18000, today.minusDays(1), "문화", "신용카드", "영화"),
                TxUi(5, TxKind.TRANSFER, 300000, today.minusDays(1), "이체", "계좌", "주계좌 → 적금"),
            )
        )
    }

    var showAddSheet by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableStateOf(MainTab.LIST) }
    var showSettings by remember { mutableStateOf(false) } // 설정 화면 표시 여부

    // ✅ 달력용 상태 (TopAppBar에서 월 이동)
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val monthTitleFmt = remember { DateTimeFormatter.ofPattern("yyyy년 M월") }

    // 설정 화면이 열리면 bottom tab 대신 설정 화면을 보여주는 방식
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // ✅ 가운데에 "MoneyBook · 2026년 1월"
                    val monthText = if (!showSettings && selectedTab == MainTab.CALENDAR) {
                        month.atDay(1).format(monthTitleFmt)
                    } else ""
                    Text(
                        text = if (monthText.isNotBlank()) "MB · $monthText" else "MB"
                    )
                },
                navigationIcon = {
                    // ✅ 달력 탭일 때만 "이전 달" 화살표
                    if (!showSettings && selectedTab == MainTab.CALENDAR) {
                        IconButton(onClick = { month = month.minusMonths(1) }) {
                            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "이전 달")
                        }
                    }
                },
                actions = {
                    // ✅ 달력 탭일 때만 "다음 달" 화살표
                    if (!showSettings && selectedTab == MainTab.CALENDAR) {
                        IconButton(onClick = { month = month.plusMonths(1) }) {
                            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "다음 달")
                        }
                    }

                    // ✅ 설정 버튼은 항상 오른쪽
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "설정")
                    }
                }
            )
        },
        bottomBar = {
            // 설정 화면에서는 하단 탭 숨기고 싶으면 if로 감싸면 됨
            if (!showSettings) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == MainTab.LIST,
                        onClick = { selectedTab = MainTab.LIST },
                        icon = { Icon(Icons.Filled.List, contentDescription = "목록") },
                        label = { Text("목록") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == MainTab.CALENDAR,
                        onClick = { selectedTab = MainTab.CALENDAR },
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = "달력") },
                        label = { Text("달력") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == MainTab.STATS,
                        onClick = { selectedTab = MainTab.STATS },
                        icon = { Icon(Icons.Filled.PieChart, contentDescription = "통계") },
                        label = { Text("통계") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (!showSettings && (selectedTab == MainTab.LIST || selectedTab == MainTab.CALENDAR)) {
                FloatingActionButton(onClick = { showAddSheet = true }) {
                    Text("+")
                }
            }
        }

    ) { innerPadding ->
        if (showSettings) {
            SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                onClose = { showSettings = false }
            )
        } else {
            when (selectedTab) {
                MainTab.LIST ->
                    TransactionsListScreen(
                        modifier = Modifier.padding(innerPadding),
                        transactions = transactions
                    )

                MainTab.CALENDAR ->
                    CalendarWithListScreen(
                        modifier = Modifier.padding(innerPadding),
                        month = month,
                        selectedDate = selectedDate,
                        onSelectDate = { selectedDate = it },
                        transactions = transactions
                    )

                MainTab.STATS -> Text("통계 화면", modifier = Modifier.padding(innerPadding))
            }
        }
    }
    if (showAddSheet) {
        AddTransactionSheet(
            defaultDate = selectedDate,
            onDismiss = { showAddSheet = false },
            onSave = { kind, amount, date, category, method, memo ->
                val nextId = (transactions.maxOfOrNull { it.id } ?: 0L) + 1L
                val cat = if (kind == TxKind.TRANSFER) "이체" else category.ifBlank { "미분류" }
                val mth = method.ifBlank { "기타" }

                transactions = (transactions + TxUi(nextId, kind, amount, date, cat, mth, memo))
                    .sortedWith(compareByDescending<TxUi> { it.date }.thenByDescending { it.id })

                showAddSheet = false
            }
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    modifier: Modifier = Modifier,
    onClose: () -> Unit
) {
    // 아주 임시 설정 화면
    // 나중에 카테고리/결제수단 관리가 여기로 들어가면 됨
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("설정") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "뒤로") // 아이콘 나중에 ArrowBack으로 바꿔도 됨
                    }
                }
            )
        }
    ) { padding ->
        Text("설정 화면(추후 구현)", modifier = Modifier.padding(padding))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTransactionSheet(
    defaultDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (TxKind, Long, LocalDate, String, String, String) -> Unit
) {
    var kind by remember { mutableStateOf(TxKind.EXPENSE) }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp)) {
            Text("거래 추가", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = kind == TxKind.EXPENSE,
                    onClick = { kind = TxKind.EXPENSE },
                    label = { Text("지출") }
                )
                FilterChip(
                    selected = kind == TxKind.INCOME,
                    onClick = { kind = TxKind.INCOME },
                    label = { Text("수입") }
                )
                FilterChip(
                    selected = kind == TxKind.TRANSFER,
                    onClick = { kind = TxKind.TRANSFER },
                    label = { Text("이체") }
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("금액(숫자만)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            if (kind != TxKind.TRANSFER) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("카테고리(예: 식비)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = method,
                onValueChange = { method = it },
                label = { Text("결제수단(예: 현금/카드/계좌)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = { Text("메모") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            val amount = amountText.toLongOrNull()
            Button(
                onClick = {
                    if (amount != null && amount > 0) {
                        onSave(kind, amount, defaultDate, category, method, memo)
                    }
                },
                enabled = amount != null && amount > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("저장")
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}
