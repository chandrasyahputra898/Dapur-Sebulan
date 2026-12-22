package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.bahanDiRumahDipakai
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

/** 23-Menu-Pakai-Bahan: centang Ada Bahan Apa menghitung ulang pilihan Hari Ini (HI-19, BA-5). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HariIniBahanTest {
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

    private fun harapan(tersedia: BahanTersedia, putaran: Int = 0): List<Pilihan> {
        val hasil = susunPilihan(
            hari, 40_000, 4, konten.konten, konten.harga, tersedia, TidakDoyan(), emptyList(), emptySet(),
            urutanSeri(hari, putaran, konten.konten),
        )
        assertTrue("data uji harus LENGKAP: $hasil", hasil is HasilPilihan.Lengkap)
        return (hasil as HasilPilihan.Lengkap).pilihan
    }

    private fun nama(id: MasakanId) = konten.konten.masakan.single { it.id == id }.nama

    private fun Pilihan.masakan() = listOfNotNull(lauk, sayur, pelengkap)

    /** Isi kartu: nama masakan, biaya, label Paling hemat, lalu "Pakai ... di rumah" (23-Menu-Pakai-Bahan). */
    private fun isiKartu(p: Pilihan, diRumah: Set<BahanId>): List<String> {
        val dipakai = bahanDiRumahDipakai(p.masakan(), konten.konten, diRumah).map { it.nama.replaceFirstChar(Char::lowercase) }
        val gabung = when (dipakai.size) {
            0 -> null
            1 -> dipakai[0]
            else -> dipakai.dropLast(1).joinToString(", ") + (if (dipakai.size > 2) "," else "") + " dan " + dipakai.last()
        }
        return p.masakan().map(::nama) + tampilkanBiaya(p.biaya) +
            listOfNotNull(teks(R.string.paling_hemat).takeIf { p.palingHemat }, gabung?.let { teks(R.string.pakai_di_rumah, it) })
    }

    private fun kartuTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    @Test
    fun `23 bahan di rumah dicentang, pilihan dihitung ulang dan kartu menulis Pakai di rumah`() {
        val awal = harapan(BahanTersedia())
        // Bahan sayur pilihan pertama yang bukan bumbu dapur: kartu yang memakainya menulis "Pakai ... di rumah".
        val bahan = konten.konten.masakan.single { it.id == awal[0].sayur }.bahan
            .map { b -> konten.konten.bahan.single { it.id == b.bahan } }
            .first { !it.bumbuDapur }
        val diRumah = setOf(bahan.id)
        val baru = harapan(BahanTersedia(diRumah = diRumah))
        assertTrue("data uji: ada kartu yang memakai ${bahan.nama}", baru.any { p -> bahanDiRumahDipakai(p.masakan(), konten.konten, diRumah).isNotEmpty() })

        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil().size == 3 }
            assertEquals(awal.map { isiKartu(it, emptySet()) }, kartuTampil())
            aturan.onNode(tombol(teks(R.string.ada_bahan_apa))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.ada_bahan_apa))
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().isNotEmpty() }
            aturan.onNode(hasTestTag(TAG_PILIHAN_BAHAN) and hasText(bahan.nama)).performScrollTo().performClick()
            aturan.onNode(tombol(teks(R.string.lihat_menu_cocok))).performClick()
            aturan.waitUntil(10_000) { kartuTampil() == baru.map { isiKartu(it, diRumah) } }
        }
        // HI-19: hasil hitung ulang yang tersimpan dipakai saat dibuka lagi.
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { kartuTampil().size == 3 }
            assertEquals(baru.map { isiKartu(it, diRumah) }, kartuTampil())
        }
    }

    @Test
    fun `HI-19 dan HI-20 centang berubah, putaran Ganti tetap dan catatan tampil dikosongkan`() {
        val gudang = GudangAndroid(konteks)
        val diRumah = setOf(konten.konten.bahan.first { !it.bumbuDapur }.id)
        runBlocking {
            gudang.pilihanHariIni(hari, konten)
            gudang.gantiPilihan(hari, konten)
            assertTrue(pakaiPengguna { it.laukTampil(hari, konten.konten) }.isNotEmpty())
            gudang.ubahTersedia(hari, konten, diRumah.single(), diRumah = true, dicentang = true)
        }
        assertEquals(emptySet<MasakanId>(), pakaiPengguna { it.laukTampil(hari, konten.konten) })
        val tersimpan = pakaiPengguna { it.pilihanHari(hari, konten.konten) }!!
        assertEquals(1, tersimpan.putaran)
        assertEquals(harapan(BahanTersedia(diRumah = diRumah), putaran = 1).map { it.masakan() }, tersimpan.pilihan.map { listOfNotNull(it.lauk, it.sayur, it.pelengkap) })
    }

    @Test
    fun `menu hari itu sudah dipilih, centang tidak menghitung ulang pilihan`() {
        val gudang = GudangAndroid(konteks)
        val awal = harapan(BahanTersedia())
        val bahan = konten.konten.bahan.first { !it.bumbuDapur }.id
        runBlocking {
            gudang.pilihanHariIni(hari, konten)
            gudang.masakIni(hari, Menu(awal[0].lauk, awal[0].sayur, awal[0].pelengkap))
        }
        val sebelum = pakaiPengguna { it.pilihanHari(hari, konten.konten) }
        runBlocking {
            gudang.ubahTersedia(hari, konten, bahan, diRumah = true, dicentang = true)
            gudang.ubahTersedia(hari, konten, bahan, diRumah = false, dicentang = true)
        }
        assertEquals(sebelum, pakaiPengguna { it.pilihanHari(hari, konten.konten) })
        assertEquals(listOf(MenuDimasak(hari, awal[0].lauk, awal[0].sayur, awal[0].pelengkap)), pakaiPengguna { it.riwayat(konten.konten) })
        // Centangnya tetap tersimpan untuk hari berikutnya.
        assertNotEquals(BahanTersedia(), pakaiPengguna { it.bahanTersedia(hari, konten.konten) })
    }
}
