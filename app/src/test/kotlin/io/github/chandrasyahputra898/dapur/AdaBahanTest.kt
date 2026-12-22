package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.KelompokBahan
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
import java.time.LocalDate
import java.time.LocalDateTime

/** 20-Bahan-Kosong, 21-Bahan-Di-Rumah, dan 22-Bahan-Dijual dengan konten.db dan pengguna.db sungguhan (BA-1, BA-2). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class AdaBahanTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val senin: LocalDateTime = LocalDateTime.of(2027, 2, 1, 9, 0)
    private val hari: LocalDate = senin.toLocalDate()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    private val pilihan: List<Bahan> by lazy { konten.konten.bahan.filterNot { it.bumbuDapur } }
    private val sayur: Bahan by lazy { pilihan.first { it.kelompok == KelompokBahan.SAYUR } }
    private val sayurLain: Bahan by lazy { pilihan.filter { it.kelompok == KelompokBahan.SAYUR }[1] }
    private val lauk: Bahan by lazy { pilihan.first { it.kelompok == KelompokBahan.LAUK } }

    @Before
    fun siapkan() {
        aturJam(senin)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun chip(b: Bahan) = hasTestTag(TAG_PILIHAN_BAHAN) and hasText(b.nama)

    private fun keadaan(b: Bahan): ToggleableState? =
        aturan.onNode(chip(b), useUnmergedTree = false).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState)

    private fun jumlah(n: Int): String =
        if (n == 0) teks(R.string.belum_ada) else konteks.resources.getQuantityString(R.plurals.jumlah_dicentang, n, n)

    private fun bagian(judulBagian: Int, n: Int) = hasText(teks(judulBagian)) and hasText(jumlah(n))

    private fun tersedia(): BahanTersedia = pakaiPengguna { it.bahanTersedia(hari, konten.konten) }

    private fun bukaAdaBahan() {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().size == 3 }
        aturan.onNode(tombol(teks(R.string.ada_bahan_apa))).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.ada_bahan_apa))
        aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun `20 keadaan kosong, tiga kelompok, tanpa bumbu dapur`() {
        val kelompok = konteks.resources.getStringArray(R.array.kelompok_bahan)
        bukaAplikasi().use {
            bukaAdaBahan()
            aturan.onNode(bagian(R.string.bagian_di_rumah, 0)).assertIsDisplayed()
            aturan.onNode(bagian(R.string.bagian_dijual, 0)).assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.keterangan_di_rumah)).assertIsDisplayed()
            aturan.onNode(hasSetTextAction()).assertIsDisplayed()
            // BA-2: sayur, lauk, dan lainnya; bumbu segar ikut Lainnya.
            listOf(KelompokBahan.SAYUR, KelompokBahan.LAUK, KelompokBahan.LAINNYA).forEach {
                aturan.onNode(hasText(kelompok[it.ordinal]) and isHeading()).performScrollTo().assertIsDisplayed()
            }
            aturan.onNode(hasText(kelompok[KelompokBahan.BUMBU_SEGAR.ordinal]) and isHeading()).assertDoesNotExist()
            val tampil = aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes()
            assertEquals(pilihan.size, tampil.size)
            assertTrue(tampil.all { it.config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.Off })
            // HI-11: bumbu dapur tidak ditampilkan.
            konten.konten.bahan.filter { it.bumbuDapur }.forEach { aturan.onNode(chip(it)).assertDoesNotExist() }
            aturan.onNode(tombol(teks(R.string.lihat_menu))).assertIsDisplayed()
            aturan.periksaMt7("Ada Bahan Apa")
        }
    }

    @Test
    fun `21 dan 22 satu ketukan mencentang, kedua bagian terpisah dan tersimpan`() {
        bukaAplikasi().use {
            bukaAdaBahan()
            aturan.onNode(chip(sayur)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { keadaan(sayur) == ToggleableState.On }
            aturan.onNode(chip(lauk)).performScrollTo().performClick()
            aturan.onNode(bagian(R.string.bagian_di_rumah, 2)).assertIsDisplayed()
            aturan.onNode(tombol(teks(R.string.lihat_menu_cocok))).assertIsDisplayed()
            aturan.waitUntil(5_000) { tersedia() == BahanTersedia(diRumah = setOf(sayur.id, lauk.id)) }

            // 22: bagian dijual punya centangnya sendiri.
            aturan.onNode(bagian(R.string.bagian_dijual, 0)).performClick()
            aturan.onNodeWithText(teks(R.string.keterangan_dijual)).assertIsDisplayed()
            aturan.waitUntil(5_000) { keadaan(sayur) == ToggleableState.Off }
            aturan.onNode(chip(sayurLain)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { keadaan(sayurLain) == ToggleableState.On }
            aturan.onNode(bagian(R.string.bagian_dijual, 1)).assertIsDisplayed()
            aturan.waitUntil(5_000) { tersedia().dijual == setOf(sayurLain.id) }

            // Ketukan kedua melepas centang.
            aturan.onNode(bagian(R.string.bagian_di_rumah, 2)).performClick()
            aturan.onNode(chip(lauk)).performScrollTo().performClick()
            aturan.waitUntil(5_000) { keadaan(lauk) == ToggleableState.Off }
            aturan.onNode(bagian(R.string.bagian_di_rumah, 1)).assertIsDisplayed()
            aturan.waitUntil(5_000) { tersedia() == BahanTersedia(diRumah = setOf(sayur.id), dijual = setOf(sayurLain.id)) }

            aturan.onNode(tombol(teks(R.string.lihat_menu_cocok))).performClick()
            aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        }
        // Dibuka lagi hari itu: centangnya tetap.
        bukaAplikasi().use {
            bukaAdaBahan()
            aturan.waitUntil(5_000) { keadaan(sayur) == ToggleableState.On }
            aturan.onNode(bagian(R.string.bagian_dijual, 1)).assertIsDisplayed()
        }
    }

    @Test
    fun `pencarian nama menyaring bahan dan menyembunyikan kelompok kosong`() {
        val kata = sayur.nama.take(4)
        val cocok = pilihan.filter { it.nama.contains(kata, ignoreCase = true) }
        val kelompok = konteks.resources.getStringArray(R.array.kelompok_bahan)
        bukaAplikasi().use {
            bukaAdaBahan()
            aturan.onNode(hasSetTextAction()).performTextInput(kata.lowercase())
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().size == cocok.size }
            aturan.onNode(chip(sayur)).assertIsDisplayed()
            pilihan.filterNot { it in cocok }.forEach { aturan.onNode(chip(it)).assertDoesNotExist() }
            KelompokBahan.entries.filter { k -> cocok.none { tampilDi(it) == k } }.forEach {
                aturan.onNode(hasText(kelompok[it.ordinal]) and isHeading()).assertDoesNotExist()
            }
            // Dicentang dari hasil pencarian.
            aturan.onNode(chip(sayur)).performClick()
            aturan.waitUntil(5_000) { tersedia().diRumah == setOf(sayur.id) }

            aturan.onNode(hasSetTextAction()).performTextInput("zzz")
            aturan.onNodeWithText(teks(R.string.bahan_tidak_ditemukan, "${kata.lowercase()}zzz")).assertIsDisplayed()
            assertEquals(0, aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().size)
            aturan.onNodeWithContentDescription(teks(R.string.hapus_pencarian)).performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodesWithTag(TAG_PILIHAN_BAHAN).fetchSemanticsNodes().size == pilihan.size }
            assertEquals(1, aturan.onAllNodesWithText(sayur.nama).fetchSemanticsNodes().size)
        }
    }

    /** Bumbu segar ditampilkan di kelompok Lainnya (BA-2). */
    private fun tampilDi(b: Bahan): KelompokBahan = if (b.kelompok == KelompokBahan.BUMBU_SEGAR) KelompokBahan.LAINNYA else b.kelompok
}
