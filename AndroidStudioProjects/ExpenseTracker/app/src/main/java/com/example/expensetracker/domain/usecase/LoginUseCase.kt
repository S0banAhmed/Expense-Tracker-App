package com.example.expensetracker.domain.usecase

import com.example.expensetracker.data.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    fun execute() {
        repository.login()
    }
}
