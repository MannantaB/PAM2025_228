package com.example.drincker.di

import com.example.drincker.data.local.TokenManager
import com.example.drincker.data.remote.api.AuthApi
import com.example.drincker.data.remote.api.DrinksApi
import com.example.drincker.data.remote.api.TargetApi
import com.example.drincker.data.repository.AuthRepository
import com.example.drincker.data.repository.DrinksRepository
import com.example.drincker.data.repository.TargetRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        authApi: AuthApi,
        tokenManager: TokenManager
    ): AuthRepository {
        return AuthRepository(authApi, tokenManager)
    }

    @Provides
    @Singleton
    fun provideDrinksRepository(drinksApi: DrinksApi): DrinksRepository {
        return DrinksRepository(drinksApi)
    }

    @Provides
    @Singleton
    fun provideTargetRepository(targetApi: TargetApi): TargetRepository {
        return TargetRepository(targetApi)
    }
}