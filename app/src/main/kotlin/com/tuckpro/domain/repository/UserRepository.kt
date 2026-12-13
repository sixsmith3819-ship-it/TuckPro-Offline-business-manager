package com.tuckpro.domain.repository

import com.tuckpro.data.local.database.entities.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * User Repository Interface
 * Defines contract for user data operations
 */
interface IUserRepository {
    
    suspend fun createUser(user: UserEntity): Long
    
    suspend fun updateUser(user: UserEntity)
    
    suspend fun deleteUser(user: UserEntity)
    
    suspend fun getUserById(userId: Long): UserEntity?
    
    suspend fun getUserByUsername(username: String): UserEntity?
    
    fun getUserByIdFlow(userId: Long): Flow<UserEntity?>
    
    suspend fun getAllActiveUsers(): List<UserEntity>
    
    fun getAllActiveUsersFlow(): Flow<List<UserEntity>>
    
    suspend fun getUsersByRole(role: String): List<UserEntity>
    
    suspend fun updateLastLogin(userId: Long, timestamp: Long)
    
    suspend fun getUserCount(): Int
}

/**
 * User Repository Implementation
 */
class UserRepository(
    private val userDao: com.tuckpro.data.local.database.daos.UserDao
) : IUserRepository {
    
    override suspend fun createUser(user: UserEntity): Long {
        return userDao.insertUser(user)
    }
    
    override suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }
    
    override suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }
    
    override suspend fun getUserById(userId: Long): UserEntity? {
        return userDao.getUserById(userId)
    }
    
    override suspend fun getUserByUsername(username: String): UserEntity? {
        return userDao.getUserByUsername(username)
    }
    
    override fun getUserByIdFlow(userId: Long): Flow<UserEntity?> {
        return userDao.getUserByIdFlow(userId)
    }
    
    override suspend fun getAllActiveUsers(): List<UserEntity> {
        return userDao.getAllActiveUsers()
    }
    
    override fun getAllActiveUsersFlow(): Flow<List<UserEntity>> {
        return userDao.getAllUsersFlow()
    }
    
    override suspend fun getUsersByRole(role: String): List<UserEntity> {
        return userDao.getUsersByRole(role)
    }
    
    override suspend fun updateLastLogin(userId: Long, timestamp: Long) {
        userDao.updateLastLogin(userId, timestamp)
    }
    
    override suspend fun getUserCount(): Int {
        return userDao.getUserCount()
    }
}
