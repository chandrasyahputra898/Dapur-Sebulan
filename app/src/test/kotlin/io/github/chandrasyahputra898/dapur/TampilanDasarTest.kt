package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Kerangka aplikasi dengan konten.db sungguhan dari aset (PRD 3, MT-7). */
@RunWith(RobolectricTestRunner::class)
class TampilanDasarTest {
    @get:Rule
    val aturan = createAndroidComposeRule<MainActivity>()

    private fun teks(id: Int): String = aturan.activity.getString(id)

    private val tab = listOf(R.string.tab_hari_ini, R.string.tab_resep, R.string.tab_simpanan, R.string.tab_pengaturan)
    private val judul = listOf(R.string.judul_hari_ini, R.string.judul_resep, R.string.judul_simpanan, R.string.judul_pengaturan)

    private fun judulTampil(id: Int) = aturan.onNode(hasText(teks(id)) and isHeading())

    /** Tombol tab di navigasi bawah; judul layar Resep dan seterusnya memakai kata yang sama. */
    private fun tombolTab(id: Int) = aturan.onNode(hasText(teks(id)) and hasClickAction())

    private fun tungguHariIni() =
        aturan.waitUntil(10_000) { aturan.onAllNodes(hasText(teks(R.string.judul_hari_ini)) and isHeading()).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun `PRD 3 setelah pembuka, Hari Ini tampil dengan logo dan navigasi bawah empat tab`() {
        tungguHariIni()
        judulTampil(R.string.judul_hari_ini).assertIsDisplayed()
        aturan.onNodeWithContentDescription(teks(R.string.nama_aplikasi)).assertIsDisplayed()
        tab.forEach { tombolTab(it).assertIsDisplayed() }
        tombolTab(R.string.tab_hari_ini).assertIsSelected()
    }

    @Test
    fun `PRD 3 setiap tab membuka layarnya dan tombol kembali kembali ke Hari Ini`() {
        tungguHariIni()
        tab.zip(judul).drop(1).forEach { (t, j) ->
            tombolTab(t).performClick()
            judulTampil(j).assertIsDisplayed()
            tombolTab(t).assertIsSelected()
            aturan.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            judulTampil(R.string.judul_hari_ini).assertIsDisplayed()
        }
        // Di Hari Ini aplikasi tidak menahan tombol kembali, jadi Android menutup atau menyembunyikannya seperti biasa.
        aturan.activityRule.scenario.onActivity { assertFalse(it.onBackPressedDispatcher.hasEnabledCallbacks()) }
    }

    @Test
    fun `MT-7 teks minimal 16sp dan area sentuh minimal 48dp di setiap tab`() {
        tungguHariIni()
        tab.forEach { t ->
            tombolTab(t).performClick()
            aturan.waitForIdle()
            semuaTeks().forEach { (isi, ukuran) -> assertTrue("\"$isi\" ${ukuran}sp di tab ${teks(t)}", ukuran >= 16f) }
            val minimal = with(aturan.density) { 48f * density } - 0.5f
            aturan.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
                val b = node.touchBoundsInRoot
                assertTrue("area sentuh ${b.width}x${b.height}px di tab ${teks(t)}", b.width >= minimal && b.height >= minimal)
            }
        }
    }

    /** Ukuran setiap teks yang tampil, dari hasil tata letak teksnya. */
    private fun semuaTeks(): List<Pair<String, Float>> =
        aturan.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().map(::ukuranTeks)

    private fun ukuranTeks(node: SemanticsNode): Pair<String, Float> {
        val hasil = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(hasil)
        val tata = hasil.single()
        return tata.layoutInput.text.text to tata.layoutInput.style.fontSize.value
    }
}
