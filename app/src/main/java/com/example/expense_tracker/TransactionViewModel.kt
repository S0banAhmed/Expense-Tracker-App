package com.example.expense_tracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    private val preferenceManager = PreferenceManager(application)
    
    private val _currentUserEmail = MutableLiveData<String?>()

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
        
        // Load saved email and sync on startup
        val email = preferenceManager.userEmail
        _currentUserEmail.value = email
        if (email != null) {
            syncData(email)
        }
    }

    // Refresh data when user changes (e.g. after login)
    fun refreshUser() {
        val email = preferenceManager.userEmail
        _currentUserEmail.value = email
        if (email != null) {
            syncData(email)
        }
    }

    // Pull data from Cloud (Firestore) to Local (Room)
    private fun syncData(email: String) = viewModelScope.launch {
        repository.syncFromCloud(email)
    }

    val allTransactions: LiveData<List<Transaction>> = _currentUserEmail.switchMap { email ->
        repository.getAllTransactions(email ?: "").asLiveData()
    }

    val recentTransactions: LiveData<List<Transaction>> = _currentUserEmail.switchMap { email ->
        repository.getRecentTransactions(email ?: "").asLiveData()
    }

    val totalIncome: LiveData<Double?> = _currentUserEmail.switchMap { email ->
        repository.getTotalIncome(email ?: "").asLiveData()
    }

    val totalExpense: LiveData<Double?> = _currentUserEmail.switchMap { email ->
        repository.getTotalExpense(email ?: "").asLiveData()
    }

    val totalSaving: LiveData<Double?> = _currentUserEmail.switchMap { email ->
        repository.getTotalSaving(email ?: "").asLiveData()
    }

    val spendingByCategory: LiveData<List<CategorySpending>> = _currentUserEmail.switchMap { email ->
        repository.getSpendingByCategory(email ?: "").asLiveData()
    }

    fun insert(transaction: Transaction) = viewModelScope.launch {
        repository.insert(transaction)
    }

    fun update(transaction: Transaction) = viewModelScope.launch {
        repository.update(transaction)
    }

    fun delete(transaction: Transaction) = viewModelScope.launch {
        repository.delete(transaction)
    }

    fun deleteAll() = viewModelScope.launch {
        _currentUserEmail.value?.let { email ->
            repository.deleteAll(email)
        }
    }

    suspend fun getTransactionById(id: String): Transaction? {
        return repository.getTransactionById(id)
    }
}
