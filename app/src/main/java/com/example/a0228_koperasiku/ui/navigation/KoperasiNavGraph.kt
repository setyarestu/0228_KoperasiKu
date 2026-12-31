package com.example.a0228_koperasiku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.a0228_koperasiku.data.local.TokenStore
import com.example.a0228_koperasiku.di.AppContainer
import com.example.a0228_koperasiku.ui.screens.anggota.AnggotaScreen
import com.example.a0228_koperasiku.ui.screens.auth.LoginScreen
import com.example.a0228_koperasiku.ui.screens.auth.RegisterScreen
import com.example.a0228_koperasiku.ui.screens.dashboard.DashboardScreen
import com.example.a0228_koperasiku.ui.screens.pinjaman.AngsuranScreen
import com.example.a0228_koperasiku.ui.screens.pinjaman.PinjamanScreen
import com.example.a0228_koperasiku.ui.screens.simpanan.JenisSimpananScreen
import com.example.a0228_koperasiku.ui.screens.simpanan.SimpananScreen

@Composable
fun KoperasiNavGraph(
    navController: NavHostController,
    tokenStore: TokenStore,
    container: AppContainer,
    onLogout: () -> Unit
) {
    val session by tokenStore.sessionFlow.collectAsState(initial = null)
    val startDestination = if (session?.accessToken.isNullOrBlank()) {
        AppRoutes.LOGIN
    } else {
        AppRoutes.DASHBOARD
    }
    val isPengurus = session?.role.equals("pengurus", ignoreCase = true)

    NavHost(navController = navController, startDestination = startDestination) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = container.authViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoutes.DASHBOARD) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.REGISTER)
                }
            )
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                viewModel = container.authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.DASHBOARD) {
            DashboardScreen(
                userName = session?.nama.orEmpty().ifBlank { "Anggota" },
                userRole = session?.role.orEmpty().ifBlank { "anggota" },
                isPengurus = isPengurus,
                viewModel = container.dashboardViewModel,
                onNavigateSimpanan = { navController.navigate(AppRoutes.SIMPANAN) },
                onNavigatePinjaman = { navController.navigate(AppRoutes.PINJAMAN) },
                onNavigateJenisSimpanan = { navController.navigate(AppRoutes.JENIS_SIMPANAN) },
                onNavigateAnggota = { navController.navigate(AppRoutes.ANGGOTA) },
                onLogout = {
                    onLogout()
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.SIMPANAN) {
            SimpananScreen(
                viewModel = container.simpananViewModel,
                isPengurus = isPengurus,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.JENIS_SIMPANAN) {
            JenisSimpananScreen(
                viewModel = container.simpananViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.PINJAMAN) {
            PinjamanScreen(
                isPengurus = isPengurus,
                viewModel = container.pinjamanViewModel,
                onOpenAngsuran = { id -> navController.navigate(AppRoutes.angsuran(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.ANGSURAN,
            arguments = listOf(navArgument("pinjamanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val pinjamanId = backStackEntry.arguments?.getInt("pinjamanId") ?: 0
            AngsuranScreen(
                pinjamanId = pinjamanId,
                viewModel = container.angsuranViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.ANGGOTA) {
            AnggotaScreen(
                viewModel = container.anggotaViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
