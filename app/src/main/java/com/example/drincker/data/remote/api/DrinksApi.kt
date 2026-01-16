package com.example.drincker.data.remote.api

import com.example.drincker.data.model.DashboardData
import com.example.drincker.data.model.Drink
import com.example.drincker.data.model.DrinkRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface DrinksApi {
    @GET("drinks/dashboard")
    suspend fun getDashboard(): Response<DashboardData>

    @GET("drinks")
    suspend fun getDrinkHistory(): Response<List<Drink>>

    @POST("drinks")
    suspend fun addDrink(@Body request: DrinkRequest): Response<Drink>

}