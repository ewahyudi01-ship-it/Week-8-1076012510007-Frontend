package com.eric.restauranteric.models

data class OrderDto(
    val id: String,
    val userId: String,
    val restaurantId: String,
    val itemCount: Int,
    val eta: Int,
    val user: UserDto? = null,
    val restaurant: RestaurantDto? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class OrderRequestDto(
    val userId: String,
    val restaurantId: String,
    val itemCount: Int
)