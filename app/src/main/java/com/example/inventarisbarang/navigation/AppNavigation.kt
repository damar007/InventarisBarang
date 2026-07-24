package com.example.inventarisbarang.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inventarisbarang.data.BarangRepository
import com.example.inventarisbarang.screen.DaftarBarangScreen
import com.example.inventarisbarang.screen.DetailBarangScreen
import com.example.inventarisbarang.screen.TambahBarangScreen

@Composable
fun AppNavigation(repository: BarangRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "daftar") {
        composable("daftar") {
            DaftarBarangScreen(
                repository = repository,
                onNavigateToTambah = { navController.navigate("tambah") },
                onNavigateToDetail = { id -> navController.navigate("detail/$id") }
            )
        }
        composable("tambah") {
            TambahBarangScreen(
                repository = repository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: return@composable
            DetailBarangScreen(
                barangId = id,
                repository = repository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { editId -> navController.navigate("edit/$editId") }
            )
        }
        composable(
            "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: return@composable
            TambahBarangScreen(
                barangId = id,
                repository = repository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
