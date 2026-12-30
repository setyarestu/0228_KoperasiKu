package com.example.a0228_koperasiku.ui.screens.pinjaman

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
import com.example.a0228_koperasiku.viewmodel.AngsuranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AngsuranScreen(pinjamanId: Int, viewModel: AngsuranViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(pinjamanId) { viewModel.loadAngsuran(pinjamanId) }
    Scaffold(topBar = { TopAppBar(title = { Text("Angsuran #") }, navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }) }) { padding ->
        if (state.isLoading && state.items.isEmpty()) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.items) { a ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Angsuran ke-", fontWeight = FontWeight.SemiBold)
                            Text(formatRupiah(a.nominal))
                        }
                        Column {
                            StatusBadge(status = a.status)
                            if (!a.status.equals("lunas", true)) {
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = { viewModel.bayar(pinjamanId, a.id) }) { Text("Bayar") }
                            }
                        }
                    }
                }
            }
        }
    }
}
