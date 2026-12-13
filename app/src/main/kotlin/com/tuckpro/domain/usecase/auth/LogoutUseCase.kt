package com.tuckpro.domain.usecase.auth

import com.tuckpro.data.local.datastore.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Logout Use Case
 * Handles user logout and session cleanup
 */
class LogoutUseCase(
    private val sessionManager: SessionManager
) {
    
    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
    }
    
    suspend operator fun invoke(): Flow<Result> = flow {
        try {
            sessionManager.clearSession()
            emit(Result.Success)
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Logout failed"))
        }
    }
}
