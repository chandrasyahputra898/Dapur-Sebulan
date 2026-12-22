package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.urutanSeri
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime

/** 24-Pilih-Tidak-Doyan dan 25-Ditandai: SK-1, SK-3, HI-7, dan T-SK-2 dengan pengguna.db sungguhan. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class TidakDoyanKartuTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val senin: LocalDateTime = LocalDateTime.of(2027, 2, 1, 9, 0)
    private val hari: LocalDate = senin.toLocalDate()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Before
    fun siapkan() {
        aturJam(senin)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun harapan(tidakDoyan: TidakDoyan): List<List<MasakanId>> {
        val hasil = susunPilihan(
            hari, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), tidakDoyan, emptyList(), emptySet(),
            urutanSeri(hari, 0, konten.konten),
        )
        assertTrue("data uji harus LENGKAP: $hasil", hasil is HasilPilihan.Lengkap)
        return (hasil as HasilPilihan.Lengkap).pilihan.map { it.isiMenu() }
    }

    private fun Pilihan.isiMenu() = listOfNotNull(lauk, sayur, pelengkap)

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    /** Nama masakan di setiap kartu, dari atas ke bawah. */
    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node ->
            val semua = konten.konten.masakan.map { it.nama }.toSet()
            node.config[SemanticsProperties.Text].map { it.text }.filter { it in semua }
        }

    private fun namaKartu(menu: List<List<MasakanId>>) = menu.map { m -> m.map(::nama) }

    private fun tidakDoyanTersimpan(): TidakDoyan = pakaiPengguna { it.tidakDoyan(konten.konten) }

    /** Tombol Tidak doyan kartu pertama, lalu masakan [x] di lembar 24-Pilih-Tidak-Doyan. */
    private fun tandaiDariKartuPertama(isiKartu: List<MasakanId>, x: MasakanId) {
        aturan.onAllNodes(tombol(teks(R.string.tidak_doyan)))[0].performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.mana_tidak_doyan))
        aturan.onNodeWithText(teks(R.string.pilih_satu_tidak_doyan)).assertIsDisplayed()
        assertEquals(isiKartu.map(::nama), aturan.onAllNodesWithTag(TAG_PILIH_TIDAK_DOYAN).fetchSemanticsNodes().map { it.config[SemanticsProperties.Text].first().text })
        aturan.periksaMt7("Pilih tidak doyan")
        aturan.onNode(hasTestTag(TAG_PILIH_TIDAK_DOYAN) and hasText(nama(x))).performClick()
    }

    @Test
    fun `24 dan 25 ditandai dari kartu, pilihan disusun ulang, lalu Batalkan membuatnya tampil lagi (T-SK-2)`() {
        val awal = harapan(TidakDoyan())
        val x = awal[0].first()
        val sesudah = harapan(TidakDoyan(masakan = setOf(x)))
        assertNotEquals(awal, sesudah)
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
            tandaiDariKartuPertama(awal[0], x)

            // SK-3 dan HI-7: langsung disusun ulang tanpa masakan itu.
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(sesudah) }
            assertTrue(kartuTampil().none { nama(x) in it })
            aturan.onNodeWithText(teks(R.string.tidak_muncul_lagi, nama(x))).assertIsDisplayed()
            aturan.waitUntil(5_000) { tidakDoyanTersimpan() == TidakDoyan(masakan = setOf(x)) }

            // T-SK-2: Batalkan, masakan bisa tampil lagi.
            aturan.onNode(tombol(teks(R.string.batalkan))).performClick()
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
            assertEquals(TidakDoyan(), tidakDoyanTersimpan())
        }
    }

    @Test
    fun `SK-3 Batalkan tampil 5 detik lalu hilang, tandanya tetap`() {
        val awal = harapan(TidakDoyan())
        val x = awal[0][1]
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
            tandaiDariKartuPertama(awal[0], x)
            aturan.waitUntil(5_000) { aturan.onAllNodes(tombol(teks(R.string.batalkan))).fetchSemanticsNodes().isNotEmpty() }
            aturan.mainClock.advanceTimeBy(4_000)
            aturan.onNode(tombol(teks(R.string.batalkan))).assertIsDisplayed()
            aturan.mainClock.advanceTimeBy(1_500)
            aturan.waitUntil(5_000) { aturan.onAllNodes(tombol(teks(R.string.batalkan))).fetchSemanticsNodes().isEmpty() }
            assertTrue(kartuTampil().none { nama(x) in it })
        }
        assertEquals(TidakDoyan(masakan = setOf(x)), tidakDoyanTersimpan())
    }

    @Test
    fun `Tidak jadi menutup lembar tanpa menandai apa pun`() {
        val awal = harapan(TidakDoyan())
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
            aturan.onAllNodes(tombol(teks(R.string.tidak_doyan)))[0].performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.mana_tidak_doyan))
            aturan.onNode(tombol(teks(R.string.tidak_jadi))).performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_PILIH_TIDAK_DOYAN).fetchSemanticsNodes().isEmpty() }
            assertEquals(namaKartu(awal), kartuTampil())
        }
        assertEquals(TidakDoyan(), tidakDoyanTersimpan())
    }

    @Test
    fun `T-SK-2 Batalkan tetap tersimpan walaupun ibu sudah pindah tab`() {
        val awal = harapan(TidakDoyan())
        val x = awal[0].first()
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
            tandaiDariKartuPertama(awal[0], x)
            aturan.waitUntil(5_000) { aturan.onAllNodes(tombol(teks(R.string.batalkan))).fetchSemanticsNodes().isNotEmpty() }
            aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
            aturan.onNode(tombol(teks(R.string.batalkan))).performClick()
            aturan.waitUntil(5_000) { tidakDoyanTersimpan() == TidakDoyan() }
            aturan.onNode(hasText(teks(R.string.tab_hari_ini)) and hasClickAction()).performClick()
            aturan.waitUntil(10_000) { kartuTampil() == namaKartu(awal) }
        }
    }
}
