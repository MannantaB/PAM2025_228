package com.example.drincker.data.model

import com.google.gson.annotations.SerializedName

data class Drink(
    @SerializedName("drink_id")
    val drinkId: Int,
    @SerializedName("drink_ml")
    val drinkMl: Int,
    @SerializedName("drink_time")
    val drinkTime: String
)

data class DrinkRequest(
    @SerializedName("drink_ml")
    val drinkMl: Int
)
