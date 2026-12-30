package com.example.a0228_koperasiku.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.ui.components.LoadingState
import com.example.a0228_koperasiku.ui.components.StatusBadge
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.DashboardViewModel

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
    LaunchedEffect(Unit) { viewModel.loadRekap() }
    Scaffold(topBar = { TopAppBar(title = { Text("KoperasiKu") }, actions = { TextButton(onClick = onLogout) { Text("Keluar") } }) }) { padding ->
        if (state.isLoading) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("Halo, ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    StatusBadge(status = userRole)
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Total Saldo Simpanan", style = MaterialTheme.typography.labelMedium)
                        Text(formatRupiah(state.rekap?.totalSaldo ?: 0.0), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onNavigateSimpanan, modifier = Modifier.weight(1f)) { Text("Simpanan") }
                    Button(onClick = onNavigatePinjaman, modifier = Modifier.weight(1f)) { Text("Pinjaman") }
                }
                if (isPengurus) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onNavigateJenisSimpanan, modifier = Modifier.weight(1f)) { Text("Jenis Simpanan") }
                        OutlinedButton(onClick = onNavigateAnggota, modifier = Modifier.weight(1f)) { Text("Anggota") }
                    }
                }
            }
            items(state.rekap?.perJenis.orEmpty()) { row ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(row.nama)
                        Text(formatRupiah(row.saldo), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
