package com.example.moneybook.data.local

import androidx.room.*
import com.example.moneybook.ui.model.TxKind
import kotlinx.coroutines.flow.Flow

data class CategorySum(
    val category: String,
    val total: Long
)

@Dao
interface TxDao {

    @Query("""
        SELECT * FROM tx
        WHERE dateEpoch BETWEEN :startEpoch AND :endEpoch
        ORDER BY dateEpoch DESC, id DESC
    """)
    fun observeBetween(startEpoch: Long, endEpoch: Long): Flow<List<TxEntity>>

    @Query("""
        SELECT * FROM tx
        WHERE dateEpoch = :epochDay
        ORDER BY id DESC
    """)
    fun observeDay(epochDay: Long): Flow<List<TxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TxEntity): Long

    @Delete
    suspend fun delete(entity: TxEntity)

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM tx
        WHERE kind = :kind AND dateEpoch BETWEEN :startEpoch AND :endEpoch
    """)
    fun observeSum(kind: TxKind, startEpoch: Long, endEpoch: Long): Flow<Long>

    @Query("""
        SELECT category AS category, COALESCE(SUM(amount),0) AS total
        FROM tx
        WHERE kind = :kind AND dateEpoch BETWEEN :startEpoch AND :endEpoch
        GROUP BY category
        ORDER BY total DESC
    """)
    fun observeCategorySum(
        kind: TxKind,
        startEpoch: Long,
        endEpoch: Long
    ): Flow<List<CategorySum>>
}
