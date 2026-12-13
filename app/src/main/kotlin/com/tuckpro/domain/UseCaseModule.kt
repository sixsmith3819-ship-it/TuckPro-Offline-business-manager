package com.tuckpro.domain

import android.content.Context
import com.tuckpro.data.local.datastore.SessionManager
import com.tuckpro.domain.repository.IUserRepository
import com.tuckpro.domain.usecase.auth.ChangePinUseCase
import com.tuckpro.domain.usecase.auth.CreateEmployeeUseCase
import com.tuckpro.domain.usecase.auth.CreateOwnerUseCase
import com.tuckpro.domain.usecase.auth.LoginUseCase
import com.tuckpro.domain.usecase.auth.LogoutUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for Use Cases
 * Provides use case instances
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    
    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context
    ): SessionManager {
        return SessionManager(context)
    }
    
    @Provides
    @Singleton
    fun provideLoginUseCase(
        userRepository: IUserRepository,
        sessionManager: SessionManager
    ): LoginUseCase {
        return LoginUseCase(userRepository, sessionManager)
    }
    
    @Provides
    @Singleton
    fun provideCreateOwnerUseCase(
        userRepository: IUserRepository
    ): CreateOwnerUseCase {
        return CreateOwnerUseCase(userRepository)
    }
    
    @Provides
    @Singleton
    fun provideCreateEmployeeUseCase(
        userRepository: IUserRepository
    ): CreateEmployeeUseCase {
        return CreateEmployeeUseCase(userRepository)
    }
    
    @Provides
    @Singleton
    fun provideLogoutUseCase(
        sessionManager: SessionManager
    ): LogoutUseCase {
        return LogoutUseCase(sessionManager)
    }
    
    @Provides
    @Singleton
    fun provideChangePinUseCase(
        userRepository: IUserRepository
    ): ChangePinUseCase {
        return ChangePinUseCase(userRepository)
    }
}
