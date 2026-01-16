package com.example.drincker.data.remote.api

import com.example.drincker.data.model.Target
import com.example.drincker.data.model.TargetRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TargetApi {
    @GET("target")
    suspend fun getTarget(): Response<Target>

    @POST("target")
    suspend fun setTarget(@Body request: TargetRequest): Response<Target>

}