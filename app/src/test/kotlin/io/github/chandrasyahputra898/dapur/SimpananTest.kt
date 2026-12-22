package io.github.chandrasyahputra898.dapur

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime

/** Tab Simpanan: 44-Simpanan dan 46-Simpanan-Kosong (SM-4, SM-5). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class SimpananTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 1)

    @Before
    fun siapkan() {
        aturJam(LocalDateTime.of(2027, 2, 1, 9, 0))
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun isiTiga() = pakaiPengguna {
        it.simpanTautan("https://www.youtube.com/watch?v=1", "Ayam ungkep bumbu kuning", hari.minusDays(2))
        it.simpanTautan("https://www.tiktok.com/@dapur/video/2", "Sayur asem segar", hari.minusDays(1))
        it.simpanTautan("https://contoh.id/sambal", "Sambal terasi tahan seminggu", hari)
    }

    private fun bukaTabSimpanan() {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.tab_simpanan)) and hasClickAction()).performClick()
        aturan.tungguTampil(judul(R.string.judul_simpanan))
    }

    private fun baris(): List<List<String>> = aturan.onAllNodesWithTag(TAG_BARIS_SIMPANAN).fetchSemanticsNodes()
        .map { n -> n.config[SemanticsProperties.Text].map { it.text } }

    private fun judulTersimpan(): List<String> = pakaiPengguna { it.simpanan() }.map { it.judul }

    private fun tombolHapus(judul: String) = aturan.onNode(hasContentDescription(teks(R.string.hapus_simpanan, judul)) and hasClickAction())

    @Test
    fun `46 Simpanan kosong menjelaskan cara menambah`() {
        bukaAplikasi().use {
            bukaTabSimpanan()
            aturan.tungguTampil(hasText(teks(R.string.simpanan_kosong)))
            aturan.onNodeWithText(teks(R.string.simpanan_kosong_keterangan)).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.cara_simpan_1)).performScrollTo().assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.cara_simpan_2, teks(R.string.kata_bagikan))).performScrollTo().assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.cara_simpan_3, teks(R.string.nama_aplikasi))).performScrollTo().assertIsDisplayed()
            aturan.periksaMt7("Simpanan kosong")
        }
    }

    @Test
    fun `44 daftar simpanan terbaru di atas dengan nama situs, dan Cara menambah simpanan`() {
        isiTiga()
        bukaAplikasi().use {
            bukaTabSimpanan()
            aturan.waitUntil(5_000) { baris().size == 3 }
            assertEquals(
                listOf(
                    listOf("Sambal terasi tahan seminggu", "contoh.id"),
                    listOf("Sayur asem segar", "tiktok.com"),
                    listOf("Ayam ungkep bumbu kuning", "youtube.com"),
                ),
                baris(),
            )
            aturan.periksaMt7("Simpanan")

            aturan.onNode(tombol(teks(R.string.cara_menambah_simpanan))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.cara_menambah_simpanan))
            aturan.onNodeWithText(teks(R.string.cara_simpan_1)).assertIsDisplayed()
            aturan.periksaMt7("Cara menambah simpanan")
            aturan.onNode(tombol(teks(R.string.mengerti))).performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodes(judul(R.string.cara_menambah_simpanan)).fetchSemanticsNodes().isEmpty() }
        }
    }

    @Test
    fun `SM-4 mengetuk simpanan membuka tautannya di aplikasi atau browser`() {
        isiTiga()
        bukaAplikasi().use { app ->
            bukaTabSimpanan()
            aturan.waitUntil(5_000) { baris().size == 3 }
            aturan.onNode(hasText("Sayur asem segar") and hasClickAction()).performClick()
            var dibuka: Intent? = null
            app.onActivity { dibuka = shadowOf(it).nextStartedActivity }
            assertEquals(Intent.ACTION_VIEW, dibuka?.action)
            assertEquals(Uri.parse("https://www.tiktok.com/@dapur/video/2"), dibuka?.data)
            assertTrue(dibuka!!.hasCategory(Intent.CATEGORY_BROWSABLE))
        }
    }

    @Test
    fun `SM-4 kalau tidak ada yang bisa membuka, aplikasi tidak berhenti dan memberi kabar`() {
        isiTiga()
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).checkActivities(true)
        bukaAplikasi().use { app ->
            bukaTabSimpanan()
            aturan.waitUntil(5_000) { baris().size == 3 }
            aturan.onNode(hasText("Sayur asem segar") and hasClickAction()).performClick()
            aturan.tungguTampil(hasText(teks(R.string.tautan_tidak_bisa_dibuka)))
            var berikut: Intent? = null
            app.onActivity { berikut = shadowOf(it).nextStartedActivity }
            assertNull(berikut)
            aturan.onNode(judul(R.string.judul_simpanan)).assertIsDisplayed()
        }
    }

    @Test
    fun `SM-5 hapus lalu Batalkan memulihkan simpanan di tempatnya`() {
        isiTiga()
        bukaAplikasi().use {
            bukaTabSimpanan()
            aturan.waitUntil(5_000) { baris().size == 3 }
            tombolHapus("Sayur asem segar").performClick()
            aturan.waitUntil(5_000) { baris().size == 2 }
            aturan.waitUntil(5_000) { judulTersimpan() == listOf("Sambal terasi tahan seminggu", "Ayam ungkep bumbu kuning") }
            aturan.tungguTampil(hasText(teks(R.string.simpanan_dihapus)))

            aturan.onNode(tombol(teks(R.string.batalkan))).performClick()
            aturan.waitUntil(5_000) { baris().size == 3 }
            assertEquals(listOf("Sambal terasi tahan seminggu", "Sayur asem segar", "Ayam ungkep bumbu kuning"), baris().map { it.first() })
            assertEquals(listOf("Sambal terasi tahan seminggu", "Sayur asem segar", "Ayam ungkep bumbu kuning"), judulTersimpan())
        }
    }

    @Test
    fun `SM-5 Batalkan hanya 5 detik, setelah itu simpanan tetap terhapus`() {
        isiTiga()
        bukaAplikasi().use {
            bukaTabSimpanan()
            aturan.waitUntil(5_000) { baris().size == 3 }
            tombolHapus("Ayam ungkep bumbu kuning").performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodes(tombol(teks(R.string.batalkan))).fetchSemanticsNodes().isNotEmpty() }
            aturan.mainClock.advanceTimeBy(4_000)
            aturan.onNode(tombol(teks(R.string.batalkan))).assertIsDisplayed()
            aturan.mainClock.advanceTimeBy(1_500)
            aturan.waitUntil(5_000) { aturan.onAllNodes(tombol(teks(R.string.batalkan))).fetchSemanticsNodes().isEmpty() }
            assertEquals(listOf("Sambal terasi tahan seminggu", "Sayur asem segar"), judulTersimpan())
            assertEquals(2, baris().size)
        }
    }
}
