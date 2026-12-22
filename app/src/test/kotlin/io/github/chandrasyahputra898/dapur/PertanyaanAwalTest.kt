package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

/** 01-Pertanyaan-Awal dan 10-Uang-Salah dengan pengguna.db sungguhan (AW-1 s.d. AW-5, T-AW-1 s.d. T-AW-4). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class PertanyaanAwalTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private fun bukaPertanyaan() = bukaAplikasi().also { aturan.tungguTampil(judul(R.string.judul_pertanyaan_awal)) }

    private val isianUang get() = aturan.onNode(hasSetTextAction())
    private val tombolLihat get() = aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini)))
    private val tombolKurang get() = aturan.onNodeWithContentDescription(teks(R.string.kurangi_orang))
    private val tombolTambah get() = aturan.onNodeWithContentDescription(teks(R.string.tambah_orang))
    /** Tombol pilihan cepat; isian ketik sendiri bisa memuat teks yang sama. */
    private fun pilihanCepat(rupiah: Int) =
        aturan.onNode(tombol(tulisRupiah(rupiah)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
    private fun jumlahOrang(n: Int) = aturan.onNodeWithContentDescription(konteks.resources.getQuantityString(R.plurals.jumlah_orang, n, n))
    private val pesanTerlaluKecil get() = aturan.onNodeWithText(teks(R.string.uang_terlalu_kecil, "Rp5.000"))

    @Test
    fun `AW-1 pembukaan pertama hanya menanyakan uang belanja dan jumlah orang`() {
        bukaPertanyaan()
        aturan.onNode(judul(R.string.tanya_uang_belanja)).assertIsDisplayed()
        aturan.onNode(judul(R.string.tanya_anggota)).assertIsDisplayed()
        AngkaTetap.PILIHAN_CEPAT_UANG.forEach { pilihanCepat(it).assertIsDisplayed().assertIsNotSelected() }
        isianUang.assertIsDisplayed()
        // AW-4 kalimat acuan harga di bawah pertanyaan uang, AW-3 awalnya 4 orang.
        aturan.onNodeWithText(teks(R.string.acuan_harga)).assertIsDisplayed()
        jumlahOrang(4).assertIsDisplayed()
        // Belum ada navigasi bawah dan masa gratis belum berjalan.
        aturan.onAllNodes(tombol(teks(R.string.tab_hari_ini))).assertCountEquals(0)
        assertNull(pakaiPengguna { it.masaGratis() })
    }

    @Test
    fun `T-AW-1 diketik 32_300 tersimpan 32_000, lalu Hari Ini tampil dan masa gratis mulai hari ini`() {
        bukaPertanyaan()
        isianUang.performTextInput("32.300")
        tombolLihat.performClick()
        aturan.tungguTampil(judul(R.string.judul_hari_ini))
        val pengaturan = pakaiPengguna { it.pengaturan() }!!
        assertEquals(32_000, pengaturan.uangBelanja)
        assertEquals(AngkaTetap.ANGGOTA_AWAL, pengaturan.anggota)
        // PG-1 dan PG-3: pengingat awalnya mati, pukul 15.00.
        assertFalse(pengaturan.pengingatAktif)
        assertEquals(LocalTime.of(15, 0), pengaturan.jamPengingat)
        // AW-5: masa gratis dimulai saat Hari Ini pertama kali tampil.
        aturan.waitUntil(10_000) { pakaiPengguna { it.masaGratis() } != null }
        assertEquals(LocalDate.now(), pakaiPengguna { it.masaGratis() }!!.tanggalMulai)
    }

    @Test
    fun `AW-2 dan AW-3 pilihan cepat dan jumlah orang 1 sampai 15`() {
        bukaPertanyaan()
        pilihanCepat(30_000).performClick().assertIsSelected()
        pilihanCepat(40_000).assertIsNotSelected()
        repeat(5) { tombolKurang.performClick() }
        jumlahOrang(AngkaTetap.ANGGOTA_MIN).assertIsDisplayed()
        repeat(20) { tombolTambah.performClick() }
        jumlahOrang(AngkaTetap.ANGGOTA_MAKS).assertIsDisplayed()
        repeat(9) { tombolKurang.performClick() }
        jumlahOrang(6).assertIsDisplayed()
        tombolLihat.performClick()
        aturan.tungguTampil(judul(R.string.judul_hari_ini))
        val pengaturan = pakaiPengguna { it.pengaturan() }!!
        assertEquals(30_000 to 6, pengaturan.uangBelanja to pengaturan.anggota)
    }

    @Test
    fun `AW-2 mengetik angka pilihan cepat memilihnya, mengetik angka lain melepasnya`() {
        bukaPertanyaan()
        isianUang.performTextInput("50000")
        pilihanCepat(50_000).assertIsSelected()
        isianUang.performTextReplacement("45000")
        AngkaTetap.PILIHAN_CEPAT_UANG.forEach { pilihanCepat(it).assertIsNotSelected() }
    }

    @Test
    fun `T-AW-2 diketik 4_900 atau kosong, tombol lanjut tidak jalan dan muncul pesannya`() {
        bukaPertanyaan()
        tombolLihat.performClick()
        pesanTerlaluKecil.assertIsDisplayed()
        isianUang.performTextInput("4.900")
        tombolLihat.performClick()
        pesanTerlaluKecil.assertIsDisplayed()
        isianUang.performTextReplacement("1.000.001")
        tombolLihat.performClick()
        aturan.onNodeWithText(teks(R.string.uang_terlalu_besar, "Rp1.000.000")).assertIsDisplayed()
        aturan.onNode(judul(R.string.judul_pertanyaan_awal)).assertIsDisplayed()
        aturan.onAllNodes(judul(R.string.judul_hari_ini)).assertCountEquals(0)
        assertNull(pakaiPengguna { it.pengaturan() })
        assertNull(pakaiPengguna { it.masaGratis() })
    }

    @Test
    fun `T-AW-3 ditutup di tengah pertanyaan lalu dibuka lagi, kembali ke Pertanyaan Awal`() {
        bukaPertanyaan().use {
            pilihanCepat(40_000).performClick()
            tombolTambah.performClick()
        }
        bukaPertanyaan()
        aturan.onNode(judul(R.string.judul_pertanyaan_awal)).assertIsDisplayed()
        assertNull(pakaiPengguna { it.pengaturan() })
        assertNull(pakaiPengguna { it.masaGratis() })
    }

    @Test
    fun `T-AW-4 dibuka pada hari kedua, langsung ke Hari Ini tanpa pertanyaan`() {
        val kemarin = LocalDate.now().minusDays(1)
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(kemarin, kemarin)) }
        bukaAplikasi()
        aturan.tungguTampil(judul(R.string.judul_hari_ini))
        aturan.onAllNodes(judul(R.string.judul_pertanyaan_awal)).assertCountEquals(0)
        aturan.waitForIdle()
        // Masa gratis tidak dimulai ulang.
        assertEquals(kemarin, pakaiPengguna { it.masaGratis() }!!.tanggalMulai)
    }

    @Test
    fun `MT-7 teks minimal 16sp dan area sentuh minimal 48dp di Pertanyaan Awal dan saat uang salah`() {
        bukaPertanyaan()
        aturan.periksaMt7("Pertanyaan Awal")
        tombolLihat.performClick()
        pesanTerlaluKecil.assertIsDisplayed()
        aturan.periksaMt7("Uang Salah")
    }
}
