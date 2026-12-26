package id.koperasiku.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import id.koperasiku.app.data.local.TokenStore
import id.koperasiku.app.ui.screens.auth.LoginScreen
import id.koperasiku.app.ui.screens.auth.RegisterScreen
import id.koperasiku.app.ui.screens.dashboard.DashboardScreen
import id.koperasiku.app.viewmodel.AuthViewModel
import id.koperasiku.app.viewmodel.DashboardViewModel

@Composable
fun KoperasiNavGraph(
    navController: NavHostController,
    tokenStore: TokenStore,
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onLogout: () -> Unit
) {
    val session by tokenStore.sessionFlow.collectAsState(initial = null)
    val startDestination = if (session?.accessToken.isNullOrBlank()) {
        AppRoutes.LOGIN
    } else {
        AppRoutes.DASHBOARD
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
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
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.DASHBOARD) {
            val isPengurus = session?.role.equals("pengurus", ignoreCase = true)
            DashboardScreen(
                userName = session?.nama.orEmpty().ifBlank { "Anggota" },
                userRole = session?.role.orEmpty().ifBlank { "anggota" },
                isPengurus = isPengurus,
                viewModel = dashboardViewModel,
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
    }
}
