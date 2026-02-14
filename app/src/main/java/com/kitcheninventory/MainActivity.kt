package com.kitcheninventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kitcheninventory.ui.navigation.KitchenInventoryApp
import com.kitcheninventory.ui.theme.KitchenInventoryTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KitchenInventoryTheme {
                KitchenInventoryApp()
            }
        }
    }
}
