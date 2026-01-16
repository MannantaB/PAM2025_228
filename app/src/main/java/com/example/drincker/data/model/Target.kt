package com.example.drincker.data.model

import com.google.gson.annotations.SerializedName

data class Target(
    @SerializedName("target_ml")
    val targetMl: Int
)

data class TargetRequest(
    @SerializedName("target_ml")
    val targetMl: Int
)
