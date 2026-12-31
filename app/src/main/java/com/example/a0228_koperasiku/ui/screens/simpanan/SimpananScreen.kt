package com.example.a0228_koperasiku.ui.screens.simpanan

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.ui.components.LoadingState
import com.example.a0228_koperasiku.ui.components.StatusBadge
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.SimpananViewModel

private val ForestDark = Color(0xFF14532D)
private val ForestMid = Color(0xFF166534)
private val CanvasBg = Color(0xFFF4F6F4)
private val CardSurface = Color(0xFFFFFFFF)
private val BorderSoft = Color(0xFFE2E8E4)
private val TextMuted = Color(0xFF526058)
private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpananScreen(viewModel: SimpananViewModel, isPengurus: Boolean = false, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var deleteTarget by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    var showDialog by remember { mutableStateOf(false) }
    var tipe by remember { mutableStateOf("setor") }
    var jenisId by remember { mutableStateOf(0) }
    var nominal by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.loadAll() }
    LaunchedEffect(state.jenisList) {
        if (jenisId == 0 && state.jenisList.isNotEmpty()) {
            jenisId = state.jenisList.first().id
        }
    }
    LaunchedEffect(state.infoMessage, state.error) {
        val msg = state.infoMessage ?: state.error
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val totalSetor = state.items.filter { it.tipe.equals("setor", ignoreCase = true) }.sumOf { it.jumlah }
    val totalTarik = state.items.filter { it.tipe.equals("tarik", ignoreCase = true) }.sumOf { it.jumlah }

    Scaffold(
        containerColor = CanvasBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardSurface,
                    titleContentColor = ForestDark
                ),
                title = { Text("Simpanan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Kembali", color = ForestMid, fontWeight = FontWeight.SemiBold)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            exportSimpananCsv(
                                context = context,
                                items = state.items,
                                totalSetor = totalSetor,
                                totalTarik = totalTarik,
                                onResult = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                        }
                    ) {
                        Text("Ekspor CSV", color = ForestDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (listState.firstVisibleItemIndex > 0) {
                    SmallFloatingActionButton(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        containerColor = CardSurface,
                        contentColor = ForestDark
                    ) { Text("^", fontWeight = FontWeight.Bold) }
                }
                if (isPengurus) {
                    FloatingActionButton(
                        onClick = { showDialog = true },
                        containerColor = ForestMid,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("+", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading && state.items.isEmpty()) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Setor", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            Text(
                                formatRupiah(totalSetor),
                                style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                                fontWeight = FontWeight.Bold,
                                color = ForestDark
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Tarik", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            Text(
                                formatRupiah(totalTarik),
                                style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
            }

            if (state.items.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Belum ada transaksi simpanan. Tekan + untuk mencatat.",
                            modifier = Modifier.padding(18.dp),
                            color = TextMuted
                        )
                    }
                }
            } else {
                                val q = searchQuery.trim().lowercase()
                val filteredItems = if (q.isBlank()) state.items else state.items.filter { item ->
                    val lbl = (item.namaJenis ?: item.jenisSimpanan?.nama ?: "").lowercase()
                    lbl.contains(q) || item.tipe.lowercase().contains(q) || item.id.toString().contains(q)
                }
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari jenis, tipe, atau #ID...") },
                        singleLine = true
                    )
                }
                items(filteredItems) { item ->
                    val labelJenis = item.namaJenis
                        ?: item.jenisSimpanan?.nama
                        ?: "Jenis #${item.jenisId}"
                    val subInfo = listOfNotNull(
                        item.keterangan?.takeIf { it.isNotBlank() },
                        item.tanggal?.take(10)?.takeIf { it.isNotBlank() }
                    ).joinToString(" • ").ifBlank { "Transaksi #${item.id}" }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(labelJenis, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                Text(subInfo, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    formatRupiah(item.jumlah),
                                    style = MaterialTheme.typography.bodyLarge.merge(TabularStyle),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827)
                                )
                                StatusBadge(status = item.tipe)
                                if (isPengurus) {
                                TextButton(
                                    onClick = { deleteTarget = item.id to labelJenis },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        "Hapus",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                containerColor = CardSurface,
                title = { Text("Transaksi Simpanan", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = tipe == "setor",
                                onClick = { tipe = "setor" },
                                label = { Text("Setor") }
                            )
                            FilterChip(
                                selected = tipe == "tarik",
                                onClick = { tipe = "tarik" },
                                label = { Text("Tarik") }
                            )
                        }

                        if (state.jenisList.isNotEmpty()) {
                            Text("Jenis Simpanan", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.jenisList) { j ->
                                    FilterChip(
                                        selected = jenisId == j.id,
                                        onClick = { jenisId = j.id },
                                        label = { Text(j.nama) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = nominal,
                            onValueChange = { nominal = it },
                            label = { Text("Nominal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = keterangan,
                            onValueChange = { keterangan = it },
                            label = { Text("Keterangan") },
                            singleLine = true

                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.submitTransaksi(jenisId, tipe, nominal, keterangan)
                            nominal = ""
                            keterangan = ""
                            showDialog = false
                        }
                    ) {
                        Text("Simpan", color = ForestDark, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Batal", color = TextMuted)
                    }
                }
            )
        }
    }

    deleteTarget?.let { (targetId, targetLabel) ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Simpanan") },
            text = { Text("Hapus transaksi #$targetId ($targetLabel)?") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    Log.d("SIMPANAN_DBG", "confirm delete id=$targetId")
                    viewModel.hapusSimpanan(targetId)
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}

private fun csvEscape(value: String): String {
    val safe = value.replace("\"", "\"\"")
    return "\"$safe\""
}

private fun <T : Any> readProp(obj: T, vararg names: String): String {
    for (name in names) {
        val value = runCatching {
            val getter = obj.javaClass.methods.firstOrNull {
                it.parameterCount == 0 && it.name.equals("get${name.replaceFirstChar { c -> c.uppercase() }}", ignoreCase = true)
            }
            getter?.invoke(obj) ?: obj.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(obj)
        }.getOrNull()
        if (value != null) {
            if (value is String) return value
            if (value is Number || value is Boolean) return value.toString()
            val nestedNama = runCatching {
                val m = value.javaClass.methods.firstOrNull { it.parameterCount == 0 && it.name == "getNama" }
                m?.invoke(value)?.toString()
            }.getOrNull()
            return nestedNama ?: value.toString()
        }
    }
    return ""
}

private fun <T : Any> exportSimpananCsv(
    context: Context,
    items: List<T>,
    totalSetor: Double,
    totalTarik: Double,
    onResult: (String) -> Unit
) {
    runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "rekap_simpanan_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("id,jenis,tipe,jumlah,tanggal,keterangan")
        items.forEach { item ->
            val idVal = readProp(item, "id")
            val jenis = readProp(item, "namaJenis", "jenisSimpanan", "jenisNama", "jenis")
            val tipeVal = readProp(item, "tipe", "jenisTransaksi")
            val jumlahVal = readProp(item, "jumlah", "nominal")
            val tgl = readProp(item, "tanggal", "createdAt", "tgl")
            val ket = readProp(item, "keterangan", "catatan")
            sb.appendLine(
                listOf(
                    csvEscape(idVal),
                    csvEscape(jenis),
                    csvEscape(tipeVal),
                    csvEscape(jumlahVal),
                    csvEscape(tgl),
                    csvEscape(ket)
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("RINGKASAN,TOTAL_SETOR,TOTAL_TARIK,SALDO_BERSIH")
        sb.appendLine("Rekap,$totalSetor,$totalTarik,${totalSetor - totalTarik}")
        file.writeText(sb.toString(), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Bagikan / Buka Rekap CSV").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        onResult("CSV tersimpan: ${file.name}")
    }.onFailure { err ->
        onResult("Gagal ekspor CSV: ${err.message ?: "error"}")
    }
}