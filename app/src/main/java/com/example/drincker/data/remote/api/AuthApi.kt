package com.example.drincker.data.remote.api

import com.example.drincker.data.model.AuthRequest
import com.example.drincker.data.model.AuthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("users/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("users/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

}