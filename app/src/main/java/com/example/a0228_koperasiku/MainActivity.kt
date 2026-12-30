package com.example.a0228_koperasiku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.a0228_koperasiku.ui.navigation.KoperasiNavGraph
import com.example.a0228_koperasiku.ui.theme.KoperasiKuTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as KoperasiApp

        setContent {
            KoperasiKuTheme {
                val navController = rememberNavController()
                KoperasiNavGraph(
                    navController = navController,
                    tokenStore = app.tokenStore,
                    container = app.container,
                    onLogout = {
                        lifecycleScope.launch {
                            app.container.authRepository.logout()
                        }
                    }
                )
            }
        }
    }
}
