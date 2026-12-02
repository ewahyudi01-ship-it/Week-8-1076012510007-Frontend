package com.eric.restauranteric.models

data class RestaurantDto(
    val id: String,
    val name: String,
    val description: String,
    val isOpen: Boolean,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class RestaurantRequestDto(
    val name: String,
    val description: String,
    val isOpen: Boolean = true
)

data class UpdateRestaurantStatusDto(
    val isOpen: Boolean
)