package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.Harga
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.denganHargaIbu
import io.github.chandrasyahputra898.dapur.inti.susunDaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.inti.tulisBulanTahun
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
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
import java.util.Locale

/** 33-Harga-Bahan dari Pengaturan dan 32-Betulkan-Harga dari Daftar Belanja (HG-2 sampai HG-5, HI-19). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HargaBahanTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val senin: LocalDateTime = LocalDateTime.of(2027, 2, 1, 9, 0)
    private val hari: LocalDate = senin.toLocalDate()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    private val tempe: Bahan get() = konten.konten.bahan.single { it.id == BahanId("tempe") }

    @Before
    fun siapkan() {
        aturJam(senin)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun hargaIbu(): Map<BahanId, Int> = pakaiPengguna { it.hargaIbu(konten.konten) }

    private fun kecil(b: Bahan) = b.nama.lowercase(Locale.ROOT)

    private fun baris(b: Bahan) = hasTestTag(TAG_BARIS_HARGA) and hasText(b.nama)

    private fun teksBaris(b: Bahan): List<String> =
        aturan.onNode(baris(b), useUnmergedTree = false).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun bukaHargaBahan() {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
        val ringkas = teks(R.string.harga_wilayah, tulisBulanTahun(konten.tanggalHarga!!))
        aturan.tungguTampil(hasText(teks(R.string.harga_bahan)) and hasText(ringkas) and hasClickAction())
        aturan.onNode(hasText(teks(R.string.harga_bahan)) and hasClickAction()).performClick()
        aturan.tungguTampil(judul(R.string.harga_bahan))
        aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BARIS_HARGA).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Lembar 32-Betulkan-Harga untuk [b] sudah terbuka; ketik [rupiah] lalu Simpan harga. */
    private fun simpanHarga(b: Bahan, rupiah: String) {
        aturan.tungguTampil(hasText(teks(R.string.judul_harga, kecil(b))))
        aturan.onNode(hasSetTextAction()).performTextReplacement(rupiah)
        aturan.onNode(tombol(teks(R.string.simpan_harga))).performClick()
    }

    private fun harapan(harga: Map<BahanId, Int>): List<Pilihan> {
        val hasil = susunPilihan(
            hari, 40_000, 4, konten.konten, konten.harga.denganHargaIbu(harga), BahanTersedia(), TidakDoyan(), emptyList(), emptySet(),
            urutanSeri(hari, 0, konten.konten),
        )
        return when (hasil) {
            is HasilPilihan.Lengkap -> hasil.pilihan
            is HasilPilihan.Sebagian -> hasil.pilihan
            is HasilPilihan.Kurang -> listOf(hasil.menu)
            is HasilPilihan.Habis -> emptyList()
        }
    }

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node ->
            val semua = konten.konten.masakan.map { it.nama }.toSet()
            node.config[SemanticsProperties.Text].map { it.text }.filter { it in semua }
        }

    @Test
    fun `bulan dan tahun harga ditulis dalam bahasa Indonesia`() {
        assertEquals("Januari 2027", tulisBulanTahun(LocalDate.of(2027, 1, 31)))
        assertEquals("Desember 2026", tulisBulanTahun(LocalDate.of(2026, 12, 22)))
    }

    @Test
    fun `33 dari Pengaturan, tempe dibetulkan menjadi 7000 dan ditandai Harga dari Ibu`() {
        bukaAplikasi().use {
            bukaHargaBahan()
            // HG-5: tanggal data harga, tanpa kata harga hari ini.
            aturan.onNodeWithText(teks(R.string.harga_bahan_keterangan, tulisBulanTahun(konten.tanggalHarga!!))).assertIsDisplayed()
            assertTrue(aturan.onAllNodes(hasText("harga hari ini", substring = true, ignoreCase = true)).fetchSemanticsNodes().isEmpty())
            // HG-1: semua bahan selain bumbu dapur.
            assertEquals(konten.konten.bahan.count { !it.bumbuDapur }, aturan.onAllNodesWithTag(TAG_BARIS_HARGA).fetchSemanticsNodes().size)
            assertEquals(
                listOf(tempe.nama, teks(R.string.per_satuan, tempe.satuanPasar), tampilkanBiaya(konten.harga.harga.getValue(tempe.id).let { io.github.chandrasyahputra898.dapur.inti.Biaya(it.bawah, it.atas) })),
                teksBaris(tempe),
            )
            aturan.periksaMt7("Harga Bahan")

            aturan.onNode(baris(tempe)).performScrollTo().performClick()
            val awal = konten.harga.harga.getValue(tempe.id)
            aturan.onNodeWithText(teks(R.string.perkiraan_kami, "${tulisRupiah(awal.bawah)} - ${tulisRupiah(awal.atas)}", tempe.satuanPasar)).assertIsDisplayed()
            aturan.onNode(hasContentDescription(teks(R.string.harga_di_tempat_ibu, tempe.satuanPasar))).assertIsDisplayed()
            // Belum ada harga dari ibu: tidak ada yang perlu dikembalikan.
            assertTrue(aturan.onAllNodes(tombol(teks(R.string.kembali_harga_awal))).fetchSemanticsNodes().isEmpty())
            aturan.periksaMt7("Betulkan Harga")
            simpanHarga(tempe, "7000")

            aturan.waitUntil(5_000) { hargaIbu() == mapOf(tempe.id to 7_000) }
            aturan.waitUntil(5_000) { teksBaris(tempe) == listOf(tempe.nama, teks(R.string.per_satuan, tempe.satuanPasar), "Rp7.000", teks(R.string.harga_dari_ibu)) }
        }
    }

    @Test
    fun `isian di luar Rp100 sampai Rp1000000 ditolak dengan pesan`() {
        bukaAplikasi().use {
            bukaHargaBahan()
            aturan.onNode(baris(tempe)).performScrollTo().performClick()
            simpanHarga(tempe, "99")
            aturan.tungguTampil(hasText(teks(R.string.uang_terlalu_kecil, tulisRupiah(AngkaTetap.HARGA_IBU_MIN))))
            simpanHarga(tempe, "1000001")
            aturan.tungguTampil(hasText(teks(R.string.uang_terlalu_besar, tulisRupiah(AngkaTetap.HARGA_IBU_MAKS))))
            simpanHarga(tempe, "")
            aturan.tungguTampil(hasText(teks(R.string.uang_terlalu_kecil, tulisRupiah(AngkaTetap.HARGA_IBU_MIN))))
            assertEquals(emptyMap<BahanId, Int>(), hargaIbu())
        }
    }

    @Test
    fun `Kembali ke harga awal memakai harga survei lagi`() {
        pakaiPengguna { runBlocking { it.simpanHargaIbu(tempe.id, 7_000, hari) } }
        bukaAplikasi().use {
            bukaHargaBahan()
            aturan.waitUntil(5_000) { teks(R.string.harga_dari_ibu) in teksBaris(tempe) }
            aturan.onNode(baris(tempe)).performScrollTo().performClick()
            aturan.tungguTampil(hasText(teks(R.string.judul_harga, kecil(tempe))))
            aturan.onNode(tombol(teks(R.string.kembali_harga_awal))).performScrollTo().performClick()
            aturan.waitUntil(5_000) { hargaIbu().isEmpty() }
            val awal = konten.harga.harga.getValue(tempe.id)
            aturan.waitUntil(5_000) { teksBaris(tempe).last() == "${tulisRupiah(awal.bawah)} - ${tulisRupiah(awal.atas)}" }
        }
    }

    @Test
    fun `HI-19 pilihan Hari Ini dihitung ulang setelah harga diubah`() {
        val mahal = mapOf(tempe.id to AngkaTetap.HARGA_IBU_MAKS)
        val awal = harapan(emptyMap())
        val sesudah = harapan(mahal)
        assertNotEquals("tempe semahal itu harus mengubah pilihan", awal, sesudah)
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil() == awal.map { p -> listOfNotNull(p.lauk, p.sayur, p.pelengkap).map(::nama) } }
            bukaHargaBahan()
            aturan.onNode(baris(tempe)).performScrollTo().performClick()
            simpanHarga(tempe, AngkaTetap.HARGA_IBU_MAKS.toString())
            aturan.waitUntil(5_000) { hargaIbu() == mahal }
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performClick()
            // Kembali menunggu harga tersimpan dulu, jadi tab baru tampil sesudahnya.
            aturan.tungguTampil(hasText(teks(R.string.tab_hari_ini)) and hasClickAction())
            aturan.onNode(hasText(teks(R.string.tab_hari_ini)) and hasClickAction()).performClick()
            aturan.waitUntil(10_000) { kartuTampil() == sesudah.map { p -> listOfNotNull(p.lauk, p.sayur, p.pelengkap).map(::nama) } }
        }
    }

    @Test
    fun `32 betulkan harga dari Daftar Belanja, baris dan perkiraan dihitung ulang`() {
        val p = harapan(emptyMap())[0]
        val menu = listOfNotNull(p.lauk, p.sayur, p.pelengkap)
        val sebelum = susunDaftarBelanja(menu, 4, konten.konten, konten.harga, emptySet())
        val b = konten.konten.bahan.single { it.id == sebelum.barang[0].bahan }
        val sesudah = susunDaftarBelanja(menu, 4, konten.konten, konten.harga.denganHargaIbu(mapOf(b.id to 20_000)), emptySet())
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().size == 3 }
            aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
            aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes().isNotEmpty() }
            aturan.onNode(hasContentDescription(teks(R.string.betulkan_harga, kecil(b)))).performScrollTo().performClick()
            simpanHarga(b, "20000")
            aturan.waitUntil(5_000) { hargaIbu() == mapOf(b.id to 20_000) }
            aturan.waitUntil(5_000) {
                aturan.onAllNodesWithTag(TAG_PERKIRAAN).fetchSemanticsNodes().singleOrNull()
                    ?.config?.get(SemanticsProperties.Text)?.map { it.text } == listOf(teks(R.string.perkiraan), tampilkanBiaya(sesudah.biaya))
            }
            aturan.onNode(hasTestTag(TAG_BARIS_DAFTAR) and hasText(b.nama)).assertIsDisplayed()
            aturan.onNodeWithText(tampilkanBiaya(sesudah.barang[0].biaya)).assertIsDisplayed()
        }
        assertEquals(Harga(20_000, 20_000), konten.harga.denganHargaIbu(hargaIbu()).harga[b.id])
    }
}
