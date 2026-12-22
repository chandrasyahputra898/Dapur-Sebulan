package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Kerangka aplikasi dengan konten.db sungguhan dari aset, setelah Pertanyaan Awal dijawab (PRD 3, MT-7). */
@RunWith(RobolectricTestRunner::class)
class TampilanDasarTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val tab = listOf(R.string.tab_hari_ini, R.string.tab_resep, R.string.tab_simpanan, R.string.tab_pengaturan)
    private val judulTab = listOf(R.string.judul_hari_ini, R.string.judul_resep, R.string.judul_simpanan, R.string.judul_pengaturan)

    /** Tombol tab di navigasi bawah; judul layar Resep dan seterusnya memakai kata yang sama. */
    private fun tombolTab(id: Int) = aturan.onNode(tombol(teks(id)))

    private fun bukaHariIni() = bukaAplikasi().also { aturan.tungguTampil(judul(R.string.judul_hari_ini)) }

    @Before
    fun siapkan() = sudahDijawab()

    @Test
    fun `PRD 3 setelah pembuka, Hari Ini tampil dengan logo dan navigasi bawah empat tab`() {
        bukaHariIni()
        aturan.onNode(judul(R.string.judul_hari_ini)).assertIsDisplayed()
        aturan.onNodeWithContentDescription(teks(R.string.nama_aplikasi)).assertIsDisplayed()
        tab.forEach { tombolTab(it).assertIsDisplayed() }
        tombolTab(R.string.tab_hari_ini).assertIsSelected()
    }

    @Test
    fun `PRD 3 setiap tab membuka layarnya dan tombol kembali kembali ke Hari Ini`() {
        val layar = bukaHariIni()
        tab.zip(judulTab).drop(1).forEach { (t, j) ->
            tombolTab(t).performClick()
            aturan.onNode(judul(j)).assertIsDisplayed()
            tombolTab(t).assertIsSelected()
            layar.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            aturan.onNode(judul(R.string.judul_hari_ini)).assertIsDisplayed()
        }
        // Di Hari Ini aplikasi tidak menahan tombol kembali, jadi Android menutup atau menyembunyikannya seperti biasa.
        layar.onActivity { assertFalse(it.onBackPressedDispatcher.hasEnabledCallbacks()) }
    }

    @Test
    fun `MT-7 teks minimal 16sp dan area sentuh minimal 48dp di setiap tab`() {
        bukaHariIni()
        tab.forEach { t ->
            tombolTab(t).performClick()
            aturan.periksaMt7("tab ${teks(t)}")
        }
    }
}
