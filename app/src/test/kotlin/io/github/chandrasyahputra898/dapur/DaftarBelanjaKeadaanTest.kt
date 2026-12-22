package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.Biaya
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.susunDaftarBelanja
import io.github.chandrasyahputra898.dapur.tema.TemaDapur
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 30-Belanja-Sebagian-Ada dan 31-Belanja-Semua-Ada (DB-3, T-DB-2, T-DB-3). Bahan di rumah belum
 * bisa dicentang sebelum tahap 3, jadi daftarnya dimasukkan lewat gudang tiruan.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class DaftarBelanjaKeadaanTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    private val tempeOrekTumisKangkung = Pilihan(MasakanId("L2"), MasakanId("S1"), pelengkap = null, Biaya(14_000, 18_000), palingHemat = false)

    private fun daftar(diRumah: Set<BahanId>): DaftarBelanja =
        susunDaftarBelanja(listOf(MasakanId("L2"), MasakanId("S1")), 4, konten.konten, konten.harga, diRumah)

    private fun bukaDaftar(d: DaftarBelanja) {
        val gudang = GudangTiruan(konten, 40_000, HasilPilihan.Lengkap(emptyList()), dipilih = tempeOrekTumisKangkung, daftar = d)
        aturan.setContent { TemaDapur { AplikasiDapur(gudang) } }
        aturan.tungguTampil(tombol(teks(R.string.buka_daftar_belanja)))
        aturan.onNode(tombol(teks(R.string.buka_daftar_belanja))).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.daftar_belanja))
        // Isi daftar dimuat di luar utas utama, sesudah judulnya.
        val maju = if (d.semuaSudahAda) teks(R.string.semua_bahan_sudah_ada)
        else konteks.resources.getQuantityString(R.plurals.bahan_perlu_dibeli, d.barang.size, d.barang.size)
        aturan.tungguTampil(hasText(konteks.resources.getQuantityString(R.plurals.untuk_orang_maju, 4, 4, maju)))
        aturan.waitForIdle()
    }

    @Test
    fun `30 sebagian ada di rumah, barisnya hilang dan ditulis di Sudah ada`() {
        val semua = daftar(emptySet())
        val diRumah = semua.barang.first().bahan
        val d = daftar(setOf(diRumah))
        assertTrue("data uji: masih ada yang dibeli", !d.semuaSudahAda)
        bukaDaftar(d)
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).assertCountEquals(semua.barang.size - 1)
        aturan.onNodeWithText("${teks(R.string.sudah_ada_label)} ${d.sudahAda.joinToString(", ")}").performScrollTo().assertIsDisplayed()
        aturan.onNode(tombol(teks(R.string.kirim_daftar_belanja))).assertIsDisplayed()
        aturan.periksaMt7("Belanja Sebagian Ada")
    }

    @Test
    fun `31 semua ada di rumah, tinggal masak tanpa perkiraan dan Kirim`() {
        val d = daftar(daftar(emptySet()).barang.map { it.bahan }.toSet())
        assertTrue("data uji: semua sudah ada", d.semuaSudahAda)
        bukaDaftar(d)
        aturan.onNode(judul(R.string.semua_ada_tinggal_masak)).assertIsDisplayed()
        aturan.onNodeWithText(
            konteks.resources.getQuantityString(R.plurals.untuk_orang_maju, 4, 4, teks(R.string.semua_bahan_sudah_ada)),
        ).assertIsDisplayed()
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).assertCountEquals(0)
        aturan.onAllNodesWithTag(TAG_PERKIRAAN).assertCountEquals(0)
        aturan.onAllNodes(tombol(teks(R.string.kirim_daftar_belanja))).assertCountEquals(0)
        aturan.onAllNodesWithText(teks(R.string.sudah_ada_label), substring = true).assertCountEquals(1)
        aturan.periksaMt7("Belanja Semua Ada")
        // Resep disambung di tahap 3; sementara Buka resepnya kembali ke menu hari ini.
        aturan.onNode(tombol(teks(R.string.buka_resepnya))).performClick()
        aturan.tungguTampil(judul(R.string.judul_menu_siap))
        aturan.onNodeWithText(teks(R.string.semua_bahan_sudah_ada)).performScrollTo().assertIsDisplayed()
    }
}
