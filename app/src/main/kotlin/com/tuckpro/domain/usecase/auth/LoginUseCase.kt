package com.tuckpro.domain.usecase.auth

import com.tuckpro.data.local.datastore.SessionManager
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.utils.verifyPin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Login Use Case
 * Handles user authentication
 */
class LoginUseCase(
    private val userRepository: IUserRepository,
    private val sessionManager: SessionManager
) {
    
    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
        object InvalidPin : Result()
        object UserNotFound : Result()
        object UserInactive : Result()
    }
    
    suspend operator fun invoke(
        username: String,
        pin: String
    ): Flow<Result> = flow {
        try {
            // Validate input
            if (username.isBlank() || pin.isBlank()) {
                emit(Result.Error("Username and PIN are required"))
                return@flow
            }
            
            // Find user
            val user = userRepository.getUserByUsername(username)
            if (user == null) {
                emit(Result.UserNotFound)
                return@flow
            }
            
            // Check if user is active
            if (!user.isActive) {
                emit(Result.UserInactive)
                return@flow
            }
            
            // Verify PIN
            if (!verifyPin(pin, user.pinHash)) {
                emit(Result.InvalidPin)
                return@flow
            }
            
            // Save session
            sessionManager.saveSession(user.id, user.username, user.role)
            
            // Update last login
            userRepository.updateLastLogin(user.id, System.currentTimeMillis())
            
            emit(Result.Success)
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Login failed"))
        }
    }
}
