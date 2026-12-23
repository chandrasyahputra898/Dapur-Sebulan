package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Layar memuat data dengan `withContext(Dispatchers.IO)` lalu kembali ke layar. Di HP, lanjutannya
 * selalu di utas utama. Kalau di tes lanjutannya tetap di utas IO, susunan layar sesekali ikut
 * berjalan di sana dan tes gagal dengan CalledFromWrongThreadException walau aplikasinya tidak rusak.
 */
@RunWith(RobolectricTestRunner::class)
class UtasKomposisiTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `lanjutan sesudah kerja di Dispatchers IO kembali ke utas utama seperti di HP`() {
        val utasLanjutan = mutableListOf<Thread>()
        aturan.setContent {
            LaunchedEffect(Unit) {
                repeat(20) {
                    withContext(Dispatchers.IO) { }
                    synchronized(utasLanjutan) { utasLanjutan += Thread.currentThread() }
                }
            }
            Text("memuat")
        }
        aturan.waitUntil(5_000) { synchronized(utasLanjutan) { utasLanjutan.size == 20 } }
        val utama = Thread.currentThread()
        val semua = synchronized(utasLanjutan) { utasLanjutan.toList() }
        assertTrue("lanjutan berjalan di ${semua.map { it.name }.distinct()}", semua.all { it === utama })
    }
}
