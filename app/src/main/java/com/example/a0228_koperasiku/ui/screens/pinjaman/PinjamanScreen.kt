package com.example.a0228_koperasiku.ui.screens.pinjaman

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.io.File
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.data.remote.dto.PinjamanDto
import com.example.a0228_koperasiku.ui.components.LoadingState
import com.example.a0228_koperasiku.ui.components.StatusBadge
import com.example.a0228_koperasiku.util.formatPercent
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.PinjamanViewModel

private val ForestDark = Color(0xFF14532D)
private val ForestMid = Color(0xFF166534)
private val CanvasBg = Color(0xFFF4F6F4)
private val CardSurface = Color(0xFFFFFFFF)
private val BorderSoft = Color(0xFFE2E8E4)
private val TextMuted = Color(0xFF526058)
private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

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
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.loadPinjaman() }

    LaunchedEffect(state.error) {
        val msg = state.error
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = CanvasBg,
            topBar = {
                TopAppBar(
                    title = { Text("Pinjaman", fontWeight = FontWeight.Bold, color = ForestDark) },
                    navigationIcon = {
                        TextButton(onClick = onBack) {
                            Text("Kembali", color = ForestMid, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadPinjaman() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = ForestMid)
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        Log.d("PINJAMAN_UI", "FAB clicked")
                        showCreateDialog = true
                    },
                    containerColor = ForestMid,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajukan Pinjaman")
                }
            }
        ) { padding ->
            when {
                state.isLoading && state.items.isEmpty() -> {
                    LoadingState(Modifier.padding(padding))
                }
                state.items.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, BorderSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Belum ada pengajuan pinjaman",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Tekan tombol + untuk mengajukan pinjaman baru.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
                else -> {
                    val q = searchQuery.trim().lowercase()
                    val filteredItems = if (q.isBlank()) state.items else state.items.filter {
                        it.tujuan.lowercase().contains(q) ||
                            it.status.lowercase().contains(q) ||
                            it.id.toString().contains(q)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            placeholder = { Text("Cari tujuan, status, atau #ID...") },
                            singleLine = true
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredItems, key = { it.id }) { p ->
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
                    }
                }
            }
        }

        if (showCreateDialog) {
            Log.d("PINJAMAN_UI", "Rendering create dialog")
            PinjamanFormDialog(
                title = "Ajukan Pinjaman",
                confirmText = "Kirim",
                initialNominal = "",
                initialTenor = "12",
                initialTujuan = "",
                onDismiss = { showCreateDialog = false },
                onConfirm = { nominal, tenor, tujuan, dokumenPath ->
                    Log.d("PINJAMAN_UI", "ajukan: $nominal, $tenor, $tujuan, doc=$dokumenPath")
                    viewModel.ajukan(nominal, tenor, tujuan, dokumenPath)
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
                onConfirm = { nominal, tenor, tujuan, dokumenPath ->
                    viewModel.editPinjaman(
                        id = targetEdit.id,
                        nominalText = nominal,
                        tenorText = tenor,
                        keterangan = tujuan,
                        dokumenPath = dokumenPath ?: targetEdit.dokumenPath
                    )
                    editingItem = null
                }
            )
        }

        val targetDelete = deletingItem
        if (targetDelete != null) {
            AlertDialog(
                onDismissRequest = { deletingItem = null },
                containerColor = CardSurface,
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

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier.fillMaxWidth()
    ) {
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
                            color = TextMuted
                        )
                    }
                }
                StatusBadge(status = item.status)
            }

            Text(
                formatRupiah(item.jumlah),
                style = MaterialTheme.typography.headlineSmall.merge(TabularStyle),
                fontWeight = FontWeight.Bold,
                color = ForestDark
            )

            Text(
                "${item.tenorBulan} bln \u2022 Bunga ${formatPercent(item.bungaPersen).ifBlank { if (item.status.equals("Menunggu", true)) "Menunggu" else "0%" }}" +
                    (item.tanggalPengajuan?.let { " \u2022 $it" } ?: ""),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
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

            HorizontalDivider(color = BorderSoft)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isMenunggu || isPengurus) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Pinjaman", tint = ForestDark)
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
                        Button(
                            onClick = onSetujui,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestMid)
                        ) { Text("Setujui") }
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
    initialDokumenPath: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (nominal: String, tenor: String, tujuan: String, dokumenPath: String?) -> Unit
) {
    val context = LocalContext.current
    var nominal by remember(initialNominal) { mutableStateOf(initialNominal) }
    var tenor by remember(initialTenor) { mutableStateOf(initialTenor) }
    var tujuan by remember(initialTujuan) { mutableStateOf(initialTujuan) }
    var dokumenPath by remember(initialDokumenPath) { mutableStateOf(initialDokumenPath) }
    var formError by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val copied = copyDokumenIfValid(context, uri, maxBytes = 5L * 1024L * 1024L)
        copied.onSuccess { path ->
            dokumenPath = path
            formError = null
        }.onFailure { err ->
            formError = err.message ?: "Gagal memilih dokumen"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nominal,
                    onValueChange = { nominal = it; formError = null },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tenor,
                    onValueChange = { tenor = it; formError = null },
                    label = { Text("Tenor (bulan)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = tujuan,
                    onValueChange = { tujuan = it; formError = null },
                    label = { Text("Tujuan / Keterangan") },
                    singleLine = true
                )
                OutlinedButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (dokumenPath == null) "Pilih Dokumen (PDF/Gambar, maks 5 MB)" else "Ganti Dokumen Pendukung")
                }
                if (!dokumenPath.isNullOrBlank()) {
                    Text(
                        text = "Lampiran: ${File(dokumenPath ?: "").name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestDark
                    )
                }
                if (formError != null) {
                    Text(
                        formError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanNominal = nominal.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    val cleanTenor = tenor.filter { it.isDigit() }.toIntOrNull() ?: 0
                    when {
                        cleanNominal <= 0L -> formError = "Nominal harus lebih dari 0"
                        cleanTenor <= 0 -> formError = "Tenor minimal 1 bulan"
                        tujuan.isBlank() -> formError = "Tujuan wajib diisi"
                        else -> onConfirm(cleanNominal.toString(), cleanTenor.toString(), tujuan.trim(), dokumenPath)
                    }
                }
            ) {
                Text(confirmText, color = ForestDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextMuted) }
        }
    )
}

private fun copyDokumenIfValid(context: Context, uri: Uri, maxBytes: Long): Result<String> = runCatching {
    val resolver = context.contentResolver
    val mime = resolver.getType(uri).orEmpty()
    val isAllowedMime = mime == "application/pdf" || mime.startsWith("image/")
    if (!isAllowedMime && mime.isNotBlank()) {
        error("Format harus PDF atau gambar (maks 5 MB)")
    }

    var displayName = "dokumen_${System.currentTimeMillis()}"
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0) {
                cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
            }
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                val size = cursor.getLong(sizeIdx)
                if (size > maxBytes) error("Ukuran dokumen melebihi batas 5 MB")
            }
        }
    }

    val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val dir = File(context.filesDir, "docs").apply { mkdirs() }
    val outFile = File(dir, "${System.currentTimeMillis()}_$safeName")

    resolver.openInputStream(uri)?.use { input ->
        outFile.outputStream().use { output ->
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    outFile.delete()
                    error("Ukuran dokumen melebihi batas 5 MB")
                }
                output.write(buffer, 0, read)
            }
        }
    } ?: error("Tidak bisa membaca file terpilih")

    outFile.absolutePath
}