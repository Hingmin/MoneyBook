package com.example.moneybook.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneybook.data.repo.TxRepository
import com.example.moneybook.ui.model.TxKind
import com.example.moneybook.ui.model.TxUi
import com.example.moneybook.data.local.toUi
import com.example.moneybook.data.local.toEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class MainViewModel(
    private val repo: TxRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val selectedMonth: StateFlow<YearMonth> =
        selectedDate
            .map { YearMonth.from(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), YearMonth.now())

    // 캘린더+리스트(선택일)
    val dayTxList: StateFlow<List<TxUi>> =
        selectedDate
            .flatMapLatest { repo.observeDay(it) }
            .map { list -> list.map { it.toUi() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // 월 전체(리스트 탭에서 월 기준으로 보고 싶으면 사용)
    val monthTxList: StateFlow<List<TxUi>> =
        selectedMonth
            .flatMapLatest { repo.observeMonth(it) }
            .map { list -> list.map { it.toUi() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // 통계
    val monthIncomeSum: StateFlow<Long> =
        selectedMonth
            .flatMapLatest { repo.observeMonthSum(it, TxKind.INCOME) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthExpenseSum: StateFlow<Long> =
        selectedMonth
            .flatMapLatest { repo.observeMonthSum(it, TxKind.EXPENSE) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthExpenseByCategory =
        selectedMonth.flatMapLatest { repo.observeMonthCategorySum(it, TxKind.EXPENSE) }

    fun setDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun addOrUpdate(tx: TxUi) {
        viewModelScope.launch {
            repo.upsert(tx.toEntity())
        }
    }

    fun delete(tx: TxUi) {
        viewModelScope.launch {
            repo.delete(tx.toEntity())
        }
    }
}
