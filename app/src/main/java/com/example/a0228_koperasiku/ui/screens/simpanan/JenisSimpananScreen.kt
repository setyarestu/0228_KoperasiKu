package com.example.a0228_koperasiku.ui.screens.simpanan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.SimpananViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JenisSimpananScreen(viewModel: SimpananViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var nama by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }
    var nominalDefault by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadAll() }
    Scaffold(topBar = { TopAppBar(title = { Text("Jenis Simpanan") }, navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = keterangan, onValueChange = { keterangan = it }, label = { Text("Keterangan") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = nominalDefault, onValueChange = { nominalDefault = it }, label = { Text("Nominal Default") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { viewModel.addJenisSimpanan(nama, keterangan, nominalDefault); nama = ""; keterangan = ""; nominalDefault = "" }, modifier = Modifier.fillMaxWidth()) { Text("Tambah") }
                    }
                }
            }
            items(state.jenisList) { j ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(j.nama, fontWeight = FontWeight.SemiBold)
                        j.nominalDefault?.let { Text("Default: ") }
                    }
                }
            }
        }
    }
}
