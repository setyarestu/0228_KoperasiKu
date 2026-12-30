package com.example.a0228_koperasiku.ui.screens.pinjaman

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.data.remote.dto.PinjamanDto
import com.example.a0228_koperasiku.ui.components.LoadingState
import com.example.a0228_koperasiku.ui.components.StatusBadge
import com.example.a0228_koperasiku.util.formatPercent
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.PinjamanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinjamanScreen(
    isPengurus: Boolean,
    viewModel: PinjamanViewModel,
    onOpenAngsuran: (Int) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<PinjamanDto?>(null) }
    var deletingItem by remember { mutableStateOf<PinjamanDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadPinjaman() }

    LaunchedEffect(state.infoMessage, state.error) {
        val msg = state.infoMessage ?: state.error
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pinjaman", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Kembali") }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadPinjaman() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Ajukan Pinjaman")
            }
        }
    ) { padding ->
        if (state.isLoading && state.items.isEmpty()) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }

        if (state.items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Belum ada pengajuan pinjaman", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tekan tombol + untuk mengajukan pinjaman baru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.items, key = { it.id }) { p ->
                PinjamanCard(
                    item = p,
                    isPengurus = isPengurus,
                    onEdit = { editingItem = p },
                    onDelete = { deletingItem = p },
                    onOpenAngsuran = { onOpenAngsuran(p.id) },
                    onSetujui = { viewModel.setujui(p.id, 1.0) },
                    onTolak = { viewModel.tolak(p.id) }
                )
            }
        }

        if (showCreateDialog) {
            PinjamanFormDialog(
                title = "Ajukan Pinjaman",
                confirmText = "Kirim",
                initialNominal = "",
                initialTenor = "12",
                initialTujuan = "",
                onDismiss = { showCreateDialog = false },
                onConfirm = { nominal, tenor, tujuan ->
                    viewModel.ajukan(nominal, tenor, tujuan)
                    showCreateDialog = false
                }
            )
        }

        val targetEdit = editingItem
        if (targetEdit != null) {
            PinjamanFormDialog(
                title = "Edit Pinjaman #${targetEdit.id}",
                confirmText = "Simpan",
                initialNominal = targetEdit.jumlah.toLong().toString(),
                initialTenor = targetEdit.tenorBulan.toString(),
                initialTujuan = targetEdit.tujuan,
                onDismiss = { editingItem = null },
                onConfirm = { nominal, tenor, tujuan ->
                    viewModel.editPinjaman(
                        id = targetEdit.id,
                        nominalText = nominal,
                        tenorText = tenor,
                        keterangan = tujuan,
                        dokumenPath = targetEdit.dokumenPath
                    )
                    editingItem = null
                }
            )
        }

        val targetDelete = deletingItem
        if (targetDelete != null) {
            AlertDialog(
                onDismissRequest = { deletingItem = null },
                title = { Text("Hapus Pinjaman #${targetDelete.id}?") },
                text = {
                    Text(
                        "Pengajuan ${formatRupiah(targetDelete.jumlah)} (${targetDelete.tenorBulan} bln) akan dihapus permanen."
                    )
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            viewModel.hapusPinjaman(targetDelete.id)
                            deletingItem = null
                        }
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deletingItem = null }) { Text("Batal") }
                }
            )
        }
    }
}

@Composable
private fun PinjamanCard(
    item: PinjamanDto,
    isPengurus: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenAngsuran: () -> Unit,
    onSetujui: () -> Unit,
    onTolak: () -> Unit
) {
    val isMenunggu = item.status.equals("menunggu", true) || item.status.equals("pending", true)
    val isDisetujui = item.status.equals("disetujui", true)

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pinjaman #${item.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (!item.namaAnggota.isNullOrBlank()) {
                        Text(
                            item.namaAnggota,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusBadge(status = item.status)
            }

            Text(
                formatRupiah(item.jumlah),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "${item.tenorBulan} bln • Bunga ${formatPercent(item.bungaPersen)}" +
                    (item.tanggalPengajuan?.let { " • $it" } ?: ""),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (item.tujuan.isNotBlank()) {
                Text("Tujuan: ${item.tujuan}", style = MaterialTheme.typography.bodyMedium)
            }

            if (!item.alasanPenolakan.isNullOrBlank()) {
                Text(
                    "Alasan ditolak: ${item.alasanPenolakan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isMenunggu || isPengurus) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Pinjaman")
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Pinjaman",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isDisetujui) {
                        OutlinedButton(onClick = onOpenAngsuran) { Text("Angsuran") }
                    }
                    if (isPengurus && isMenunggu) {
                        Button(onClick = onSetujui) { Text("Setujui") }
                        OutlinedButton(onClick = onTolak) { Text("Tolak") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinjamanFormDialog(
    title: String,
    confirmText: String,
    initialNominal: String,
    initialTenor: String,
    initialTujuan: String,
    onDismiss: () -> Unit,
    onConfirm: (nominal: String, tenor: String, tujuan: String) -> Unit
) {
    var nominal by remember(initialNominal) { mutableStateOf(initialNominal) }
    var tenor by remember(initialTenor) { mutableStateOf(initialTenor) }
    var tujuan by remember(initialTujuan) { mutableStateOf(initialTujuan) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nominal,
                    onValueChange = { nominal = it },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tenor,
                    onValueChange = { tenor = it },
                    label = { Text("Tenor (bulan)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tujuan,
                    onValueChange = { tujuan = it },
                    label = { Text("Tujuan / Keterangan") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(nominal, tenor, tujuan) }) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}