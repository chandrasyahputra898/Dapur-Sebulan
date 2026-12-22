package io.github.chandrasyahputra898.dapur

import android.app.Application
import android.content.Intent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.tulisBulanTahun
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

/** PS-6, PS-7, dan T-PS-4 di layar (34-Harga-Lama, 60-Pengaturan). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HargaLamaLayarTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    /** Tanggal data harga di konten.db; tanggal uji dihitung darinya supaya tetap benar saat harga diperbarui. */
    private val tanggalHarga: LocalDate by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } }.tanggalHarga!! }
    private val aplikasi get() = konteks as Application
    private val teksHargaLama get() = konteks.getString(R.string.harga_terakhir_diperbarui, tulisBulanTahun(tanggalHarga))

    @Before
    fun siapkan() {
        sudahDijawab()
        // Sudah aktif, supaya menu tetap tampil walaupun tanggal uji melewati masa gratis.
        pakaiPengguna { it.aktifkan("a".repeat(64), tanggalHarga) }
    }

    @After
    fun pulihkan() = jamAsli()

    private fun bukaPada(hari: LocalDate, blok: () -> Unit) {
        aturJam(hari.atTime(9, 0))
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            blok()
        }
    }

    private fun adaHargaLama() = aturan.onAllNodes(hasText(teksHargaLama)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun `T-PS-4 baris harga lama belum tampil pada hari ke-90 dan tampil pada hari ke-91`() {
        bukaPada(tanggalHarga.plusDays(90)) { assertEquals(false, adaHargaLama()) }
        bukaPada(tanggalHarga.plusDays(91)) {
            assertTrue(adaHargaLama())
            aturan.periksaMt7("34-Harga-Lama")
        }
    }

    @Test
    fun `PS-7 baris harga lama yang ditutup muncul lagi setelah 30 hari`() {
        val tutupPada = tanggalHarga.plusDays(100)
        bukaPada(tutupPada) {
            aturan.onNode(hasContentDescription(teks(R.string.tutup)) and hasTestTag(TAG_HARGA_LAMA_TUTUP)).performClick()
            aturan.waitUntil(5_000) { !adaHargaLama() }
        }
        bukaPada(tutupPada) { assertEquals(false, adaHargaLama()) }
        bukaPada(tutupPada.plusDays(29)) { assertEquals(false, adaHargaLama()) }
        bukaPada(tutupPada.plusDays(30)) { assertTrue(adaHargaLama()) }
    }

    @Test
    fun `PS-7 Cek versi baru di baris harga lama membuka lynk_id`() {
        bukaPada(tanggalHarga.plusDays(91)) {
            aturan.onNode(tombol(teks(R.string.cek_versi_baru))).performClick()
            aturan.waitForIdle()
            val dibuka = shadowOf(aplikasi).nextStartedActivity
            assertEquals(Intent.ACTION_VIEW, dibuka.action)
            assertEquals(InfoRilis.TAUTAN_BELI, dibuka.dataString)
        }
    }

    @Test
    fun `PS-6 Pengaturan menampilkan versi dan tanggal harga, dan Cek versi baru membuka lynk_id`() {
        bukaPada(tanggalHarga.plusDays(10)) {
            aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()
            val keterangan = konteks.getString(R.string.versi_dan_harga, BuildConfig.VERSION_NAME, tulisBulanTahun(tanggalHarga))
            aturan.tungguTampil(hasText(keterangan))
            aturan.onNode(hasText(teks(R.string.cek_versi_baru), substring = true) and hasText(keterangan, substring = true)).performScrollTo().performClick()
            aturan.waitForIdle()
            val dibuka = shadowOf(aplikasi).nextStartedActivity
            assertEquals(Intent.ACTION_VIEW, dibuka.action)
            assertEquals(InfoRilis.TAUTAN_BELI, dibuka.dataString)
            aturan.periksaMt7("60-Pengaturan")
        }
    }
}
