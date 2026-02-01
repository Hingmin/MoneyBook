package com.example.moneybook.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.moneybook.ui.model.TxKind
import com.example.moneybook.ui.model.TxUi
import java.time.LocalDate

@Entity(
    tableName = "tx",
    indices = [
        Index(value = ["dateEpoch"]),
        Index(value = ["kind"])
    ]
)
data class TxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val kind: TxKind,
    val amount: Long,
    val dateEpoch: Long,          // LocalDate -> epochDay 로 저장
    val category: String,
    val method: String,
    val memo: String = ""
)

fun TxEntity.toUi(): TxUi =
    TxUi(
        id = id,
        kind = kind,
        amount = amount,
        date = LocalDate.ofEpochDay(dateEpoch),
        category = category,
        method = method,
        memo = memo
    )

fun TxUi.toEntity(): TxEntity =
    TxEntity(
        id = id,
        kind = kind,
        amount = amount,
        dateEpoch = date.toEpochDay(),
        category = category,
        method = method,
        memo = memo
    )
