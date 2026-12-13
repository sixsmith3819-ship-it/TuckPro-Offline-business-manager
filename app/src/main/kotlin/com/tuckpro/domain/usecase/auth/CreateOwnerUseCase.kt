package com.tuckpro.domain.usecase.auth

import com.tuckpro.data.local.database.entities.UserEntity
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.utils.hashPin
import com.tuckpro.utils.isValidPin
import com.tuckpro.utils.isValidUsername
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Create Owner Use Case
 * Handles initial owner account creation
 */
class CreateOwnerUseCase(
    private val userRepository: IUserRepository
) {
    
    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
        object OwnerExists : Result()
        object InvalidUsername : Result()
        object InvalidPin : Result()
        object PinMismatch : Result()
    }
    
    suspend operator fun invoke(
        ownerName: String,
        pin: String,
        pinConfirmation: String
    ): Flow<Result> = flow {
        try {
            // Check if owner already exists
            val existingUsers = userRepository.getAllActiveUsers()
            if (existingUsers.isNotEmpty()) {
                emit(Result.OwnerExists)
                return@flow
            }
            
            // Validate inputs
            if (ownerName.isBlank() || !isValidUsername(ownerName)) {
                emit(Result.InvalidUsername)
                return@flow
            }
            
            if (!isValidPin(pin)) {
                emit(Result.InvalidPin)
                return@flow
            }
            
            if (pin != pinConfirmation) {
                emit(Result.PinMismatch)
                return@flow
            }
            
            // Create owner account
            val ownerUser = UserEntity(
                username = ownerName.lowercase(),
                pinHash = hashPin(pin),
                role = UserEntity.ROLE_OWNER,
                fullName = ownerName,
                isActive = true
            )
            
            userRepository.createUser(ownerUser)
            emit(Result.Success)
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to create owner account"))
        }
    }
}
