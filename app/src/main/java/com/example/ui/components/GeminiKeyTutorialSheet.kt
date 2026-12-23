package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent

@Composable
fun GeminiKeyTutorialSheet(
    onDismiss: () -> Unit
) {
    val s = LocalBzoneStrings.current
    val context = LocalContext.current

    val steps = if (s.isIndonesian) listOf(
        "1" to ("Buka Google AI Studio" to "Kunjungi aistudio.google.com/apikey melalui browser di HP atau laptop Anda, lalu masuk dengan akun Google."),
        "2" to ("Buat API Key Baru" to "Ketuk tombol \"Create API key\" → pilih project baru atau yang sudah ada → salin kode panjang yang diawali \"AIza...\"."),
        "3" to ("Tempel di Pengaturan BZONE" to "Kembali ke BZONE CHESS → Pengaturan → bagian \"API Key Gemini Sendiri\" → tempel kode di kolom input lalu ketuk Simpan."),
        "4" to ("Pilih Model & Tes Koneksi" to "Model disarankan: gemini-2.5-flash (cepat & hemat kuota). Tekan \"Tes Koneksi\" untuk memastikan API Key aktif."),
        "5" to ("Pakai Gratis / Reset Kapan Saja" to "Jika kolom API Key dikosongkan, aplikasi otomatis memakai jalur bawaan Firebase AI Logic. Permainan catur tetap 100% bisa dimainkan offline.")
    ) else listOf(
        "1" to ("Open Google AI Studio" to "Visit aistudio.google.com/apikey in your browser and sign in with your Google account."),
        "2" to ("Create a New API Key" to "Click \"Create API key\" → select or create a project → copy the generated key starting with \"AIza...\"."),
        "3" to ("Paste into BZONE Settings" to "Return to BZONE CHESS → Settings → \"Custom Gemini API Key\" → paste the key and tap Save."),
        "4" to ("Choose Model & Test" to "Recommended model: gemini-2.5-flash (fast & low latency). Tap \"Test Connection\" to verify your key."),
        "5" to ("Fallback Anytime" to "Leave the field blank to use the built-in Firebase AI Logic coach automatically. Core chess always stays 100% offline.")
    )

    GlassBottomSheet(onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = GrandmasterAccent,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = if (s.isIndonesian) "Tutorial API Key Gemini" else "Gemini API Key Tutorial",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (s.isIndonesian) "Pakai API Key sendiri — aman di perangkat Anda" else "Bring your own key — stored locally on device",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            steps.forEach { (num, pair) ->
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = GrandmasterAccent.copy(alpha = 0.18f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, GrandmasterAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = GrandmasterAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pair.first,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pair.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            color = EmeraldWin.copy(alpha = 0.10f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldWin.copy(alpha = 0.40f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = EmeraldWin,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (s.isIndonesian) {
                        "Privasi & Keamanan: API Key yang Anda ketik hanya tersimpan lokal di DataStore HP Anda (tidak ditanam di APK dan tidak dikirim ke server pihak ketiga). Jangan bagikan API Key ke orang lain."
                    } else {
                        "Privacy & Security: Your API key is stored strictly locally on this device (never bundled into the APK). Keep your key private and do not share it publicly."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidGlassButton(
                text = if (s.isIndonesian) "Buka AI Studio" else "Open AI Studio",
                icon = Icons.Rounded.OpenInNew,
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey"))
                        context.startActivity(intent)
                    }
                },
                testTag = "open_ai_studio_button",
                modifier = Modifier.weight(1f)
            )
            LiquidGlassButton(
                text = if (s.isIndonesian) "Tutup" else "Close",
                primary = false,
                onClick = onDismiss,
                modifier = Modifier.weight(0.75f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
