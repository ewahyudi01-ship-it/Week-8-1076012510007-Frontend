package com.eric.restauranteric.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eric.restauranteric.BuildConfig
import com.eric.restauranteric.models.*
import com.eric.restauranteric.repositories.OrderRepository
import com.eric.restauranteric.repositories.RestaurantRepository
import com.eric.restauranteric.repositories.UserRepository
import com.eric.restauranteric.services.RestaurantApiService
import com.eric.restauranteric.services.createRetrofit
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val apiService: RestaurantApiService = createRetrofit(BuildConfig.API_BASE_URL).create(RestaurantApiService::class.java)

    private val userRepo = UserRepository(apiService)
    private val restaurantRepo = RestaurantRepository(apiService)
    private val orderRepo = OrderRepository(apiService)


    var users by mutableStateOf<List<UserDto>>(emptyList())
    var restaurants by mutableStateOf<List<RestaurantDto>>(emptyList())
    var orders by mutableStateOf<List<OrderDto>>(emptyList())



    var selectedUserFilter by mutableStateOf<String?>(null)
    var selectedRestaurantFilter by mutableStateOf<String?>(null)

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val filteredOrders: List<OrderDto>
        get() = orders.filter { order ->
            val matchUser = selectedUserFilter == null || order.userId == selectedUserFilter
            val matchRestaurant = selectedRestaurantFilter == null || order.restaurantId == selectedRestaurantFilter
            matchUser && matchRestaurant
        }

    init {
        loadAllData()
    }

    fun loadAllData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                users = userRepo.users()
                restaurants = restaurantRepo.restaurants()
                orders = orderRepo.orders()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan jaringan"
            } finally {
                isLoading = false
            }
        }
    }

    fun addUser(name: String, number: String) {
        viewModelScope.launch {
            try {
                userRepo.create(UserRequestDto(name, number))
                users = userRepo.users()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun removeUser(id: String) {
        viewModelScope.launch {
            try {
                userRepo.delete(id)
                users = userRepo.users()
                orders = orderRepo.orders()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun addRestaurant(name: String, description: String, isOpen: Boolean) {
        viewModelScope.launch {
            try {
                restaurantRepo.create(RestaurantRequestDto(name, description, isOpen))
                restaurants = restaurantRepo.restaurants()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun toggleRestaurantOpen(restaurant: RestaurantDto) {
        viewModelScope.launch {
            try {
                restaurantRepo.updateStatus(restaurant.id, !restaurant.isOpen)
                restaurants = restaurantRepo.restaurants()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun removeRestaurant(id: String) {
        viewModelScope.launch {
            try {
                restaurantRepo.delete(id)
                restaurants = restaurantRepo.restaurants()
                orders = orderRepo.orders()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun addOrder(userId: String, restaurantId: String, itemCount: Int) {
        viewModelScope.launch {
            try {
                orderRepo.create(OrderRequestDto(userId, restaurantId, itemCount))
                orders = orderRepo.orders()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }

    fun removeOrder(id: String) {
        viewModelScope.launch {
            orderRepo.delete(id)
            orders = orderRepo.orders()
        }
    }
}