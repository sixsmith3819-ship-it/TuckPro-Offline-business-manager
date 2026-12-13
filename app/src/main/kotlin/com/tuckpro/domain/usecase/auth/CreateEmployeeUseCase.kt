package com.tuckpro.domain.usecase.auth

import com.tuckpro.data.local.database.entities.UserEntity
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.utils.hashPin
import com.tuckpro.utils.isValidPin
import com.tuckpro.utils.isValidUsername
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Create Employee Use Case
 * Handles employee account creation (owner only)
 */
class CreateEmployeeUseCase(
    private val userRepository: IUserRepository
) {
    
    sealed class Result {
        data class Success(val userId: Long) : Result()
        data class Error(val message: String) : Result()
        object EmployeeExists : Result()
        object InvalidUsername : Result()
        object InvalidPin : Result()
        object PinMismatch : Result()
        object Unauthorized : Result()
    }
    
    suspend operator fun invoke(
        employeeName: String,
        pin: String,
        pinConfirmation: String,
        currentUserRole: String
    ): Flow<Result> = flow {
        try {
            // Check authorization (only owner can create employees)
            if (currentUserRole != UserEntity.ROLE_OWNER) {
                emit(Result.Unauthorized)
                return@flow
            }
            
            // Check if employee already exists
            val existingEmployees = userRepository.getUsersByRole(UserEntity.ROLE_EMPLOYEE)
            if (existingEmployees.isNotEmpty()) {
                emit(Result.EmployeeExists)
                return@flow
            }
            
            // Validate inputs
            if (employeeName.isBlank() || !isValidUsername(employeeName)) {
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
            
            // Create employee account
            val employeeUser = UserEntity(
                username = employeeName.lowercase(),
                pinHash = hashPin(pin),
                role = UserEntity.ROLE_EMPLOYEE,
                fullName = employeeName,
                isActive = true
            )
            
            val userId = userRepository.createUser(employeeUser)
            emit(Result.Success(userId))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to create employee account"))
        }
    }
}
