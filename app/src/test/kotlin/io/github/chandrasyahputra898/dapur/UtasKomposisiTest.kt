package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Layar memuat data dengan `withContext(Dispatchers.IO)` lalu kembali ke layar. Di HP, lanjutannya
 * selalu di utas utama. Kalau di tes lanjutannya tetap di utas IO, susunan layar sesekali ikut
 * berjalan di sana dan tes gagal dengan CalledFromWrongThreadException walau aplikasinya tidak rusak.
 */
@RunWith(RobolectricTestRunner::class)
class UtasKomposisiTest {
    @get:Rule
    val aturan = aturanComposeDengan<ComponentActivity>()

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

    @Test
    fun `semua tes layar memakai aturan Compose yang kembali ke utas utama`() {
        // Aturan bawaan tanpa dispatcher memakai UnconfinedTestDispatcher; lihat aturanCompose().
        val bawaan = Regex("""create(Empty|Android)?ComposeRule(<\w+>)?\(\s*\)""")
        val pelanggar = listOf(File("src/test/kotlin"), File("src/androidTest/kotlin"))
            .onEach { assertTrue("folder tes $it tidak ditemukan", it.isDirectory) }
            .flatMap { folder -> folder.walk().filter { it.extension == "kt" }.toList() }
            .filter { bawaan.containsMatchIn(it.readText()) }
            .map { it.name }
        assertEquals(emptyList<String>(), pelanggar)
    }
}
