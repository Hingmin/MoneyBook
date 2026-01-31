package com.example.moneybook.ui.model

import java.time.LocalDate

enum class TxKind { INCOME, EXPENSE, TRANSFER }

data class TxUi(
    val id: Long,
    val kind: TxKind,
    val amount: Long,
    val date: LocalDate,
    val category: String,
    val method: String,
    val memo: String = ""
)
