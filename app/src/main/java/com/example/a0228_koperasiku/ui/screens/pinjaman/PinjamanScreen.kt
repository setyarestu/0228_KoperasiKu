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
import com.example.a0228_koperasiku.util.formatPercent
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.PinjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinjamanScreen(isPengurus: Boolean, viewModel: PinjamanViewModel, onOpenAngsuran: (Int) -> Unit, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var nominal by remember { mutableStateOf("") }
    var tenor by remember { mutableStateOf("12") }
    var keterangan by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadPinjaman() }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Pinjaman") }, navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }) },
        floatingActionButton = { FloatingActionButton(onClick = { showDialog = true }) { Text("+") } }
    ) { padding ->
        if (state.isLoading && state.items.isEmpty()) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.items) { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pinjaman #", fontWeight = FontWeight.Bold)
                            StatusBadge(status = p.status)
                        }
                        Text(" •  bln • ")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (p.status.equals("disetujui", true)) OutlinedButton(onClick = { onOpenAngsuran(p.id) }) { Text("Angsuran") }
                            if (isPengurus && p.status.equals("pending", true)) {
                                Button(onClick = { viewModel.setujui(p.id, 1.0) }) { Text("Setujui") }
                                OutlinedButton(onClick = { viewModel.tolak(p.id) }) { Text("Tolak") }
                            }
                        }
                    }
                }
            }
        }
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Ajukan Pinjaman") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nominal, onValueChange = { nominal = it }, label = { Text("Nominal") })
                        OutlinedTextField(value = tenor, onValueChange = { tenor = it }, label = { Text("Tenor (bulan)") })
                        OutlinedTextField(value = keterangan, onValueChange = { keterangan = it }, label = { Text("Keterangan") })
                    }
                },
                confirmButton = { TextButton(onClick = { viewModel.ajukan(nominal, tenor, keterangan); nominal = ""; keterangan = ""; showDialog = false }) { Text("Kirim") } },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
            )
        }
    }
}
