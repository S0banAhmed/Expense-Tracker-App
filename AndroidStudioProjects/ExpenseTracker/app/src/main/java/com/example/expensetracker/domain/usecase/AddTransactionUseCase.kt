package com.example.expensetracker.domain.usecase

import com.example.expensetracker.data.model.Transaction
import com.example.expensetracker.data.repository.TransactionRepository
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.addTransaction(transaction)
    }
}
