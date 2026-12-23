package io.github.chandrasyahputra898.dapur

import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ActivityScenario
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.takaranKeluarga
import io.github.chandrasyahputra898.dapur.inti.tulisTakaranResep
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

/** 06-Detail-Resep dan 43-Resep-Alergi dari tab Resep: RS-2, RS-3, RS-4, SK-1, SK-4, T-RS-2, MT-7. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class DetailResepTest {
    @get:Rule
    val aturan = aturanCompose()

    @get:Rule
    val tutup = TutupAplikasi()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Before
    fun siapkan() {
        aturJam(LocalDateTime.of(2027, 2, 1, 9, 0))
        // Enam anggota keluarga, supaya takaran resep 4 porsi berubah (RS-2).
        pakaiPengguna { it.simpanPengaturan(Pengaturan(40_000, 6, pengingatAktif = false, jamPengingat = LocalTime.of(15, 0))) }
    }

    @After
    fun pulihkan() = jamAsli()

    private fun masakan(id: String): Masakan = konten.konten.masakan.single { it.id == MasakanId(id) }

    private fun bukaResep(m: Masakan) {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.tab_resep)) and hasClickAction()).performClick()
        aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BARIS_RESEP).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasTestTag(TAG_BARIS_RESEP) and hasText(m.nama) and hasClickAction()).performScrollTo().performClick()
        aturan.tungguTampil(hasText(m.nama) and androidx.compose.ui.test.isHeading())
    }

    private fun barisBahan(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_BAHAN_RESEP).fetchSemanticsNodes().map { n -> n.config[SemanticsProperties.Text].map { it.text } }

    private fun langkah(): List<Pair<String, Float>> =
        aturan.onAllNodesWithTag(TAG_LANGKAH_RESEP, useUnmergedTree = true).fetchSemanticsNodes().map { n ->
            val tata = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(tata)
            tata.single().layoutInput.text.text to tata.single().layoutInput.style.fontSize.value
        }

    private fun layarMenyala(app: ActivityScenario<MainActivity>): Boolean {
        var menyala = false
        fun cari(v: View) {
            if (v.keepScreenOn) menyala = true
            if (v is ViewGroup) (0 until v.childCount).forEach { cari(v.getChildAt(it)) }
        }
        app.onActivity { cari(it.window.decorView) }
        return menyala
    }

    private fun tidakDoyan(): TidakDoyan = pakaiPengguna { it.tidakDoyan(konten.konten) }

    @Test
    fun `06 bahan dengan takaran 6 orang, bumbu secukupnya, pengganti, langkah 20sp, dan layar menyala`() {
        val tongkolBalado = masakan("L1")
        val resep = konten.resep.getValue(tongkolBalado.id)
        bukaAplikasi().use { app ->
            assertFalse(layarMenyala(app))
            bukaResep(tongkolBalado)
            aturan.onNodeWithText(konteks.resources.getQuantityString(R.plurals.jumlah_orang, 6, 6)).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.dari_daerah, resep.asalDaerah)).assertIsDisplayed()

            // T-RS-2 di layar: 500 gram tongkol untuk 4 porsi tertulis 750 gram untuk 6 orang.
            val harapan = tongkolBalado.bahan.mapNotNull { br ->
                val b = konten.konten.bahan.single { it.id == br.bahan }
                if (b.bumbuDapur) null else listOf(b.nama, tulisTakaranResep(takaranKeluarga(br.jumlah, 6, konten.satuanDasar.getValue(b.id)), konten.satuanDasar.getValue(b.id)))
            }
            assertEquals(harapan, barisBahan())
            assertTrue(barisBahan().toString(), listOf("Tongkol", "750 gram") in barisBahan())
            val bumbu = tongkolBalado.bahan.map { br -> konten.konten.bahan.single { it.id == br.bahan } }.filter { it.bumbuDapur }
            val namaBumbu = bumbu.mapIndexed { i, b -> if (i == 0) b.nama else b.nama.lowercase(Locale.ROOT) }.joinToString(", ")
            aturan.onNodeWithText(teks(R.string.bumbu_secukupnya, namaBumbu)).performScrollTo().assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.bisa_diganti, "Tongkol", "ikan kembung")).performScrollTo().assertIsDisplayed()

            assertEquals(resep.langkah, langkah().map { it.first })
            langkah().forEach { (isi, ukuran) -> assertTrue("$isi ${ukuran}sp", ukuran >= 20f) }
            aturan.onNodeWithText(teks(R.string.layar_tetap_menyala)).performScrollTo().assertIsDisplayed()
            // Tongkol balado tidak memuat alergen umum.
            assertTrue(aturan.onAllNodes(hasText(teks(R.string.periksa_alergi), substring = true)).fetchSemanticsNodes().isEmpty())
            aturan.periksaMt7("Detail Resep")

            // RS-3 dan RS-4.
            assertTrue(layarMenyala(app))
            aturan.waitUntil(5_000) { pakaiPengguna { it.resepDibuka(konten.konten) } == setOf(tongkolBalado.id) }

            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performScrollTo().performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BARIS_RESEP).fetchSemanticsNodes().isNotEmpty() }
            assertFalse(layarMenyala(app))
        }
    }

    @Test
    fun `43 masakan dengan telur diberi tanda alergen`() {
        val telurBumbuMerah = masakan("L3")
        bukaAplikasi().use {
            bukaResep(telurBumbuMerah)
            aturan.onNodeWithText(teks(R.string.mengandung_alergen, "telur"), substring = true).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.periksa_alergi), substring = true).assertIsDisplayed()
            aturan.periksaMt7("Detail Resep alergi")
        }
    }

    @Test
    fun `SK-1 Keluarga tidak doyan menandai masakan, Batalkan tanda melepasnya`() {
        val tongkolBalado = masakan("L1")
        bukaAplikasi().use {
            bukaResep(tongkolBalado)
            // Tombolnya tampil setelah tanda tidak doyan terbaca.
            aturan.tungguTampil(tombol(teks(R.string.keluarga_tidak_doyan)))
            aturan.onNode(tombol(teks(R.string.keluarga_tidak_doyan))).performScrollTo().performClick()
            aturan.waitUntil(5_000) { tidakDoyan() == TidakDoyan(masakan = setOf(tongkolBalado.id)) }
            aturan.onNodeWithText(teks(R.string.sudah_ditandai_tidak_doyan)).performScrollTo().assertIsDisplayed()
            aturan.periksaMt7("Detail Resep ditandai")

            aturan.onNode(tombol(teks(R.string.batalkan_tanda))).performScrollTo().performClick()
            aturan.waitUntil(5_000) { tidakDoyan() == TidakDoyan() }
            aturan.onNode(tombol(teks(R.string.keluarga_tidak_doyan))).performScrollTo().assertIsDisplayed()
            // Kembali menunggu tanda tersimpan, dan masakannya tetap ada di daftar Resep tanpa tanda.
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performScrollTo().performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BARIS_RESEP).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun `03 dan 05 tombol Resep di setiap masakan membuka Detail Resep, lalu kembali ke layar asalnya`() {
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().size == 3 }
            aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
            val tersimpan = pakaiPengguna { it.pilihanHari(java.time.LocalDate.of(2027, 2, 1), konten.konten) }!!
            val lauk = masakan(tersimpan.pilihan.first().lauk.nilai)

            aturan.onNode(hasContentDescription(teks(R.string.buka_resep, lauk.nama)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(hasText(lauk.nama) and androidx.compose.ui.test.isHeading())
            aturan.onNodeWithText(teks(R.string.layar_tetap_menyala)).performScrollTo().assertIsDisplayed()
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))

            // 05: menu sudah dipilih di Hari Ini.
            aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performClick()
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            aturan.onNode(hasContentDescription(teks(R.string.buka_resep, lauk.nama)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(hasText(lauk.nama) and androidx.compose.ui.test.isHeading())
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            aturan.periksaMt7("Menu sudah dipilih dengan tombol Resep")
        }
    }

    @Test
    fun `foto orang lain diberi keterangan pembuat dan lisensinya`() {
        bukaAplikasi().use {
            bukaResep(masakan("L4"))
            aturan.onNodeWithText(teks(R.string.sumber_foto, "Gunawan Kartapranata, CC BY-SA 4.0, Wikimedia Commons")).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `keterangan foto orang lain memuat alamat lisensinya`() {
        bukaAplikasi().use {
            bukaResep(masakan("L4"))
            aturan.onNodeWithText("creativecommons.org/licenses/by-sa/4.0", substring = true).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `foto atau gambar sendiri tanpa keterangan sumber`() {
        bukaAplikasi().use {
            bukaResep(masakan("L3"))
            aturan.onAllNodes(hasText(teks(R.string.sumber_foto, ""), substring = true)).assertCountEquals(0)
        }
    }
}
