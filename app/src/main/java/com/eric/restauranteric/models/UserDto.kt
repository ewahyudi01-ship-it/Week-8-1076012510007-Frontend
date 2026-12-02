package com.eric.restauranteric.models

data class UserDto(
    val id: String,
    val name: String,
    val number: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class UserRequestDto(
    val name: String,
    val number: String
)