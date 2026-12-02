package com.eric.restauranteric.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eric.restauranteric.viewmodels.MainViewModel

@Composable
fun RestaurantApp(viewModel: MainViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Users", "Restaurants", "Orders")

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title) },
                        icon = {}
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            viewModel.errorMessage?.let { error ->
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (selectedTab) {
                0 -> UsersScreen(viewModel)
                1 -> RestaurantsScreen(viewModel)
                2 -> OrdersScreen(viewModel)
            }
        }
    }
}

@Composable
fun UsersScreen(viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Customers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Customer Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = number,
            onValueChange = { number = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (name.isNotBlank() && number.isNotBlank()) {
                    viewModel.addUser(name, number)
                    name = ""
                    number = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Customer")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.users) { user ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, fontWeight = FontWeight.Bold)
                            Text("Telp: ${user.number}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { viewModel.removeUser(user.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RestaurantsScreen(viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Restaurants", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Restaurant Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (name.isNotBlank() && description.isNotBlank()) {
                    viewModel.addRestaurant(name, description, true)
                    name = ""
                    description = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Restaurant")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.restaurants) { resto ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(resto.name, fontWeight = FontWeight.Bold)
                            Text(resto.description, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = if (resto.isOpen) "Status: Open" else "Status: Closed",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Switch(
                            checked = resto.isOpen,
                            onCheckedChange = { viewModel.toggleRestaurantOpen(resto) }
                        )
                        TextButton(onClick = { viewModel.removeRestaurant(resto.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersScreen(viewModel: MainViewModel) {
    var selectedUserId by remember { mutableStateOf("") }
    var selectedRestoId by remember { mutableStateOf("") }
    var itemCountText by remember { mutableStateOf("1") }

    LaunchedEffect(viewModel.users, viewModel.restaurants) {
        if (selectedUserId.isEmpty() && viewModel.users.isNotEmpty()) {
            selectedUserId = viewModel.users.first().id
        }
        if (selectedRestoId.isEmpty() && viewModel.restaurants.isNotEmpty()) {
            selectedRestoId = viewModel.restaurants.first().id
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Create Order", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Text("Select Customer:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            viewModel.users.forEach { user ->
                FilterChip(
                    selected = selectedUserId == user.id,
                    onClick = { selectedUserId = user.id },
                    label = { Text(user.name) }
                )
            }
        }

        Text("Select Restaurant:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            viewModel.restaurants.forEach { resto ->
                FilterChip(
                    selected = selectedRestoId == resto.id,
                    onClick = { selectedRestoId = resto.id },
                    label = { Text(resto.name) }
                )
            }
        }

        OutlinedTextField(
            value = itemCountText,
            onValueChange = { itemCountText = it },
            label = { Text("Item Amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val count = itemCountText.toIntOrNull() ?: 1
                if (selectedUserId.isNotEmpty() && selectedRestoId.isNotEmpty() && count > 0) {
                    viewModel.addOrder(selectedUserId, selectedRestoId, count)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Place Order")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text("Filter Orders:", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = viewModel.selectedUserFilter == null && viewModel.selectedRestaurantFilter == null,
                onClick = {
                    viewModel.selectedUserFilter = null
                    viewModel.selectedRestaurantFilter = null
                },
                label = { Text("All") }
            )
            viewModel.users.forEach { user ->
                FilterChip(
                    selected = viewModel.selectedUserFilter == user.id,
                    onClick = {
                        viewModel.selectedUserFilter =
                            if (viewModel.selectedUserFilter == user.id) null else user.id
                    },
                    label = { Text("By: ${user.name}") }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            viewModel.restaurants.forEach { resto ->
                FilterChip(
                    selected = viewModel.selectedRestaurantFilter == resto.id,
                    onClick = {
                        viewModel.selectedRestaurantFilter =
                            if (viewModel.selectedRestaurantFilter == resto.id) null else resto.id
                    },
                    label = { Text("@ ${resto.name}") }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.filteredOrders) { order ->
                val customerName = order.user?.name
                    ?: viewModel.users.find { it.id == order.userId }?.name
                    ?: order.userId
                val restoName = order.restaurant?.name
                    ?: viewModel.restaurants.find { it.id == order.restaurantId }?.name
                    ?: order.restaurantId

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$customerName → $restoName", fontWeight = FontWeight.Bold)
                            Text("Items: ${order.itemCount} | ETA: ${order.eta} mins")
                            Text(
                                text = "Ordered at: ${order.createdAt ?: "-"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = { viewModel.removeOrder(order.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}