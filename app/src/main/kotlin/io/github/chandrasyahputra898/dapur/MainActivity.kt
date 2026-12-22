package io.github.chandrasyahputra898.dapur

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.chandrasyahputra898.dapur.tema.TemaDapur

/** Satu-satunya Activity aplikasi (PRD 9). Layar lain adalah Composable. */
class MainActivity : ComponentActivity() {
    /** Teks dari menu bagikan Android yang belum diterima AplikasiDapur (SM-1). */
    private var dibagikan by mutableStateOf<TautanDibagikan?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Tampilan sampai tepi layar di semua versi; jarak aman diberi oleh Scaffold dan Composable.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Setelah layar diputar, lembar simpan dipulihkan AplikasiDapur sendiri; jangan dibaca dua kali.
        if (savedInstanceState == null) dibagikan = bacaDibagikan(intent)
        setContent {
            TemaDapur {
                AplikasiDapur(
                    gudang = remember { GudangAndroid(applicationContext) },
                    dibagikan = dibagikan,
                    onDibagikanDiterima = { dibagikan = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        bacaDibagikan(intent)?.let { dibagikan = it }
    }
}

/** Teks [Intent.ACTION_SEND] dan judul dari aplikasi pengirim; null untuk pembukaan biasa. */
private fun bacaDibagikan(intent: Intent?): TautanDibagikan? {
    if (intent?.action != Intent.ACTION_SEND) return null
    val teks = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
    val judul = intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: intent.getStringExtra(Intent.EXTRA_TITLE)
    return TautanDibagikan(teks, judul)
}
