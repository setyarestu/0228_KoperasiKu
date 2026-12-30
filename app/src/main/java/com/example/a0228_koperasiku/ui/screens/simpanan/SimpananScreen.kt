package com.example.a0228_koperasiku.ui.screens.simpanan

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
import com.example.a0228_koperasiku.viewmodel.SimpananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpananScreen(viewModel: SimpananViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var tipe by remember { mutableStateOf("setor") }
    var jenisId by remember { mutableStateOf(0) }
    var nominal by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadAll() }
    LaunchedEffect(state.jenisList) { if (jenisId == 0 && state.jenisList.isNotEmpty()) jenisId = state.jenisList.first().id }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Simpanan") }, navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }) },
        floatingActionButton = { FloatingActionButton(onClick = { showDialog = true }) { Text("+") } }
    ) { padding ->
        if (state.isLoading && state.items.isEmpty()) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.items) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(item.jenisSimpanan?.nama ?: "Jenis #", fontWeight = FontWeight.SemiBold)
                            Text(item.keterangan ?: item.tanggal.orEmpty(), style = MaterialTheme.typography.bodySmall)
                        }
                        Column {
                            Text(formatRupiah(item.nominal), fontWeight = FontWeight.Bold)
                            StatusBadge(status = item.tipe)
                        }
                    }
                }
            }
        }
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Transaksi Simpanan") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = tipe == "setor", onClick = { tipe = "setor" }, label = { Text("Setor") })
                            FilterChip(selected = tipe == "tarik", onClick = { tipe = "tarik" }, label = { Text("Tarik") })
                        }
                        OutlinedTextField(value = nominal, onValueChange = { nominal = it }, label = { Text("Nominal") })
                        OutlinedTextField(value = keterangan, onValueChange = { keterangan = it }, label = { Text("Keterangan") })
                    }
                },
                confirmButton = { TextButton(onClick = { viewModel.submitTransaksi(jenisId, tipe, nominal, keterangan); nominal = ""; keterangan = ""; showDialog = false }) { Text("Simpan") } },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
            )
        }
    }
}
