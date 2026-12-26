package id.koperasiku.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val normalized = status.lowercase()
    val (bg, fg) = when (normalized) {
        "disetujui", "lunas", "aktif", "setor" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "pending", "menunggu" -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
        "ditolak", "tarik", "nonaktif" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color(0xFFECEFF1) to Color(0xFF455A64)
    }

    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier, message: String = "Memuat data...") {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}
