package com.kitcheninventory.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kitcheninventory.ui.screens.camera.CameraScreen
import com.kitcheninventory.ui.screens.foodwaste.FoodWasteScreen
import com.kitcheninventory.ui.screens.inventory.InventoryScreen
import com.kitcheninventory.ui.screens.mealplan.MealPlanScreen
import com.kitcheninventory.ui.screens.recipes.RecipesScreen
import com.kitcheninventory.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Inventory : Screen("inventory", "Inventory", Icons.Default.Kitchen)
    data object Recipes : Screen("recipes", "Recipes", Icons.Default.MenuBook)
    data object Camera : Screen("camera", "Scan", Icons.Default.CameraAlt)
    data object MealPlan : Screen("meal_plan", "Meal Plan", Icons.Default.CalendarMonth)
    data object FoodWaste : Screen("food_waste", "Waste", Icons.Default.DeleteSweep)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    Screen.Inventory,
    Screen.Recipes,
    Screen.MealPlan,
    Screen.FoodWaste,
    Screen.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenInventoryApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Inventory.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Inventory.route) {
                InventoryScreen(
                    onNavigateToCamera = {
                        navController.navigate(Screen.Camera.route)
                    }
                )
            }
            composable(Screen.Recipes.route) {
                RecipesScreen()
            }
            composable(Screen.Camera.route) {
                CameraScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.MealPlan.route) {
                MealPlanScreen()
            }
            composable(Screen.FoodWaste.route) {
                FoodWasteScreen(
                    onNavigateToCamera = {
                        navController.navigate(Screen.Camera.route)
                    }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
