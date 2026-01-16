package com.example.drincker.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)
