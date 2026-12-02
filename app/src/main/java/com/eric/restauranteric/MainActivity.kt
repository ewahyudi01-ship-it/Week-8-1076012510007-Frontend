package com.eric.restauranteric

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.eric.restauranteric.ui.theme.RestaurantEricTheme
import com.eric.restauranteric.viewmodels.MainViewModel
import com.eric.restauranteric.views.RestaurantApp
import android.Manifest
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RestaurantEricTheme {

                var hasPermission by remember {
                    mutableStateOf(
                        Build.VERSION.SDK_INT < 37 ||
                                ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.ACCESS_LOCAL_NETWORK
                                ) == PackageManager.PERMISSION_GRANTED
                    )
                }

                val permissionLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        hasPermission = granted
                    }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 37 && !hasPermission) {
                        permissionLauncher.launch(
                            Manifest.permission.ACCESS_LOCAL_NETWORK
                        )
                    }
                }

                if (hasPermission) {
                    RestaurantApp(viewModel)
                } else {
                    Text("Waiting for local network permission...")
                }
            }
        }
    }
}
