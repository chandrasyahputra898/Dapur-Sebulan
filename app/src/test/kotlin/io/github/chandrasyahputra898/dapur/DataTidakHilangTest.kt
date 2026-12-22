package io.github.chandrasyahputra898.dapur

import android.os.Bundle
import android.os.Parcel
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.android.controller.ActivityController
import java.time.LocalDate

/**
 * MT-10: isian dan layar yang sedang terbuka tidak hilang saat layar diputar, maupun saat aplikasi
 * ditutup sistem di latar belakang lalu dibuka lagi.
 */
@RunWith(RobolectricTestRunner::class)
class DataTidakHilangTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    private val hari = LocalDate.of(2027, 2, 22)
    private var aplikasi: ActivityController<MainActivity>? = null

    @Before
    fun siapkan() = aturJam(hari.atTime(9, 0))

    @After
    fun tutup() {
        aplikasi?.let { if (!it.get().isDestroyed) it.pause().stop().destroy() }
        jamAsli()
    }

    private fun buka() {
        aplikasi = Robolectric.buildActivity(MainActivity::class.java).setup()
    }

    /** Layar diputar mendatar: Activity dibuat ulang dari keadaan tersimpannya. */
    private fun putarLayar() {
        RuntimeEnvironment.setQualifiers("+land")
        aplikasi!!.recreate()
        aturan.waitForIdle()
    }

    /**
     * Sistem menutup aplikasi di latar belakang: yang tersisa hanya keadaan tersimpan yang sudah
     * melewati Parcel, lalu Activity baru dibuat darinya.
     */
    private fun tutupOlehSistem() {
        val lama = aplikasi!!
        val simpan = Bundle()
        lama.pause().stop()
        lama.saveInstanceState(simpan)
        lama.destroy()
        val paket = Parcel.obtain()
        val pulih = try {
            paket.writeBundle(simpan)
            paket.setDataPosition(0)
            paket.readBundle(MainActivity::class.java.classLoader)
        } finally {
            paket.recycle()
        }
        aplikasi = Robolectric.buildActivity(MainActivity::class.java).setup(pulih)
        aturan.waitForIdle()
    }

    /** [periksa] harus tetap benar setelah layar diputar, lalu setelah aplikasi ditutup sistem. */
    private fun tetapAda(periksa: () -> Unit) {
        putarLayar()
        periksa()
        tutupOlehSistem()
        periksa()
    }

    private fun isianAngka(): String =
        tungguIsian().onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.EditableText].text.filter(Char::isDigit)

    private fun isian(): String = tungguIsian().onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    /** Setelah dibuat ulang, data dimuat dulu sebelum kolom isian tampil lagi. */
    private fun tungguIsian() = aturan.also { it.waitUntil(10_000) { it.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() } }

    private fun bukaTab(id: Int) =
        aturan.onNode(hasText(teks(id)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    private fun tungguHariIni() = aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))

    @Test
    fun `MT-10 Pertanyaan Awal, uang yang diketik dan jumlah orang`() {
        buka()
        aturan.tungguTampil(hasText(teks(R.string.lihat_menu_hari_ini)))
        aturan.onNode(hasSetTextAction()).performTextInput("35000")
        aturan.onNode(hasContentDescription(teks(R.string.tambah_orang)) and hasClickAction()).performScrollTo().performClick()
        val limaOrang = konteks.resources.getQuantityString(R.plurals.jumlah_orang, 5, 5)
        aturan.onNode(hasContentDescription(limaOrang)).assertExists()
        tetapAda {
                assertEquals("35000", isianAngka())
            aturan.tungguTampil(hasContentDescription(limaOrang))
        }
    }

    @Test
    fun `MT-10 Ubah uang belanja yang sedang diketik`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        aturan.onNode(tombol(teks(R.string.ubah))).performClick()
        aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        aturan.onNode(hasSetTextAction()).performTextInput("5")
        val diketik = isianAngka()
        tetapAda {
            aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            assertEquals(diketik, isianAngka())
        }
    }

    @Test
    fun `MT-10 Detail Menu yang terbuka, lalu centang Daftar Belanja`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
        aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
        tetapAda { aturan.tungguTampil(judul(R.string.menu_pilihan_ibu)) }
        aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
        aturan.tungguTampil(judul(R.string.daftar_belanja))
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes().isNotEmpty() }
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR)[0].performScrollTo().performClick()
        aturan.waitUntil(5_000) { centangPertama() == ToggleableState.On }
        tetapAda {
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.waitUntil(10_000) { centangPertama() == ToggleableState.On }
        }
    }

    private fun centangPertama(): ToggleableState? =
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.ToggleableState)

    @Test
    fun `MT-10 Ada Bahan Apa, bagian, pencarian, dan bahan yang dicentang`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        aturan.onNode(tombol(teks(R.string.ada_bahan_apa))).performScrollTo().performClick()
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasText(teks(R.string.bagian_dijual)) and hasClickAction()).performClick()
        aturan.onNode(hasSetTextAction()).performTextInput("te")
        aturan.waitForIdle()
        aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN)[0].performClick()
        val dicentang = namaDicentang()
        assertEquals(1, dicentang.size)
        tetapAda {
            aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().isNotEmpty() }
            assertEquals("te", isian())
            aturan.onNode(hasText(teks(R.string.bagian_dijual)) and SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
                .assertExists()
            aturan.waitUntil(10_000) { namaDicentang() == dicentang }
        }
    }

    private fun namaDicentang(): List<String> =
        aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes()
            .filter { it.config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On }
            .map { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } }

    @Test
    fun `MT-10 Resep, pencarian dan resep yang terbuka`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        bukaTab(R.string.tab_resep)
        aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
        aturan.onNode(hasSetTextAction()).performTextInput("tempe")
        tetapAda {
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            assertEquals("tempe", isian())
        }
        val nama = aturan.onAllNodes(hasTestTag(TAG_BARIS_RESEP) and hasClickAction()).fetchSemanticsNodes()[0]
            .config[SemanticsProperties.Text].first().text
        aturan.onAllNodes(hasTestTag(TAG_BARIS_RESEP) and hasClickAction())[0].performClick()
        aturan.tungguTampil(hasText(nama) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        tetapAda { aturan.tungguTampil(hasText(nama) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)) }
    }

    @Test
    fun `MT-10 harga bahan yang sedang diketik`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        bukaTab(R.string.tab_pengaturan)
        aturan.onNode(hasText(teks(R.string.harga_bahan)) and hasClickAction()).performScrollTo().performClick()
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_BARIS_HARGA).fetchSemanticsNodes().isNotEmpty() }
        aturan.onAllNodesWithTag(TAG_BARIS_HARGA)[0].performClick()
        aturan.waitUntil(5_000) { aturan.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        aturan.onNode(hasSetTextAction()).performTextInput("7")
        val diketik = isianAngka()
        tetapAda {
            assertEquals(diketik, isianAngka())
        }
    }

    @Test
    fun `MT-10 kode aktivasi yang sedang diketik`() {
        sudahDijawab()
        buka()
        tungguHariIni()
        bukaTab(R.string.tab_pengaturan)
        aturan.onNode(hasText(teks(R.string.beli_dan_aktivasi)) and hasClickAction()).performScrollTo().performClick()
        aturan.onNode(hasSetTextAction()).performScrollTo().performTextInput("ABCD-EFGH")
        tetapAda {
            assertEquals("ABCD-EFGH", isian())
        }
    }
}
