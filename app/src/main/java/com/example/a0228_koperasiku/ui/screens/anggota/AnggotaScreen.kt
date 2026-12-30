package com.example.a0228_koperasiku.ui.screens.anggota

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
import com.example.a0228_koperasiku.viewmodel.AnggotaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnggotaScreen(viewModel: AnggotaViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAnggota() }
    Scaffold(topBar = { TopAppBar(title = { Text("Anggota") }, navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }) }) { padding ->
        if (state.isLoading && state.items.isEmpty()) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.items) { u ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(u.nama, fontWeight = FontWeight.SemiBold)
                            Text(u.email, style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(status = u.role)
                    }
                }
            }
        }
    }
}
