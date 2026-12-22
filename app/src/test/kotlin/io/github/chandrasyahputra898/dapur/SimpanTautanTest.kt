package io.github.chandrasyahputra898.dapur

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import io.github.chandrasyahputra898.dapur.data.Simpanan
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

/** Menyimpan tautan dari menu bagikan Android: 45-Simpan-Tautan dan 47-Simpanan-Ganda (SM-1 sampai SM-3). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class SimpanTautanTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 1)

    @Before
    fun siapkan() = aturJam(LocalDateTime.of(2027, 2, 1, 9, 0))

    @After
    fun pulihkan() = jamAsli()

    private fun tersimpan(): List<Triple<String, String, LocalDate>> =
        pakaiPengguna { it.simpanan() }.map { Triple(it.tautan, it.judul, it.dibuatPada) }

    private fun kolomJudul() = aturan.onNode(hasSetTextAction())

    private fun simpan() = aturan.onNode(tombol(teks(R.string.simpan))).performClick()

    @Test
    fun `SM-1 aplikasi muncul di menu bagikan untuk teks`() {
        val niat = Intent(Intent.ACTION_SEND).setType("text/plain").addCategory(Intent.CATEGORY_DEFAULT)
        val tujuan = konteks.packageManager.queryIntentActivities(niat, 0).map { it.activityInfo.name }
        assertTrue(tujuan.toString(), MainActivity::class.java.name in tujuan)
    }

    @Test
    fun `45 tautan dengan judul pengirim disimpan, lalu tab Simpanan terbuka`() {
        sudahDijawab()
        bukaDariBagikan("Enak banget https://www.youtube.com/watch?v=abc coba deh", judulPengirim = "Ayam ungkep bumbu kuning").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            aturan.onNodeWithText(teks(R.string.beri_judul)).assertIsDisplayed()
            assertEquals("Ayam ungkep bumbu kuning", kolomJudul().fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
            aturan.onNodeWithText("youtube.com").assertIsDisplayed()
            aturan.onNodeWithText(teks(R.string.hanya_tautan)).assertIsDisplayed()
            aturan.periksaMt7("Simpan resep ini")

            simpan()
            aturan.tungguTampil(hasText(teks(R.string.tersimpan_di_simpanan)))
            assertEquals(listOf(Triple("https://www.youtube.com/watch?v=abc", "Ayam ungkep bumbu kuning", hari)), tersimpan())
            aturan.onNode(hasText(teks(R.string.tab_simpanan)) and hasClickAction()).assertIsSelected()
            assertTrue(aturan.onAllNodes(judul(R.string.simpan_resep_ini)).fetchSemanticsNodes().isEmpty())
        }
    }

    @Test
    fun `SM-3 judul isian ibu dipakai, dan kalau dikosongkan pakai nama situs`() {
        sudahDijawab()
        bukaDariBagikan("https://contoh.id/sayur-asem").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            assertEquals("", kolomJudul().fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
            kolomJudul().performTextInput("  Sayur asem ibu  ")
            simpan()
            aturan.tungguTampil(hasText(teks(R.string.tersimpan_di_simpanan)))
        }
        bukaDariBagikan("Lihat https://m.contoh.id/tempe").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            kolomJudul().performTextClearance()
            simpan()
            aturan.waitUntil(5_000) { tersimpan().size == 2 }
        }
        assertEquals(
            listOf(
                Triple("https://m.contoh.id/tempe", "contoh.id", hari),
                Triple("https://contoh.id/sayur-asem", "Sayur asem ibu", hari),
            ),
            tersimpan(),
        )
    }

    @Test
    fun `T-SM-2 teks tanpa tautan memberi kabar dan tidak menyimpan apa pun`() {
        sudahDijawab()
        bukaDariBagikan("Enak banget, coba deh").use {
            aturan.tungguTampil(hasText(teks(R.string.tidak_ada_tautan)))
            assertTrue(aturan.onAllNodes(judul(R.string.simpan_resep_ini)).fetchSemanticsNodes().isEmpty())
            assertEquals(emptyList<Simpanan>(), pakaiPengguna { it.simpanan() })
        }
    }

    @Test
    fun `T-SM-3 tautan yang sama tersimpan satu, muncul Sudah ada di Simpanan`() {
        sudahDijawab()
        pakaiPengguna { it.simpanTautan("https://contoh.id/abc", "Sayur asem", hari.minusDays(3)) }
        bukaDariBagikan("Coba ini https://contoh.id/abc.", judulPengirim = "Judul lain").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            simpan()
            aturan.tungguTampil(hasText(teks(R.string.sudah_ada_di_simpanan)))
            assertEquals(listOf(Triple("https://contoh.id/abc", "Sayur asem", hari.minusDays(3))), tersimpan())
            aturan.onNode(hasText(teks(R.string.tab_simpanan)) and hasClickAction()).assertIsSelected()
        }
    }

    @Test
    fun `T-SM-4 dibagikan sebelum Pertanyaan Awal selesai, tautan tetap tersimpan`() {
        bukaDariBagikan("https://contoh.id/abc", judulPengirim = "Sayur asem").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            simpan()
            aturan.tungguTampil(hasText(teks(R.string.tersimpan_di_simpanan)))
            assertEquals(listOf(Triple("https://contoh.id/abc", "Sayur asem", hari)), tersimpan())
            // Pertanyaan Awal tetap menunggu dijawab.
            aturan.onNodeWithText(teks(R.string.tanya_uang_belanja)).assertIsDisplayed()
        }
    }

    @Test
    fun `menutup lembar tidak menyimpan apa pun`() {
        sudahDijawab()
        bukaDariBagikan("https://contoh.id/abc").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            aturan.onNode(androidx.compose.ui.test.hasContentDescription(teks(R.string.tutup)) and hasClickAction()).performClick()
            aturan.waitUntil(5_000) { aturan.onAllNodes(judul(R.string.simpan_resep_ini)).fetchSemanticsNodes().isEmpty() }
            assertEquals(emptyList<Simpanan>(), pakaiPengguna { it.simpanan() })
        }
    }
}
