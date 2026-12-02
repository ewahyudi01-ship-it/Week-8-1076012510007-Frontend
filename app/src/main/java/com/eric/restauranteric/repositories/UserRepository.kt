package com.eric.restauranteric.repositories

import com.eric.restauranteric.models.UserRequestDto
import com.eric.restauranteric.services.RestaurantApiService

class UserRepository(private val api: RestaurantApiService) {
    suspend fun users() = api.getUsers()
    suspend fun create(request: UserRequestDto) = api.createUser(request)
    suspend fun delete(id: String) = api.deleteUser(id)
}