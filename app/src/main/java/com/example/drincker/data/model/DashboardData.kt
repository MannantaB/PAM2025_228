package com.example.drincker.data.model

import com.google.gson.annotations.SerializedName

data class DashboardData(
    @SerializedName("date")
    val date: String,
    @SerializedName("total_drink_ml")
    val totalDrinkMl: String,
    @SerializedName("target_ml")
    val targetMl: Int,
    @SerializedName("percentage")
    val percentage: Double,
    @SerializedName("status")
    val status: String
) {
    // Helper to get totalDrinkMl as Int
    fun getTotalDrinkMlAsInt(): Int = totalDrinkMl.toDoubleOrNull()?.toInt() ?: 0

    // Helper to get percentage as Int (rounded)
    fun getPercentageAsInt(): Int = percentage.toInt()
}
