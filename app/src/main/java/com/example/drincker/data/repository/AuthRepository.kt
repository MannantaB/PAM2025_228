package com.example.drincker.data.repository

import com.example.drincker.data.local.TokenManager
import com.example.drincker.data.model.AuthRequest
import com.example.drincker.data.model.AuthResponse
import com.example.drincker.data.remote.api.AuthApi
import com.example.drincker.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) {

    fun login(email: String, password: String): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = authApi.login(AuthRequest(email, password))
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    tokenManager.saveToken(authResponse.token)
                    emit(Resource.Success(authResponse))
                } ?: emit(Resource.Error("Response body is null"))
            } else {
                emit(Resource.Error("Login failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun register(email: String, password: String): Flow<Resource<AuthResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = authApi.register(AuthRequest(email, password))
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    tokenManager.saveToken(authResponse.token)
                    emit(Resource.Success(authResponse))
                } ?: emit(Resource.Error("Response body is null"))
            } else {
                emit(Resource.Error("Registration failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    fun getToken(): Flow<String?> = tokenManager.getToken()
}