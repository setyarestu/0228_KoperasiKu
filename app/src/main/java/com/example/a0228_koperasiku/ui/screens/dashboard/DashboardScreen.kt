package com.example.a0228_koperasiku.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0228_koperasiku.ui.components.LoadingState
import com.example.a0228_koperasiku.ui.components.StatusBadge
import com.example.a0228_koperasiku.util.formatRupiah
import com.example.a0228_koperasiku.viewmodel.DashboardViewModel

private val ForestDark = Color(0xFF14532D)
private val ForestMid = Color(0xFF166534)
private val CanvasBg = Color(0xFFF4F6F4)
private val CardSurface = Color(0xFFFFFFFF)
private val BorderSoft = Color(0xFFE2E8E4)
private val TextMuted = Color(0xFF526058)

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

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
    LaunchedEffect(userName, userRole) {
        viewModel.setUserProfile(userName, userRole)
    }
    LaunchedEffect(Unit) {
        viewModel.loadRekap()
    }

    val displayName = state.userName.ifBlank { userName }.ifBlank { "Anggota" }
    val displayRole = state.userRole.ifBlank { userRole }.ifBlank { "Anggota" }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardSurface,
                    titleContentColor = ForestDark
                ),
                title = {
                    Text(
                        "KoperasiKu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Keluar", color = ForestMid, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading && state.rekap == null) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Halo, $displayName",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Text(
                            "Ringkasan simpanan & akses cepat",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(status = displayRole)
                }
            }

            if (state.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                state.error ?: "Gagal memuat data",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.loadRekap() }) {
                                Text("Muat ulang")
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(ForestDark, ForestMid))
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "TOTAL SALDO SIMPANAN",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFD1FAE5)
                                )
                                TextButton(
                                    onClick = { viewModel.loadRekap() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("Refresh", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Text(
                                formatRupiah(state.rekap?.totalSaldo ?: 0.0),
                                style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateSimpanan,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestMid)
                        ) {
                            Text("Simpanan", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onNavigatePinjaman,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestDark)
                        ) {
                            Text("Pinjaman", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (isPengurus) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onNavigateJenisSimpanan,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderSoft),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface)
                            ) {
                                Text("Jenis Simpanan", color = ForestDark)
                            }
                            OutlinedButton(
                                onClick = onNavigateAnggota,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderSoft),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface)
                            ) {
                                Text("Anggota", color = ForestDark)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Rincian per Jenis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
            }

            val perJenis = state.rekap?.perJenis.orEmpty()
            if (perJenis.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Belum ada rincian saldo simpanan.",
                            modifier = Modifier.padding(16.dp),
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(perJenis) { row ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                row.jenisNama.ifBlank { "Jenis #${row.jenisId}" },
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                            Text(
                                formatRupiah(row.saldo),
                                style = MaterialTheme.typography.bodyLarge.merge(TabularStyle),
                                fontWeight = FontWeight.Bold,
                                color = ForestDark
                            )
                        }
                    }
                }
            }
        }
    }
}