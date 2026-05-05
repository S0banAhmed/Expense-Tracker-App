package com.example.expensetracker.domain.usecase

import com.example.expensetracker.data.model.TransactionType
import com.example.expensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class BalanceSummary(
    val balance: Double,
    val income: Double,
    val expense: Double
)

class GetBalanceSummaryUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(): Flow<BalanceSummary> {
        return repository.getAllTransactions().map { transactions ->
            val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            BalanceSummary(
                balance = income - expense,
                income = income,
                expense = expense
            )
        }
    }
}
