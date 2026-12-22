package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * MT-2: pembukaan dingin diukur sampai layar pertama berisi (Macrobenchmark timeToFullDisplay),
 * jadi aplikasi melapor tampil penuh setelah kartu Hari Ini atau Pertanyaan Awal tampil.
 */
@RunWith(RobolectricTestRunner::class)
class LaporTampilPenuhTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private fun sudahDilaporkan(layar: androidx.test.core.app.ActivityScenario<MainActivity>): Boolean {
        var lapor = false
        layar.onActivity {
            // Laporan dikirim pada gambar berikutnya; Robolectric tidak menggambar sendiri.
            it.window.decorView.viewTreeObserver.dispatchOnDraw()
            lapor = it.fullyDrawnReporter.isFullyDrawnReported
        }
        return lapor
    }

    @Test
    fun `MT-2 tampil penuh dilaporkan setelah kartu Hari Ini tampil`() {
        sudahDijawab()
        val layar = bukaAplikasi()
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        aturan.waitUntil(5_000) { sudahDilaporkan(layar) }
    }

    @Test
    fun `MT-2 tampil penuh dilaporkan di Pertanyaan Awal`() {
        val layar = bukaAplikasi()
        aturan.tungguTampil(hasText(teks(R.string.lihat_menu_hari_ini)))
        aturan.waitUntil(5_000) { sudahDilaporkan(layar) }
    }
}
