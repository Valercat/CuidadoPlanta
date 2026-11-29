package com.pdm0126.cuidado_planta.Navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pdm0126.cuidado_planta.Components.AppTopBar
import com.pdm0126.cuidado_planta.Screens.Menu.MenuScreen
import com.pdm0126.cuidado_planta.Screens.Plant.PlantScreen

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                showBack = currentRoute == Routes.PLANT,
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MENU,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.MENU) {
                MenuScreen(
                    onOpenPlant = { id -> navController.navigate(Routes.plant(id)) }
                )
            }
            composable(
                route = Routes.PLANT,
                arguments = listOf(
                    navArgument(Routes.ARG_ORCHID_ID) { type = NavType.StringType }
                )
            ) {
                PlantScreen()
            }
        }
    }
}
