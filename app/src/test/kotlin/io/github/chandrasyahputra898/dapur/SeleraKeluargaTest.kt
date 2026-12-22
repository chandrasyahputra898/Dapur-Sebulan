package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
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
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime

/** 26-Selera-Keluarga dari Pengaturan: SK-2, HI-7, dan T-SK-1 dengan konten.db dan pengguna.db sungguhan. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class SeleraKeluargaTest {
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

    private fun bahan(id: String): Bahan = konten.konten.bahan.single { it.id == BahanId(id) }

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    private fun Pilihan.isiMenu() = listOfNotNull(lauk, sayur, pelengkap)

    private fun memakai(menu: List<MasakanId>, b: BahanId) =
        konten.konten.masakan.filter { it.id in menu }.any { m -> m.bahan.any { it.bahan == b } }

    private fun harapan(tidakDoyan: TidakDoyan): HasilPilihan = susunPilihan(
        hari, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), tidakDoyan, emptyList(), emptySet(),
        urutanSeri(hari, 0, konten.konten),
    )

    private fun HasilPilihan.semua(): List<Pilihan> = when (this) {
        is HasilPilihan.Lengkap -> pilihan
        is HasilPilihan.Sebagian -> pilihan
        is HasilPilihan.Kurang -> listOf(menu)
        is HasilPilihan.Habis -> emptyList()
    }

    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node ->
            val semua = konten.konten.masakan.map { it.nama }.toSet()
            node.config[SemanticsProperties.Text].map { it.text }.filter { it in semua }
        }

    private fun chip(b: Bahan) = hasTestTag(TAG_BAHAN_TIDAK_DOYAN) and hasText(b.nama)

    private fun keadaan(b: Bahan): ToggleableState? =
        aturan.onNode(chip(b)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState)

    private fun tersimpan(): TidakDoyan = pakaiPengguna { it.tidakDoyan(konten.konten) }

    private fun bukaSelera(jumlahDitandai: Int) {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
        val ringkas = if (jumlahDitandai == 0) teks(R.string.belum_ada_ditandai)
        else konteks.resources.getQuantityString(R.plurals.jumlah_ditandai, jumlahDitandai, jumlahDitandai)
        aturan.tungguTampil(hasText(teks(R.string.selera_keluarga)) and hasText(ringkas) and hasClickAction())
        aturan.onNode(hasText(teks(R.string.selera_keluarga)) and hasClickAction()).performClick()
        aturan.tungguTampil(judul(R.string.selera_keluarga))
        aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BAHAN_TIDAK_DOYAN).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun `26 dari Pengaturan, batalkan masakan dan tandai bahan, Hari Ini disusun ulang`() {
        val awal = harapan(TidakDoyan()).semua()
        val masakanDitandai = awal[0].lauk
        val tempe = bahan("tempe")
        pakaiPengguna { runBlocking { it.ubahTidakDoyan(masakanDitandai, tandai = true) } }
        bukaAplikasi().use {
            bukaSelera(jumlahDitandai = 1)
            aturan.onNodeWithText(teks(R.string.selera_keterangan)).assertIsDisplayed()
            aturan.onNode(hasText(nama(masakanDitandai)) and hasText(teks(R.string.batalkan))).assertIsDisplayed()
            // SK-2: semua bahan bisa ditandai, termasuk bumbu dapur (HI-7).
            assertEquals(konten.konten.bahan.size, aturan.onAllNodesWithTag(TAG_BAHAN_TIDAK_DOYAN).fetchSemanticsNodes().size)
            aturan.onNodeWithText(teks(R.string.bahan_tidak_doyan_keterangan)).performScrollTo().assertIsDisplayed()
            aturan.periksaMt7("Selera Keluarga")

            // Batalkan tanda masakan.
            aturan.onNode(tombol(teks(R.string.batalkan))).performClick()
            aturan.waitUntil(5_000) { tersimpan().masakan.isEmpty() }
            aturan.onNodeWithText(teks(R.string.belum_ada_masakan_ditandai)).assertIsDisplayed()

            // Tandai bahan: satu ketukan.
            aturan.onNode(chip(tempe)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { keadaan(tempe) == ToggleableState.On }
            aturan.waitUntil(5_000) { tersimpan() == TidakDoyan(bahan = setOf(tempe.id)) }

            aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performScrollTo().performClick()
            val sesudah = harapan(TidakDoyan(bahan = setOf(tempe.id))).semua()
            aturan.waitUntil(10_000) { kartuTampil() == sesudah.map { p -> p.isiMenu().map(::nama) } }
            assertTrue(sesudah.none { memakai(it.isiMenu(), tempe.id) })
        }
    }

    @Test
    fun `T-SK-1 bahan ditandai, tidak ada menu berisinya, termasuk setelah 20 kali Ganti`() {
        // konten.db uji belum memuat udang; dipakai kecap, bumbu dapur yang ada di banyak masakan (HI-7).
        val kecap = bahan("kecap")
        bukaAplikasi().use {
            bukaSelera(jumlahDitandai = 0)
            aturan.onNode(chip(kecap)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { tersimpan() == TidakDoyan(bahan = setOf(kecap.id)) }
            aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performScrollTo().performClick()
            aturan.waitUntil(10_000) { kartuTampil().isNotEmpty() }
            val semuaNama = konten.konten.masakan.filter { m -> m.bahan.any { it.bahan == kecap.id } }.map { it.nama }.toSet()
            assertTrue(kartuTampil().flatten().none { it in semuaNama })
        }
        val gudang = GudangAndroid(konteks)
        repeat(20) { i ->
            val hasil = runBlocking { gudang.gantiPilihan(hari, konten) }.hasil
            hasil.semua().forEach { p -> assertTrue("Ganti ke-${i + 1}: ${p.isiMenu()} memakai kecap", !memakai(p.isiMenu(), kecap.id)) }
        }
    }

    @Test
    fun `bahan dilepas tandanya, masakan yang memakainya bisa tampil lagi`() {
        val tempe = bahan("tempe")
        pakaiPengguna { runBlocking { it.ubahTidakDoyanBahan(tempe.id, tandai = true) } }
        bukaAplikasi().use {
            bukaSelera(jumlahDitandai = 1)
            aturan.waitUntil(5_000) { keadaan(tempe) == ToggleableState.On }
            aturan.onNode(chip(tempe)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { tersimpan() == TidakDoyan() }
            aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performScrollTo().performClick()
            val awal = harapan(TidakDoyan()).semua()
            aturan.waitUntil(10_000) { kartuTampil() == awal.map { p -> p.isiMenu().map(::nama) } }
        }
    }
}
