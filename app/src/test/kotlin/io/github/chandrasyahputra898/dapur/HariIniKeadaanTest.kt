package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.Biaya
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.HasilGanti
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.tema.TemaDapur
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

/**
 * Keadaan Hari Ini selain LENGKAP (PRD 4.5): 12-Pilihan-Sedikit, 13-Uang-Kurang, dan
 * 14-Semua-Tidak-Doyan. Hasil aturan dimasukkan langsung lewat gudang tiruan; konten tetap konten.db sungguhan.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HariIniKeadaanTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    private class GudangTiruan(val konten: KontenBawaan, val uangBelanja: Int, val hasil: HasilPilihan) : GudangDapur {
        override suspend fun muat() = DataAwal(konten, Pengaturan(uangBelanja, 4, pengingatAktif = false, jamPengingat = LocalTime.of(15, 0)))

        override suspend fun simpanJawaban(uangBelanja: Int, anggota: Int) = Unit

        override suspend fun catatHariIniTampil() = Unit

        override suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan) = hasil

        override suspend fun ubahUangBelanja(uangBelanja: Int, tanggal: LocalDate, konten: KontenBawaan) = hasil

        override suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan) = HasilGanti(hasil, emptySet(), diulang = false)

        override suspend fun rincianBelanja(tanggal: LocalDate, konten: KontenBawaan, menu: Menu) =
            DaftarBelanja(4, emptyList(), emptyList(), emptyList(), emptyList(), Biaya(0, 0))

        override suspend fun menuDipilih(tanggal: LocalDate, konten: KontenBawaan): Pilihan? = null

        override suspend fun masakIni(tanggal: LocalDate, menu: Menu) = Unit

        override suspend fun gantiMenu(tanggal: LocalDate) = Unit
    }

    private fun tampilkan(uangBelanja: Int, hasil: HasilPilihan) {
        aturan.setContent { TemaDapur { AplikasiDapur(GudangTiruan(konten, uangBelanja, hasil)) } }
        aturan.tungguTampil(judul(R.string.judul_hari_ini))
        // Hasil dimuat di luar utas utama: tunggu sampai bagian bawahnya tampil.
        aturan.tungguTampil(tombol(teks(if (hasil is HasilPilihan.Habis) R.string.buka_selera_keluarga else R.string.ganti_pilihan)))
        aturan.waitForIdle()
    }

    private val tempeOrekTumisKangkung = Pilihan(MasakanId("L2"), MasakanId("S1"), pelengkap = null, Biaya(14_000, 18_000), palingHemat = false)

    private fun jumlahKartu(n: Int) = aturan.onAllNodesWithTag(TAG_KARTU_MENU).assertCountEquals(n)

    @Test
    fun `LENGKAP tanpa pesan pilihan sedikit`() {
        val murah = tempeOrekTumisKangkung.copy(palingHemat = true)
        val lain = Pilihan(MasakanId("L1"), MasakanId("S2"), MasakanId("P1"), Biaya(31_000, 40_000), palingHemat = false)
        val ketiga = Pilihan(MasakanId("L3"), MasakanId("S3"), pelengkap = null, Biaya(19_000, 25_000), palingHemat = false)
        tampilkan(40_000, HasilPilihan.Lengkap(listOf(murah, lain, ketiga)))
        jumlahKartu(3)
        aturan.onAllNodesWithText(teks(R.string.pilihan_sedikit)).assertCountEquals(0)
    }

    @Test
    fun `SEBAGIAN kartu yang ada dengan pesan pilihan sedikit, seperti T-HI-4`() {
        tampilkan(20_000, HasilPilihan.Sebagian(listOf(tempeOrekTumisKangkung)))
        aturan.onNodeWithText(teks(R.string.pilihan_sedikit)).assertIsDisplayed()
        jumlahKartu(1)
        aturan.onNodeWithText("Tempe orek", substring = true).assertIsDisplayed()
        aturan.onAllNodesWithText(teks(R.string.paling_hemat)).assertCountEquals(0)
        aturan.onNode(tombol(teks(R.string.ganti_pilihan))).assertIsDisplayed()
        aturan.periksaMt7("Hari Ini SEBAGIAN")
    }

    @Test
    fun `KURANG menu termurah dengan kekurangannya, seperti T-HI-5`() {
        tampilkan(10_000, HasilPilihan.Kurang(tempeOrekTumisKangkung, kekuranganRupiah = 8_000))
        aturan.onNode(hasText(teks(R.string.uang_kurang_judul, "Rp8.000")) and isHeading()).assertIsDisplayed()
        aturan.onNodeWithText(teks(R.string.uang_kurang_isi)).assertIsDisplayed()
        jumlahKartu(1)
        aturan.onAllNodesWithText(teks(R.string.pilihan_sedikit)).assertCountEquals(0)
        aturan.onNode(tombol(teks(R.string.ganti_pilihan))).assertIsDisplayed()
        aturan.periksaMt7("Hari Ini KURANG")
    }

    @Test
    fun `HABIS semua sayur tidak doyan, seperti T-HI-12, dengan tombol ke Selera Keluarga`() {
        tampilkan(40_000, HasilPilihan.Habis(laukHabis = false, sayurHabis = true))
        aturan.onNode(judul(R.string.habis_sayur)).assertIsDisplayed()
        aturan.onNodeWithText(teks(R.string.habis_isi)).assertIsDisplayed()
        jumlahKartu(0)
        // 14-Semua-Tidak-Doyan tidak punya tombol Ganti: menyusun ulang tetap memberi HABIS.
        aturan.onAllNodes(tombol(teks(R.string.ganti_pilihan))).assertCountEquals(0)
        aturan.periksaMt7("Hari Ini HABIS")
        // Layar Selera Keluarga dibangun di tahap 3 dan dibuka dari Pengaturan.
        aturan.onNode(tombol(teks(R.string.buka_selera_keluarga))).performClick()
        aturan.onNode(judul(R.string.judul_pengaturan)).assertIsDisplayed()
        aturan.onNode(tombol(teks(R.string.tab_pengaturan))).assertIsSelected()
    }

    @Test
    fun `HABIS menyebut lauk, atau lauk dan sayur, sesuai yang habis`() {
        tampilkan(40_000, HasilPilihan.Habis(laukHabis = true, sayurHabis = false))
        aturan.onNode(judul(R.string.habis_lauk)).assertIsDisplayed()
    }

    @Test
    fun `HABIS lauk dan sayur sekaligus`() {
        tampilkan(40_000, HasilPilihan.Habis(laukHabis = true, sayurHabis = true))
        aturan.onNode(judul(R.string.habis_lauk_sayur)).assertIsDisplayed()
    }
}
