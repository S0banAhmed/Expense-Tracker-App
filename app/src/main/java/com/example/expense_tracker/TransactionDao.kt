package com.example.expense_tracker

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userEmail = :userEmail ORDER BY date DESC")
    fun getAllTransactions(userEmail: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE userEmail = :userEmail ORDER BY date DESC LIMIT 5")
    fun getRecentTransactions(userEmail: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): Transaction?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE userEmail = :userEmail")
    suspend fun deleteAllTransactions(userEmail: String)

    // Total income
    @Query("SELECT SUM(amount) FROM transactions WHERE userEmail = :userEmail AND isIncome = 1 AND isSaving = 0")
    fun getTotalIncome(userEmail: String): Flow<Double?>

    // Total manual expenses
    @Query("SELECT SUM(amount) FROM transactions WHERE userEmail = :userEmail AND isIncome = 0 AND isSaving = 0")
    fun getTotalExpense(userEmail: String): Flow<Double?>

    // Total manual savings
    @Query("SELECT SUM(amount) FROM transactions WHERE userEmail = :userEmail AND isSaving = 1")
    fun getTotalSaving(userEmail: String): Flow<Double?>
    
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE userEmail = :userEmail AND isIncome = 0 AND isSaving = 0 GROUP BY category")
    fun getSpendingByCategory(userEmail: String): Flow<List<CategorySpending>>
}
