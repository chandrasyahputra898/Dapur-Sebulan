package io.github.chandrasyahputra898.dapur

import android.util.Log
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

/** Hapus semua data saya (62-Hapus-Data): data ibu hilang, aktivasi dan masa gratis tetap (AT-2). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HapusDataTest {
    @get:Rule
    val aturan = aturanCompose()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 10)

    // Hari ke-10 masa gratis.
    private val gratis = MasaGratis(hari.minusDays(9), hari)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        pakaiPengguna {
            it.simpanPengaturan(Pengaturan(30_000, 5, pengingatAktif = true, jamPengingat = LocalTime.of(16, 0)))
            it.simpanMasaGratis(gratis)
            it.simpanTautan("https://contoh.id/sayur-asem", "Sayur asem", hari)
        }
        aturJam(hari.atTime(9, 0))
    }

    @After
    fun pulihkan() = jamAsli()

    private fun jadwal(): List<WorkInfo> =
        WorkManager.getInstance(konteks).getWorkInfosForUniqueWork("pengingat_sore").get().filter { !it.state.isFinished }

    private fun bukaLembarHapus() {
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
        aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)))
        // Bagian pengingat dimuat belakangan dan menambah baris di atas tombol hapus. Kalau tombolnya
        // digulir sebelum itu, tombolnya terdorong keluar layar dan ketukannya meleset.
        aturan.tungguTampil(hasText(teks(R.string.jam_pengingat)))
        aturan.onNode(tombol(teks(R.string.hapus_semua_data_saya))).performScrollTo().performClick()
        aturan.tungguTampil(judul(R.string.hapus_semua_data_judul))
    }

    private fun lembarTampil(): Boolean = aturan.onAllNodes(judul(R.string.hapus_semua_data_judul)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun `T-AT-2 hapus pada hari ke-10 kembali ke Pertanyaan Awal dan sisa masa gratis tetap`() {
        bukaAplikasi().use {
            bukaLembarHapus()
            assertTrue("pengingat terjadwal sebelum dihapus", jadwal().isNotEmpty())
            aturan.tungguTampil(hasText(teks(R.string.hapus_data_hilang)))
            aturan.tungguTampil(hasText(teks(R.string.hapus_data_tetap)))
            aturan.periksaMt7("62-Hapus-Data")
            aturan.onNode(tombol(teks(R.string.ya_hapus_semua))).performClick()

            aturan.tungguTampil(judul(R.string.judul_pertanyaan_awal))
            assertNull(pakaiPengguna { it.pengaturan() })
            assertTrue(pakaiPengguna { it.simpanan() }.isEmpty())
            assertEquals(gratis, pakaiPengguna { it.masaGratis() })
            // Pengingat ikut berhenti: tidak ada lagi yang perlu diingatkan sebelum Pertanyaan Awal dijawab.
            assertTrue(jadwal().isEmpty())

            // Setelah dijawab lagi, Hari Ini tampil dan masa gratis tidak mulai dari awal.
            aturan.onNode(tombol(tulisRupiah(40_000)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).performClick()
            aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performClick()
            aturan.tungguTampil(judul(R.string.judul_hari_ini))
            assertEquals(gratis.tanggalMulai, pakaiPengguna { it.masaGratis() }!!.tanggalMulai)
        }
    }

    @Test
    fun `AT-2 Tidak jadi menutup lembar tanpa menghapus apa pun`() {
        bukaAplikasi().use {
            bukaLembarHapus()
            aturan.onNode(tombol(teks(R.string.tidak_jadi))).performClick()
            aturan.waitUntil(5_000) { !lembarTampil() }
            aturan.onNode(tombol(teks(R.string.hapus_semua_data_saya))).assertExists()
            assertNotNull(pakaiPengguna { it.pengaturan() })
            assertEquals(1, pakaiPengguna { it.simpanan() }.size)
        }
    }

    @Test
    fun `AT-2 lembar hapus bisa ditutup dengan tombol Tutup`() {
        bukaAplikasi().use {
            bukaLembarHapus()
            aturan.onNode(hasContentDescription(teks(R.string.tutup)) and hasClickAction()).performClick()
            aturan.waitUntil(5_000) { !lembarTampil() }
            assertNotNull(pakaiPengguna { it.pengaturan() })
        }
    }
}
