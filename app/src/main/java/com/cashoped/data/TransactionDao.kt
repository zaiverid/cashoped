package com.cashoped.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cashoped.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE status = :status ORDER BY createdAt DESC")
    fun observeByStatus(status: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE category = 'BALANCE_TOPUP' ORDER BY createdAt DESC")
    fun observeBalanceTopUps(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Transaction?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: Transaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(transactions: List<Transaction>)

    @Query("UPDATE transactions SET status = :status, serialNumber = :serialNumber WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, serialNumber: String?)

    @Query("DELETE FROM transactions")
    suspend fun clear()
}
