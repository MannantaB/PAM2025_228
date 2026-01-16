package com.example.drincker.data.repository

import com.example.drincker.data.model.DashboardData
import com.example.drincker.data.model.Drink
import com.example.drincker.data.model.DrinkRequest
import com.example.drincker.data.remote.api.DrinksApi
import com.example.drincker.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DrinksRepository @Inject constructor(
    private val drinksApi: DrinksApi
) {

    fun getDashboard(): Flow<Resource<DashboardData>> = flow {
        emit(Resource.Loading())
        try {
            val response = drinksApi.getDashboard()
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Dashboard data is null"))
            } else {
                emit(Resource.Error("Failed to get dashboard: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun getDrinkHistory(): Flow<Resource<List<Drink>>> = flow {
        emit(Resource.Loading())
        try {
            val response = drinksApi.getDrinkHistory()
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Drink history is null"))
            } else {
                emit(Resource.Error("Failed to get history: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun addDrink(drinkMl: Int): Flow<Resource<Drink>> = flow {
        emit(Resource.Loading())
        try {
            val response = drinksApi.addDrink(DrinkRequest(drinkMl))
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Failed to add drink"))
            } else {
                emit(Resource.Error("Failed to add drink: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }
}