package io.github.chandrasyahputra898.dapur

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/** 02-Hari-Ini dengan konten.db dan pengguna.db sungguhan, uang Rp40.000 untuk 4 orang (HI-16, HI-18, HI-19, HI-24). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HariIniTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val senin: LocalDateTime = LocalDateTime.of(2027, 2, 1, 9, 0)

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Before
    fun siapkan() {
        aturJam(senin)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    /** Yang menurut aturan inti harus tampil pada [tanggal], tanpa Ganti. */
    private fun harapan(tanggal: LocalDate, riwayat: List<MenuDimasak> = emptyList()): HasilPilihan = susunPilihan(
        tanggal, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), TidakDoyan(), riwayat, emptySet(),
        urutanSeri(tanggal, 0, konten.konten),
    )

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    /** Isi satu kartu dari atas ke bawah: nama masakan, biaya, lalu label kalau ada. */
    private fun isiKartu(p: Pilihan): List<String> =
        listOfNotNull(p.lauk, p.sayur, p.pelengkap).map(::nama) + tampilkanBiaya(p.biaya) +
            listOfNotNull(teks(R.string.paling_hemat).takeIf { p.palingHemat })

    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private fun tungguKartu() = aturan.waitUntil(10_000) { kartuTampil().isNotEmpty() }

    private fun lengkap(tanggal: LocalDate): List<List<String>> {
        val hasil = harapan(tanggal)
        assertTrue("data uji harus LENGKAP pada $tanggal: $hasil", hasil is HasilPilihan.Lengkap)
        return (hasil as HasilPilihan.Lengkap).pilihan.map(::isiKartu)
    }

    @Test
    fun `LENGKAP tiga kartu menu dengan nama, biaya, dan satu label Paling hemat sesuai aturan inti`() {
        val diharapkan = lengkap(senin.toLocalDate())
        bukaAplikasi()
        tungguKartu()
        assertEquals(diharapkan, kartuTampil())
        aturan.onAllNodesWithText(teks(R.string.paling_hemat)).assertCountEquals(1)
        // Baris uang belanja di atas kartu.
        aturan.onNodeWithText(konteks.resources.getQuantityString(R.plurals.uang_belanja_orang, 4, 4)).assertIsDisplayed()
        aturan.onNodeWithText("Rp40.000").assertIsDisplayed()
        aturan.periksaMt7("Hari Ini LENGKAP")
    }

    @Test
    fun `T-HI-13 dibuka tiga kali pada hari yang sama, pilihannya sama`() {
        val pertama = bukaAplikasi().use {
            tungguKartu()
            kartuTampil()
        }
        val tersimpan = pakaiPengguna { it.pilihanHari(senin.toLocalDate(), konten.konten) }!!
        assertEquals(0, tersimpan.putaran)
        assertEquals(3, tersimpan.pilihan.size)
        // Lauk kartu pertama dicatat dimasak kemarin. Kalau pilihan disusun ulang, lauk itu kena masa
        // jeda dan hasilnya berubah; karena pilihan hari ini sudah tersimpan, yang tampil harus tetap.
        val kemarin = MenuDimasak(senin.toLocalDate().minusDays(1), tersimpan.pilihan[0].lauk, tersimpan.pilihan[0].sayur)
        pakaiPengguna { it.catatMasak(kemarin) }
        assertNotEquals(harapan(senin.toLocalDate()), harapan(senin.toLocalDate(), listOf(kemarin)))

        aturJam(senin.withHour(14))
        val kedua = bukaAplikasi().use {
            tungguKartu()
            kartuTampil()
        }
        aturJam(senin.withHour(23).withMinute(59))
        val ketiga = bukaAplikasi().use {
            tungguKartu()
            kartuTampil()
        }
        assertEquals(pertama, kedua)
        assertEquals(pertama, ketiga)
    }

    @Test
    fun `T-HI-16 aplikasi terbuka melewati tengah malam lalu dilihat lagi, pilihan hari baru tampil`() {
        val selasa = senin.toLocalDate().plusDays(1)
        aturJam(senin.withHour(23).withMinute(59).withSecond(30))
        val layar = bukaAplikasi()
        tungguKartu()
        assertEquals(lengkap(senin.toLocalDate()), kartuTampil())

        aturJam(selasa.atTime(0, 0, 30))
        layar.moveToState(Lifecycle.State.CREATED)
        layar.moveToState(Lifecycle.State.RESUMED)
        val diharapkan = lengkap(selasa)
        aturan.waitUntil(10_000) { kartuTampil() == diharapkan }
        assertEquals(0, pakaiPengguna { it.pilihanHari(selasa, konten.konten) }!!.putaran)
    }

    @Test
    fun `HI-24 layar dibiarkan terbuka melewati pukul 00_00, pilihan hari baru tampil sendiri`() {
        val selasa = senin.toLocalDate().plusDays(1)
        aturJam(senin.withHour(23).withMinute(59).withSecond(59))
        bukaAplikasi()
        tungguKartu()
        assertEquals(lengkap(senin.toLocalDate()), kartuTampil())

        // Tanpa ditutup atau dibuka lagi: hanya jam yang lewat tengah malam.
        aturJam(selasa.atTime(0, 0, 1))
        val diharapkan = lengkap(selasa)
        aturan.waitUntil(10_000) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
            kartuTampil() == diharapkan
        }
    }
}
