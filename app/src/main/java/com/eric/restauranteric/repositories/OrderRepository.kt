package com.eric.restauranteric.repositories

import com.eric.restauranteric.models.OrderRequestDto
import com.eric.restauranteric.services.RestaurantApiService

class OrderRepository(private val api: RestaurantApiService) {
    suspend fun orders() = api.getOrders()
    suspend fun create(request: OrderRequestDto) = api.createOrder(request)
    suspend fun delete(id: String) = api.deleteOrder(id)
}