package id.koperasiku.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.koperasiku.app.ui.components.LoadingState
import id.koperasiku.app.ui.components.StatusBadge
import id.koperasiku.app.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userName: String,
    userRole: String,
    isPengurus: Boolean,
    viewModel: DashboardViewModel,
    onNavigateSimpanan: () -> Unit,
    onNavigatePinjaman: () -> Unit,
    onNavigateJenisSimpanan: () -> Unit,
    onNavigateAnggota: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRekap()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KoperasiKu") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Keluar")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingState(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Halo, ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Ringkasan simpanan & menu cepat", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusBadge(status = userRole)
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Saldo Simpanan", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        val total = state.rekap?.totalSaldo ?: 0.0
                        Text(
                            text = "Rp ",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            state.error?.let { err ->
                item {
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                Text("Menu Cepat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onNavigateSimpanan, modifier = Modifier.weight(1f)) {
                        Text("Simpanan")
                    }
                    Button(onClick = onNavigatePinjaman, modifier = Modifier.weight(1f)) {
                        Text("Pinjaman")
                    }
                }
                if (isPengurus) {
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onNavigateJenisSimpanan, modifier = Modifier.weight(1f)) {
                            Text("Jenis Simpanan")
                        }
                        OutlinedButton(onClick = onNavigateAnggota, modifier = Modifier.weight(1f)) {
                            Text("Anggota")
                        }
                    }
                }
            }

            val perJenis = state.rekap?.perJenis.orEmpty()
            if (perJenis.isNotEmpty()) {
                item {
                    Text("Rincian per Jenis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(perJenis) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.nama, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Rp ",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
