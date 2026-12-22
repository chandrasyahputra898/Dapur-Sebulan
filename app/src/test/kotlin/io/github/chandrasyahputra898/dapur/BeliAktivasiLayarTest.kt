package io.github.chandrasyahputra898.dapur

import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.work.Configuration
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.inti.masaKode
import io.github.chandrasyahputra898.dapur.inti.sidikKode
import io.github.chandrasyahputra898.dapur.tema.TemaDapur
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
import java.time.YearMonth

/**
 * Layar Beli dan aktivasi dengan gudang dan pengguna.db sungguhan: 53-Beli-Aktivasi, 54-Kode-Salah,
 * 55-Kode-Lewat, 56-Tanggal-HP-Salah, 57-Sudah-Aktif (BY-6, BY-14, PRD 3), dan alur penuh dari masa
 * gratis habis sampai kode diterima.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class BeliAktivasiLayarTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    private val kode = "KPRT-7MXQ-4WNE"
    private val daftar = listOf(masaKode(YearMonth.of(2027, 2), sidikKode(kode)))
    private val februari22 = LocalDate.of(2027, 2, 22)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    /** Membuka aplikasi pada [hari] dengan masa gratis yang dimulai [mulai]. */
    private fun buka(hari: LocalDate, mulai: LocalDate) {
        aturJam(hari.atTime(9, 0))
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(mulai, mulai)) }
        aturan.setContent { TemaDapur { AplikasiDapur(GudangAndroid(konteks, daftarKode = { daftar })) } }
    }

    private fun bukaTab(judul: Int) =
        aturan.onNode(hasText(teks(judul)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    /** Dari Pengaturan, baris Beli dan aktivasi dengan [keterangan]. */
    private fun bukaDariPengaturan(keterangan: String) {
        aturan.tungguTampil(hasText(teks(R.string.tab_pengaturan)))
        bukaTab(R.string.tab_pengaturan)
        aturan.onNode(tombol(teks(R.string.beli_dan_aktivasi)) and hasText(keterangan, substring = true)).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
    }

    private fun masukkan(teksKode: String) {
        aturan.onNode(hasSetTextAction()).performScrollTo().performTextInput(teksKode)
        aturan.onNode(tombol(teks(R.string.aktifkan))).performScrollTo().performClick()
    }

    private fun emailTerkirim(): Intent = shadowOf(konteks as Application).nextStartedActivity

    @Test
    fun `53 manfaat, tombol Beli, dan kolom kode, dibuka dari Pengaturan pada hari ke-4`() {
        buka(februari22, februari22.minusDays(3))
        bukaDariPengaturan(konteks.resources.getQuantityString(R.plurals.sisa_gratis, 18, 18))
        listOf(R.string.manfaat_tiga_pilihan, R.string.manfaat_semua_resep, R.string.manfaat_uang_kembali, R.string.harga_di_halaman_beli)
            .forEach { aturan.onNode(hasText(teks(it))).assertExists() }
        aturan.onNode(tombol(teks(R.string.beli_di_lynk))).assertExists()
        aturan.onNode(hasText(teks(R.string.tempel_kode))).assertExists()
        aturan.onNode(hasText(teks(R.string.boleh_tempel_pesan))).assertExists()
        aturan.periksaMt7("53-Beli-Aktivasi")
        aturan.onNode(tombol(teks(R.string.hubungi_bantuan))).assertDoesNotExist()
    }

    @Test
    fun `54 kode salah - pesannya tampil dan Hubungi bantuan membuka email`() {
        buka(februari22, februari22.minusDays(3))
        bukaDariPengaturan(konteks.resources.getQuantityString(R.plurals.sisa_gratis, 18, 18))
        masukkan("KPRT-7MXQ-4WN")
        aturan.tungguTampil(hasText(teks(R.string.kode_salah)))
        aturan.periksaMt7("54-Kode-Salah")
        aturan.onNode(tombol(teks(R.string.hubungi_bantuan))).performScrollTo().performClick()
        val email = emailTerkirim()
        assertEquals(Intent.ACTION_SENDTO, email.action)
        assertEquals("mailto:${InfoRilis.KONTAK_BANTUAN}", email.dataString)
    }

    @Test
    fun `55 kode lewat masa pada 1 April`() {
        val april = LocalDate.of(2027, 4, 1)
        buka(april, april)
        bukaDariPengaturan(konteks.resources.getQuantityString(R.plurals.sisa_gratis, 21, 21))
        masukkan(kode)
        aturan.tungguTampil(hasText(teks(R.string.kode_lewat)))
        aturan.periksaMt7("55-Kode-Lewat")
    }

    @Test
    fun `56 tanggal HP lebih awal dari masa kode`() {
        val januari = LocalDate.of(2027, 1, 20)
        buka(januari, januari)
        bukaDariPengaturan(konteks.resources.getQuantityString(R.plurals.sisa_gratis, 21, 21))
        masukkan(kode)
        aturan.tungguTampil(hasText(teks(R.string.kode_tanggal_hp)))
        aturan.periksaMt7("56-Tanggal-HP-Salah")
    }

    @Test
    fun `alur penuh - masa gratis habis, pesan ditempel, aktif, lalu semua terbuka`() {
        buka(februari22, februari22.minusDays(21))
        aturan.tungguTampil(judul(R.string.gratis_habis_judul))
        aturan.onNode(tombol(teks(R.string.sudah_punya_kode))).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
        masukkan("Terima kasih, Bu! Kodenya KPRT-7MXQ-4WNE, disimpan ya.")

        // 57-Sudah-Aktif
        aturan.tungguTampil(hasText(teks(R.string.sudah_aktif_judul)))
        aturan.onNode(hasText(teks(R.string.simpan_bukti_beli))).assertExists()
        aturan.periksaMt7("57-Sudah-Aktif")
        aturan.onNode(hasSetTextAction()).assertDoesNotExist()
        aturan.onNode(tombol(teks(R.string.minta_uang_kembali))).performScrollTo().performClick()
        val email = emailTerkirim()
        assertEquals("mailto:${InfoRilis.KONTAK_BANTUAN}", email.dataString)
        assertTrue(email.getStringExtra(Intent.EXTRA_SUBJECT)!!.startsWith(teks(R.string.minta_uang_kembali)))

        aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performScrollTo().performClick()
        aturan.tungguTampil(hasText(teks(R.string.judul_hari_ini)))
        aturan.onNode(judul(R.string.gratis_habis_judul)).assertDoesNotExist()
        bukaTab(R.string.tab_resep)
        aturan.tungguTampil(hasText(teks(R.string.cari_nama_masakan)))
        assertTrue(aturan.onAllNodes(hasText(teks(R.string.terkunci))).fetchSemanticsNodes().isEmpty())
        aturan.onNode(hasText(teks(R.string.sebagian_resep_terkunci))).assertDoesNotExist()
        bukaTab(R.string.tab_pengaturan)
        aturan.onNode(tombol(teks(R.string.beli_dan_aktivasi)) and hasText(teks(R.string.sudah_aktif), substring = true)).assertExists()
    }

    @Test
    fun `57 yang sudah aktif membuka Beli dan aktivasi langsung ke keadaan sudah aktif`() {
        pakaiPengguna { it.aktifkan(sidikKode(kode), februari22) }
        buka(februari22, februari22.minusDays(30))
        bukaDariPengaturan(teks(R.string.sudah_aktif))
        aturan.onNode(hasText(teks(R.string.sudah_aktif_judul))).assertExists()
        aturan.onNode(hasSetTextAction()).assertDoesNotExist()
    }
}
