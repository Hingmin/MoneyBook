package com.example.moneybook.data.repo

import com.example.moneybook.data.local.TxDao
import com.example.moneybook.data.local.TxEntity
import com.example.moneybook.data.local.CategorySum
import com.example.moneybook.ui.model.TxKind
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

class TxRepository(private val dao: TxDao) {

    fun observeDay(date: LocalDate): Flow<List<TxEntity>> =
        dao.observeDay(date.toEpochDay())

    fun observeMonth(month: YearMonth): Flow<List<TxEntity>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return dao.observeBetween(start, end)
    }

    fun observeMonthSum(month: YearMonth, kind: TxKind): Flow<Long> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return dao.observeSum(kind, start, end)
    }

    fun observeMonthCategorySum(month: YearMonth, kind: TxKind): Flow<List<CategorySum>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return dao.observeCategorySum(kind, start, end)
    }

    suspend fun upsert(entity: TxEntity): Long = dao.upsert(entity)

    suspend fun delete(entity: TxEntity) = dao.delete(entity)
}
