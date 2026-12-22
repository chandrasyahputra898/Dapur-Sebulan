package io.github.chandrasyahputra898.dapur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.tema.TemaDapur

/** Satu-satunya Activity aplikasi (PRD 9). Layar lain adalah Composable. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Tampilan sampai tepi layar di semua versi; jarak aman diberi oleh Scaffold dan Composable.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TemaDapur {
                AplikasiDapur(muatKonten = { SumberKonten.buka(applicationContext).use { it.muat() } })
            }
        }
    }
}
