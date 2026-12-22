package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.tema.TemaDapur
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** AT-2 selama penghapusan berjalan: Pengaturan tidak bisa diubah lagi, jadi tidak ada simpanan yang menyusul. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HapusDataKeadaanTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Test
    fun `AT-2 selama data dihapus isian Pengaturan tidak bisa diketuk`() {
        val hapus = CompletableDeferred<Unit>()
        aturan.setContent { TemaDapur { AplikasiDapur(GudangTiruan(konten, 40_000, HasilPilihan.Lengkap(emptyList()), hapus = hapus)) } }
        aturan.tungguTampil(hasText(teks(R.string.tab_pengaturan)) and hasClickAction())
        aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
        aturan.onNode(tombol(teks(R.string.hapus_semua_data_saya))).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.hapus_semua_data_judul))
        aturan.onNode(tombol(teks(R.string.ya_hapus_semua))).performClick()
        aturan.waitForIdle()

        val tambah = hasContentDescription(teks(R.string.tambah_orang)) and hasClickAction()
        assertTrue("tombol tambah orang masih bisa diketuk", aturan.onAllNodes(tambah).fetchSemanticsNodes().isEmpty())

        hapus.complete(Unit)
        aturan.tungguTampil(judul(R.string.judul_pertanyaan_awal))
    }
}
