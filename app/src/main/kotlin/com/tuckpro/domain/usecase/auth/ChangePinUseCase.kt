package com.tuckpro.domain.usecase.auth

import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.utils.hashPin
import com.tuckpro.utils.isValidPin
import com.tuckpro.utils.verifyPin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Change PIN Use Case
 * Handles changing user PIN
 */
class ChangePinUseCase(
    private val userRepository: IUserRepository
) {
    
    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
        object UserNotFound : Result()
        object InvalidOldPin : Result()
        object InvalidNewPin : Result()
        object PinMismatch : Result()
    }
    
    suspend operator fun invoke(
        userId: Long,
        oldPin: String,
        newPin: String,
        newPinConfirmation: String
    ): Flow<Result> = flow {
        try {
            // Get user
            val user = userRepository.getUserById(userId)
            if (user == null) {
                emit(Result.UserNotFound)
                return@flow
            }
            
            // Verify old PIN
            if (!verifyPin(oldPin, user.pinHash)) {
                emit(Result.InvalidOldPin)
                return@flow
            }
            
            // Validate new PIN
            if (!isValidPin(newPin)) {
                emit(Result.InvalidNewPin)
                return@flow
            }
            
            // Check confirmation
            if (newPin != newPinConfirmation) {
                emit(Result.PinMismatch)
                return@flow
            }
            
            // Update PIN
            val updatedUser = user.copy(pinHash = hashPin(newPin))
            userRepository.updateUser(updatedUser)
            
            emit(Result.Success)
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to change PIN"))
        }
    }
}
