package com.eric.restauranteric.repositories
import com.eric.restauranteric.models.RestaurantRequestDto
import com.eric.restauranteric.models.UpdateRestaurantStatusDto
import com.eric.restauranteric.services.RestaurantApiService

class RestaurantRepository(private val api: RestaurantApiService) {
    suspend fun restaurants() = api.getRestaurants()
    suspend fun create(request: RestaurantRequestDto) = api.createRestaurant(request)
    suspend fun updateStatus(id: String, isOpen: Boolean) =
        api.updateRestaurantStatus(id, UpdateRestaurantStatusDto(isOpen))
    suspend fun delete(id: String) = api.deleteRestaurant(id)
}