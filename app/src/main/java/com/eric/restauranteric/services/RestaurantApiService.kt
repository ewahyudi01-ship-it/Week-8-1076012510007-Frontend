package com.eric.restauranteric.services

import com.eric.restauranteric.models.*
import retrofit2.http.*

interface RestaurantApiService {
    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @POST("users")
    suspend fun createUser(@Body request: UserRequestDto): UserDto

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String)



    @GET("restaurants")
    suspend fun getRestaurants(): List<RestaurantDto>

    @POST("restaurants")
    suspend fun createRestaurant(@Body request: RestaurantRequestDto): RestaurantDto

    @PATCH("restaurants/{id}")
    suspend fun updateRestaurantStatus(
        @Path("id") id: String,
        @Body request: UpdateRestaurantStatusDto
    ): RestaurantDto

    @DELETE("restaurants/{id}")
    suspend fun deleteRestaurant(@Path("id") id: String)




    @GET("orders")
    suspend fun getOrders(): List<OrderDto>

    @POST("orders")
    suspend fun createOrder(@Body request: OrderRequestDto): OrderDto

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: String)
}