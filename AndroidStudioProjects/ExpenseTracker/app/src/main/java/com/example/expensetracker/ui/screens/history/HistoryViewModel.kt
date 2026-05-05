package com.example.expensetracker.ui.screens.history

import androidx.lifecycle.ViewModel
import com.example.expensetracker.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel() {
    val transactions = getTransactionsUseCase()
}
