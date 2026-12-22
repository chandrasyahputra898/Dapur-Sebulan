package io.github.chandrasyahputra898.dapur

import android.app.Application
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

/** BY-5, BY-6, dan T-BY-10: tombol Beli membuka lynk.id di browser, dan tanpa browser alamatnya bisa disalin. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class BeliLynkTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 22)
    private val aplikasi get() = konteks as Application

    @Before
    fun siapkan() {
        sudahDijawab()
        aturJam(hari.atTime(9, 0))
        // Masa gratis sudah habis: Hari Ini menampilkan penawaran dengan tombol Beli.
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(21), hari.minusDays(21))) }
    }

    @After
    fun pulihkan() {
        shadowOf(aplikasi).checkActivities(false)
        jamAsli()
    }

    @Test
    fun `BY-6 tautan beli ada di berkas pengaturan rilis dan menuju lynk_id lewat https`() {
        val alamat = android.net.Uri.parse(InfoRilis.TAUTAN_BELI)
        assertEquals("https", alamat.scheme)
        assertTrue(alamat.host == "lynk.id" || alamat.host!!.endsWith(".lynk.id"))
    }

    @Test
    fun `BY-5 tombol Beli membuka lynk_id di browser dan keterangan harga ada di dekatnya`() {
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            aturan.onNode(hasText(teks(R.string.harga_di_halaman_beli))).assertExists()
            aturan.onNode(tombol(teks(R.string.beli_di_lynk))).performClick()
            aturan.waitForIdle()
            val dibuka = shadowOf(aplikasi).nextStartedActivity
            assertEquals(Intent.ACTION_VIEW, dibuka.action)
            assertEquals(InfoRilis.TAUTAN_BELI, dibuka.dataString)
            assertTrue(dibuka.hasCategory(Intent.CATEGORY_BROWSABLE))
        }
    }

    @Test
    fun `BY-5 tombol Beli di layar Beli dan aktivasi juga membuka lynk_id`() {
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            aturan.onNode(tombol(teks(R.string.sudah_punya_kode))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
            aturan.onNode(tombol(teks(R.string.beli_di_lynk))).performClick()
            aturan.waitForIdle()
            assertEquals(InfoRilis.TAUTAN_BELI, shadowOf(aplikasi).nextStartedActivity.dataString)
        }
    }

    @Test
    fun `T-BY-10 tanpa browser alamatnya tampil, bisa disalin, dan aplikasi tidak berhenti`() {
        shadowOf(aplikasi).checkActivities(true)
        bukaAplikasi().use { layar ->
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            aturan.onNode(tombol(teks(R.string.beli_di_lynk))).performClick()
            aturan.tungguTampil(hasText(InfoRilis.TAUTAN_BELI))
            aturan.periksaMt7("tanpa browser")
            aturan.onNode(tombol(teks(R.string.salin_alamat))).performClick()
            aturan.tungguTampil(hasText(teks(R.string.alamat_disalin)))
            val papan = konteks.getSystemService(ClipboardManager::class.java)
            assertEquals(InfoRilis.TAUTAN_BELI, papan.primaryClip!!.getItemAt(0).text.toString())
            aturan.onNode(tombol(teks(R.string.tutup))).performClick()
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            layar.onActivity { assertFalse(it.isFinishing) }
        }
    }
}
