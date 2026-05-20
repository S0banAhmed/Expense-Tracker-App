package com.example.expense_tracker

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class TransactionRepository(private val transactionDao: TransactionDao) {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val collectionPath = "transactions"

    fun getAllTransactions(userEmail: String): Flow<List<Transaction>> = 
        transactionDao.getAllTransactions(userEmail)
        
    fun getRecentTransactions(userEmail: String): Flow<List<Transaction>> = 
        transactionDao.getRecentTransactions(userEmail)
        
    fun getTotalIncome(userEmail: String): Flow<Double?> = 
        transactionDao.getTotalIncome(userEmail)
        
    fun getTotalExpense(userEmail: String): Flow<Double?> = 
        transactionDao.getTotalExpense(userEmail)
        
    fun getTotalSaving(userEmail: String): Flow<Double?> = 
        transactionDao.getTotalSaving(userEmail)
        
    fun getSpendingByCategory(userEmail: String): Flow<List<CategorySpending>> = 
        transactionDao.getSpendingByCategory(userEmail)

    suspend fun insert(transaction: Transaction) {
        // Save locally
        transactionDao.insertTransaction(transaction)

        // Sync to Cloud
        try {
            firestore.collection(collectionPath)
                .document(transaction.id)
                .set(transaction)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun update(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
        try {
            firestore.collection(collectionPath)
                .document(transaction.id)
                .set(transaction)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun delete(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
        try {
            firestore.collection(collectionPath)
                .document(transaction.id)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getTransactionById(id: String): Transaction? {
        return transactionDao.getTransactionById(id)
    }

    suspend fun deleteAll(userEmail: String) {
        transactionDao.deleteAllTransactions(userEmail)
    }

    suspend fun syncFromCloud(userEmail: String) {
        try {
            val snapshot = firestore.collection(collectionPath)
                .whereEqualTo("userEmail", userEmail)
                .get()
                .await()
            
            val cloudTransactions = snapshot.toObjects(Transaction::class.java)
            for (tx in cloudTransactions) {
                // Room will replace if ID exists (ConflictStrategy.REPLACE)
                transactionDao.insertTransaction(tx)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
