package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.susunDaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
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

/** 03-Detail-Menu dan 05-Menu-Sudah-Dipilih dengan konten.db dan pengguna.db sungguhan (HI-22, HI-23). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class DetailMenuTest {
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

    private fun susun(tanggal: LocalDate, riwayat: List<MenuDimasak> = emptyList()): List<Pilihan> {
        val hasil = susunPilihan(
            tanggal, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), TidakDoyan(), riwayat, emptySet(),
            urutanSeri(tanggal, 0, konten.konten),
        )
        assertTrue("data uji harus LENGKAP: $hasil", hasil is HasilPilihan.Lengkap)
        return (hasil as HasilPilihan.Lengkap).pilihan
    }

    private fun masakan(p: Pilihan) = listOfNotNull(p.lauk, p.sayur, p.pelengkap)

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    private fun isiKartu(p: Pilihan): List<String> =
        masakan(p).map(::nama) + tampilkanBiaya(p.biaya) + listOfNotNull(teks(R.string.paling_hemat).takeIf { p.palingHemat })

    private fun keterangan(id: MasakanId): String {
        val info = konten.info.getValue(id)
        val menit = konteks.resources.getQuantityString(R.plurals.menit_masak, info.waktuMenit, info.waktuMenit)
        return teks(R.string.info_masakan, menit, konteks.resources.getStringArray(R.array.tingkat_pedas)[info.pedas])
    }

    /** Baris rincian belanja menurut aturan inti: nama dan takaran (urut DB-1, takaran DB-2), lalu biayanya. */
    private fun rincian(p: Pilihan): List<List<String>> =
        susunDaftarBelanja(masakan(p), 4, konten.konten, konten.harga, emptySet()).barang.map { b ->
            listOf("${b.nama} ${b.takaran}", tampilkanBiaya(b.biaya))
        }

    private fun teksDiTag(tag: String): List<List<String>> =
        aturan.onAllNodesWithTag(tag).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private fun tungguKartu() = aturan.waitUntil(10_000) { teksDiTag(TAG_KARTU_MENU).size == 3 }

    private fun bukaDetail(urutan: Int) {
        aturan.onAllNodesWithTag(TAG_KARTU_MENU)[urutan].performClick()
        aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
    }

    private fun periksaDetail(p: Pilihan) {
        masakan(p).forEach { id ->
            aturan.onNodeWithText(nama(id)).assertIsDisplayed()
            aturan.onAllNodesWithText(keterangan(id)).fetchSemanticsNodes().let { assertTrue("keterangan ${nama(id)}", it.isNotEmpty()) }
        }
        // Rincian dimuat di luar utas utama.
        val judulRincian = konteks.resources.getQuantityString(R.plurals.belanja_untuk_orang, 4, 4)
        aturan.tungguTampil(hasText(judulRincian))
        aturan.onNodeWithText(judulRincian).performScrollTo().assertIsDisplayed()
        assertEquals(rincian(p), teksDiTag(TAG_BARIS_BELANJA))
        // Perkiraan total sama dengan biaya di kartunya (HI-6).
        assertEquals(listOf(listOf(teks(R.string.perkiraan), tampilkanBiaya(p.biaya))), teksDiTag(TAG_PERKIRAAN))
    }

    /** HI-22: Masak ini membuka Daftar Belanja; tombol kembalinya menuju Hari Ini yang menampilkan menunya. */
    private fun masakIni() {
        aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
        aturan.tungguTampil(judul(R.string.daftar_belanja))
        aturan.onNodeWithContentDescription(teks(R.string.kembali)).performClick()
        aturan.tungguTampil(judul(R.string.judul_menu_siap))
    }

    @Test
    fun `03 Detail Menu dari kartu menampilkan masakan, rincian belanja, dan perkiraan yang sama dengan kartu`() {
        val pilihan = susun(hari)
        bukaAplikasi().use {
            tungguKartu()
            bukaDetail(1)
            periksaDetail(pilihan[1])
            aturan.periksaMt7("Detail Menu")
            aturan.onNodeWithContentDescription(teks(R.string.kembali)).performClick()
            aturan.tungguTampil(judul(R.string.judul_hari_ini))
            tungguKartu()
        }
    }

    @Test
    fun `Pilih menu ini membuka Detail Menu kartunya, dan tombol kembali Android kembali ke Hari Ini`() {
        val pilihan = susun(hari)
        bukaAplikasi().use { layar ->
            tungguKartu()
            aturan.onAllNodes(tombol(teks(R.string.pilih_menu_ini))).assertCountEquals(3)
            aturan.onAllNodes(tombol(teks(R.string.pilih_menu_ini)))[2].performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
            periksaDetail(pilihan[2])
            layar.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            aturan.tungguTampil(judul(R.string.judul_hari_ini))
            tungguKartu()
        }
    }

    @Test
    fun `HI-22 dan HI-23 Masak ini mencatat menu hari ini lalu Hari Ini menampilkan menu yang sudah dipilih`() {
        val p = susun(hari)[0]
        bukaAplikasi().use {
            tungguKartu()
            bukaDetail(0)
            masakIni()
            masakan(p).forEach { aturan.onNodeWithText(nama(it)).assertIsDisplayed() }
            aturan.onNodeWithText(tampilkanBiaya(p.biaya)).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.perkiraan_belanja)).assertIsDisplayed()
            assertEquals(0, teksDiTag(TAG_KARTU_MENU).size)
            aturan.onAllNodes(tombol(teks(R.string.ganti_pilihan))).assertCountEquals(0)
            aturan.onNode(tombol(teks(R.string.ganti_menu))).assertIsDisplayed()
            aturan.periksaMt7("Menu sudah dipilih")
        }
        assertEquals(listOf(MenuDimasak(hari, p.lauk, p.sayur, p.pelengkap)), pakaiPengguna { it.riwayat(konten.konten) })
        // Pilihan tidak dihitung ulang: dibuka lagi pada hari yang sama, menunya tetap.
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            masakan(p).forEach { aturan.onNodeWithText(nama(it)).assertIsDisplayed() }
        }
    }

    @Test
    fun `T-HI-15 menu dipilih lalu dibatalkan, lauk dan sayurnya tidak terkena masa jeda`() {
        val pilihan = susun(hari)
        val selasa = hari.plusDays(1)
        val besok = susun(selasa)
        // Kartu yang kalau tetap dimasak akan mengubah pilihan besok karena masa jeda.
        val urutan = pilihan.indices.firstOrNull { i ->
            susun(selasa, listOf(MenuDimasak(hari, pilihan[i].lauk, pilihan[i].sayur, pilihan[i].pelengkap))) != besok
        }
        assertTrue("data uji: setidaknya satu kartu harus memengaruhi pilihan besok", urutan != null)
        val kartuAwal = bukaAplikasi().use {
            tungguKartu()
            val awal = teksDiTag(TAG_KARTU_MENU)
            bukaDetail(urutan!!)
            masakIni()
            aturan.onNode(tombol(teks(R.string.ganti_menu))).performScrollTo().performClick()
            tungguKartu()
            // Pilihan hari itu tidak disusun ulang.
            assertEquals(awal, teksDiTag(TAG_KARTU_MENU))
            awal
        }
        assertNotEquals(emptyList<List<String>>(), kartuAwal)
        assertEquals(emptyList<MenuDimasak>(), pakaiPengguna { it.riwayat(konten.konten) })
        aturJam(selasa.atTime(9, 0))
        val diharapkan = besok.map(::isiKartu)
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { teksDiTag(TAG_KARTU_MENU) == diharapkan }
            assertEquals(diharapkan, teksDiTag(TAG_KARTU_MENU))
        }
    }
}
