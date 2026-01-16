package com.example.drincker.data.repository

import com.example.drincker.data.model.Target
import com.example.drincker.data.model.TargetRequest
import com.example.drincker.data.remote.api.TargetApi
import com.example.drincker.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TargetRepository @Inject constructor(
    private val targetApi: TargetApi
) {

    fun getTarget(): Flow<Resource<Target?>> = flow {
        emit(Resource.Loading())
        try {
            val response = targetApi.getTarget()
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Success(null))
            } else if (response.code() == 404) {
                emit(Resource.Success(null))
            } else {
                emit(Resource.Error("Failed to get target: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun setTarget(targetMl: Int): Flow<Resource<Target>> = flow {
        emit(Resource.Loading())
        try {
            val response = targetApi.setTarget(TargetRequest(targetMl))
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Failed to set target"))
            } else {
                emit(Resource.Error("Failed to set target: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error occurred"))
        }
    }
}
