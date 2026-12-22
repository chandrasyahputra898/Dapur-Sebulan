package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HasilGanti
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.gantiPilihan
import io.github.chandrasyahputra898.dapur.inti.laukDiKartu
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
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

/** 11-Ubah-Uang dan 15-Ganti-Pilihan dengan konten.db dan pengguna.db sungguhan (HI-19 s.d. HI-21). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class UbahDanGantiTest {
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

    private fun susun(tanggal: LocalDate, uang: Int): HasilPilihan = susunPilihan(
        tanggal, uang, 4, konten.konten, konten.harga, BahanTersedia(), TidakDoyan(), emptyList(), emptySet(),
        urutanSeri(tanggal, 0, konten.konten),
    )

    private fun ganti(sebelumnya: HasilPilihan, catatan: Set<MasakanId>, putaran: Int): HasilGanti = gantiPilihan(
        hari, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), TidakDoyan(), emptyList(), catatan,
        sebelumnya.laukDiKartu, urutanSeri(hari, putaran, konten.konten),
    )

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    private fun isiKartu(p: Pilihan): List<String> =
        listOfNotNull(p.lauk, p.sayur, p.pelengkap).map(::nama) + tampilkanBiaya(p.biaya) +
            listOfNotNull(teks(R.string.paling_hemat).takeIf { p.palingHemat })

    private fun kartu(hasil: HasilPilihan): List<List<String>> = when (hasil) {
        is HasilPilihan.Lengkap -> hasil.pilihan.map(::isiKartu)
        is HasilPilihan.Sebagian -> hasil.pilihan.map(::isiKartu)
        is HasilPilihan.Kurang -> listOf(isiKartu(hasil.menu))
        is HasilPilihan.Habis -> emptyList()
    }

    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private fun tungguKartu(diharapkan: List<List<String>>) {
        aturan.waitUntil(10_000) { kartuTampil() == diharapkan }
        assertEquals(diharapkan, kartuTampil())
    }

    private fun pilihanCepat(rupiah: Int) =
        aturan.onNode(tombol(tulisRupiah(rupiah)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))

    private fun bukaUbahUang() {
        aturan.onNode(tombol(teks(R.string.ubah))).performClick()
        aturan.tungguTampil(judul(R.string.uang_belanja_sehari))
    }

    private fun tombolGanti() = aturan.onNode(tombol(teks(R.string.ganti_pilihan)))

    /** Angka di baris uang belanja, bukan isian di lembar Ubah. */
    private fun uangTampil(rupiah: Int) {
        val baris = hasText(tulisRupiah(rupiah)) and hasSetTextAction().not()
        aturan.tungguTampil(baris)
        aturan.onNode(baris).assertIsDisplayed()
    }

    @Test
    fun `T-HI-14 uang diubah dari 40_000 ke 20_000, pilihan berubah, dan 20_000 masih tersimpan besoknya`() {
        val awal = kartu(susun(hari, 40_000))
        val baru = kartu(susun(hari, 20_000))
        assertNotEquals("data uji: pilihan 20.000 harus berbeda", awal, baru)
        bukaAplikasi().use {
            tungguKartu(awal)
            bukaUbahUang()
            // Uang yang sekarang sudah terpilih saat lembar dibuka.
            pilihanCepat(40_000).assertIsDisplayed()
            aturan.onNode(hasSetTextAction()).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.uang_diingat)).assertIsDisplayed()
            aturan.periksaMt7("Ubah uang belanja")
            pilihanCepat(20_000).performClick()
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()

            aturan.waitUntil(10_000) { aturan.onAllNodes(judul(R.string.uang_belanja_sehari)).fetchSemanticsNodes().isEmpty() }
            tungguKartu(baru)
            uangTampil(20_000)
        }
        // HI-21: angka tetap, bukan hanya untuk hari ini.
        assertEquals(20_000, pakaiPengguna { it.pengaturan() }!!.uangBelanja)
        val selasa = hari.plusDays(1)
        aturJam(selasa.atTime(9, 0))
        bukaAplikasi().use {
            tungguKartu(kartu(susun(selasa, 20_000)))
            uangTampil(20_000)
        }
    }

    @Test
    fun `HI-21 uang yang diketik sendiri dibulatkan dan isian salah tidak disimpan`() {
        bukaAplikasi().use {
            tungguKartu(kartu(susun(hari, 40_000)))
            bukaUbahUang()
            val isian = aturan.onNode(hasSetTextAction())
            isian.performTextReplacement("4900")
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()
            aturan.onNodeWithText(teks(R.string.uang_terlalu_kecil, tulisRupiah(5_000))).assertIsDisplayed()
            assertEquals(40_000, pakaiPengguna { it.pengaturan() }!!.uangBelanja)

            isian.performTextReplacement("25300")
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()
            tungguKartu(kartu(susun(hari, 25_000)))
            uangTampil(25_000)
        }
        assertEquals(25_000, pakaiPengguna { it.pengaturan() }!!.uangBelanja)
    }

    @Test
    fun `Tutup menutup lembar ubah uang tanpa menyimpan`() {
        bukaAplikasi().use {
            tungguKartu(kartu(susun(hari, 40_000)))
            bukaUbahUang()
            pilihanCepat(20_000).performClick()
            aturan.onNodeWithContentDescription(teks(R.string.tutup)).performClick()
            aturan.waitUntil(10_000) { aturan.onAllNodes(judul(R.string.uang_belanja_sehari)).fetchSemanticsNodes().isEmpty() }
            uangTampil(40_000)
        }
        assertEquals(40_000, pakaiPengguna { it.pengaturan() }!!.uangBelanja)
    }

    @Test
    fun `HI-20 Ganti menampilkan susunan berikutnya dan tetap sama saat aplikasi dibuka lagi`() {
        val awal = susun(hari, 40_000)
        val pertama = ganti(awal, emptySet(), putaran = 1)
        assertNotEquals(kartu(awal), kartu(pertama.hasil))
        bukaAplikasi().use {
            tungguKartu(kartu(awal))
            tombolGanti().performScrollTo().performClick()
            tungguKartu(kartu(pertama.hasil))
        }
        val tersimpan = pakaiPengguna { it.pilihanHari(hari, konten.konten) }!!
        assertEquals(1, tersimpan.putaran)
        assertEquals(pertama.laukSudahTampil, pakaiPengguna { it.laukTampil(hari, konten.konten) })
        // HI-19: pilihan hasil Ganti tetap sepanjang hari.
        bukaAplikasi().use { tungguKartu(kartu(pertama.hasil)) }
    }

    @Test
    fun `T-HI-17 Ganti terus sampai semua lauk yang cukup sudah tampil, lalu Kami ulang dari awal`() {
        // Hitung dengan aturan inti berapa kali Ganti sampai catatannya diulang.
        var hasil = susun(hari, 40_000)
        var catatan = emptySet<MasakanId>()
        val urutanHasil = mutableListOf<HasilGanti>()
        do {
            val g = ganti(hasil, catatan, putaran = urutanHasil.size + 1)
            urutanHasil += g
            hasil = g.hasil
            catatan = g.laukSudahTampil
        } while (!g.diulang && urutanHasil.size < BATAS_GANTI)
        assertTrue("data uji: Ganti harus mengulang dalam $BATAS_GANTI kali", urutanHasil.last().diulang)

        bukaAplikasi().use {
            tungguKartu(kartu(susun(hari, 40_000)))
            urutanHasil.forEachIndexed { i, g ->
                tombolGanti().performScrollTo().performClick()
                tungguKartu(kartu(g.hasil))
                if (!g.diulang) aturan.onAllNodesWithText(teks(R.string.kabar_ulang_dari_awal)).assertCountEquals(0)
                else aturan.tungguTampil(hasText(teks(R.string.kabar_ulang_dari_awal)))
                assertEquals("putaran setelah Ganti ke-${i + 1}", i + 1, pakaiPengguna { it.pilihanHari(hari, konten.konten) }!!.putaran)
            }
        }
        assertEquals(emptySet<MasakanId>(), pakaiPengguna { it.laukTampil(hari, konten.konten) })
    }

    @Test
    fun `HI-20 uang diubah mengosongkan catatan tampil`() {
        val awal = susun(hari, 40_000)
        bukaAplikasi().use {
            tungguKartu(kartu(awal))
            tombolGanti().performScrollTo().performClick()
            tungguKartu(kartu(ganti(awal, emptySet(), putaran = 1).hasil))
            bukaUbahUang()
            pilihanCepat(30_000).performClick()
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()
            aturan.waitUntil(10_000) { aturan.onAllNodes(judul(R.string.uang_belanja_sehari)).fetchSemanticsNodes().isEmpty() }
            uangTampil(30_000)
        }
        assertEquals(emptySet<MasakanId>(), pakaiPengguna { it.laukTampil(hari, konten.konten) })
    }

    private companion object {
        const val BATAS_GANTI = 60
    }
}
