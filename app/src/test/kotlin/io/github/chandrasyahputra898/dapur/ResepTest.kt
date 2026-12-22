package io.github.chandrasyahputra898.dapur

import android.graphics.BitmapFactory
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import io.github.chandrasyahputra898.dapur.data.FOLDER_FOTO
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.Masakan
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
import java.time.LocalDateTime

/** Tab Resep: 40-Resep, 41-Cari-Resep, dan 42-Resep-Tidak-Ada (RS-1, T-RS-1, T-SK-3, T-RS-3). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class ResepTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Before
    fun siapkan() {
        aturJam(LocalDateTime.of(2027, 2, 1, 9, 0))
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun info(m: Masakan): String {
        val i = konten.info.getValue(m.id)
        val menit = konteks.resources.getQuantityString(R.plurals.menit_masak, i.waktuMenit, i.waktuMenit)
        return teks(R.string.info_masakan, menit, konteks.resources.getStringArray(R.array.tingkat_pedas)[i.pedas])
    }

    /** Teks setiap baris resep yang tampil, urut dari atas. */
    private fun barisTampil(): List<List<String>> =
        aturan.onAllNodesWithTag(TAG_BARIS_RESEP).fetchSemanticsNodes().map { n -> n.config[SemanticsProperties.Text].map { it.text } }

    private fun bukaResep() {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.tab_resep)) and hasClickAction()).performClick()
        aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_BARIS_RESEP).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun cari(kata: String) = aturan.onNode(hasSetTextAction() and hasContentDescription(teks(R.string.cari_nama_masakan))).performTextReplacement(kata)

    /** Urutan tampil: lauk, sayur, lalu pelengkap; di dalamnya urutan konten.db. */
    private fun urut(masakan: List<Masakan>) = JenisMasakan.entries.flatMap { j -> masakan.filter { it.jenis == j } }

    @Test
    fun `40 semua resep tampil per jenis dengan lama masak dan tingkat pedas`() {
        bukaAplikasi().use {
            bukaResep()
            aturan.onNode(judul(R.string.judul_resep)).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.cari_nama_masakan)).assertIsDisplayed()
            assertEquals(urut(konten.konten.masakan).map { listOf(it.nama, info(it)) }, barisTampil())
            val jenis = konteks.resources.getStringArray(R.array.jenis_masakan)
            konten.konten.masakan.map { it.jenis }.distinct().forEach {
                aturan.onNode(hasText(jenis[it.ordinal]) and isHeading()).performScrollTo().assertIsDisplayed()
            }
            aturan.periksaMt7("Resep")
        }
    }

    @Test
    fun `T-RS-1 mencari TEMPE menemukan Tempe orek, Hapus pencarian menampilkan semua`() {
        bukaAplikasi().use {
            bukaResep()
            cari("TEMPE")
            val tempe = urut(konten.konten.masakan.filter { it.nama.contains("tempe", ignoreCase = true) })
            aturan.waitUntil(5_000) { barisTampil() == tempe.map { listOf(it.nama, info(it)) } }
            assertTrue(barisTampil().any { it.first() == "Tempe orek" })
            aturan.onNode(hasContentDescription(teks(R.string.hapus_pencarian))).performClick()
            aturan.waitUntil(5_000) { barisTampil().size == konten.konten.masakan.size }
        }
    }

    @Test
    fun `T-SK-3 masakan bertanda tidak doyan tetap ditemukan dengan tandanya`() {
        val ditandai = konten.konten.masakan.first { it.nama == "Tempe orek" }
        // Lewat bahan: semua masakan bertelur ikut bertanda.
        val telur = BahanId("telur")
        val lewatBahan = konten.konten.masakan.filter { m -> m.bahan.any { it.bahan == telur } }
        pakaiPengguna {
            runBlocking {
                it.ubahTidakDoyan(ditandai.id, tandai = true)
                it.ubahTidakDoyanBahan(telur, tandai = true)
            }
        }
        bukaAplikasi().use {
            bukaResep()
            cari("tempe orek")
            // Pencarian menemukan Tempe orek dan Tempe orek kecap; hanya yang ditandai yang bertanda.
            val harapan = urut(konten.konten.masakan.filter { it.nama.contains("tempe orek", ignoreCase = true) }).map { m ->
                listOf(m.nama, info(m)) + if (m.id == ditandai.id || m in lewatBahan) listOf(teks(R.string.tidak_doyan)) else emptyList()
            }
            runCatching { aturan.waitUntil(5_000) { barisTampil() == harapan } }
            assertEquals(harapan, barisTampil())
            cari("")
            aturan.waitUntil(5_000) { barisTampil().size == konten.konten.masakan.size }
            val bertanda = barisTampil().filter { teks(R.string.tidak_doyan) in it }.map { it.first() }.toSet()
            assertEquals((lewatBahan + ditandai).map { it.nama }.toSet(), bertanda)
        }
    }

    @Test
    fun `42 resep tidak ditemukan, Lihat semua resep mengosongkan pencarian`() {
        bukaAplikasi().use {
            bukaResep()
            cari("rendang")
            aturan.tungguTampil(hasText(teks(R.string.resep_belum_ada)) and isHeading())
            aturan.onNodeWithText(teks(R.string.coba_nama_pendek)).assertIsDisplayed()
            assertEquals(0, barisTampil().size)
            aturan.periksaMt7("Resep tidak ditemukan")
            aturan.onNode(tombol(teks(R.string.lihat_semua_resep))).performClick()
            aturan.waitUntil(5_000) { barisTampil().size == konten.konten.masakan.size }
            aturan.onNodeWithText(teks(R.string.cari_nama_masakan)).assertIsDisplayed()
        }
    }

    @Test
    fun `T-RS-3 foto setiap resep ada di aset dan terbaca tanpa internet`() {
        konten.konten.masakan.forEach { m ->
            val berkas = konten.foto.getValue(m.id)
            val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            konteks.assets.open("$FOLDER_FOTO/$berkas").use { BitmapFactory.decodeStream(it, null, ukuran) }
            assertTrue("foto ${m.nama} tidak terbaca", ukuran.outWidth > 0 && ukuran.outHeight > 0)
        }
    }
}
