package io.github.chandrasyahputra898.dapur

import android.Manifest
import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

/** Layar Pengaturan (60-Pengaturan): setiap isian bisa diubah kapan saja (AT-1, AT-2, HI-19). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class PengaturanTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 10)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(5), hari)) }
        aturJam(hari.atTime(9, 0))
    }

    @After
    fun pulihkan() = jamAsli()

    private fun pengaturan(): Pengaturan = pakaiPengguna { it.pengaturan()!! }

    private fun jadwal(): List<WorkInfo> =
        WorkManager.getInstance(konteks).getWorkInfosForUniqueWork("pengingat_sore").get().filter { !it.state.isFinished }

    private fun bukaTab(judul: Int) {
        aturan.onNode(hasText(teks(judul)) and hasClickAction()).performClick()
    }

    private fun bukaPengaturan() {
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        bukaTab(R.string.tab_pengaturan)
        aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)))
    }

    /** Tulisan pada kartu menu Hari Ini, untuk melihat pilihan disusun ulang. */
    private fun isiKartu(): List<String> =
        aturan.onAllNodes(hasTestTag(TAG_KARTU_MENU), useUnmergedTree = true).fetchSemanticsNodes().map { tulisanDi(it).joinToString(" ") }

    private fun tulisanDi(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.flatMap(::tulisanDi)

    private fun barisJudul(id: Int) = hasText(teks(id)) and hasClickAction()

    @Test
    fun `60 Pengaturan menampilkan semua bagian dan isinya`() {
        bukaAplikasi().use {
            bukaPengaturan()
            listOf(R.string.keluarga_dan_belanja, R.string.judul_pengingat, R.string.bagian_aplikasi).forEach { id ->
                aturan.onNode(hasText(teks(id)) and isHeading()).performScrollTo()
            }
            aturan.onNode(hasText("Rp40.000")).assertExists()
            aturan.onNode(hasText(teks(R.string.masak_untuk))).assertExists()
            aturan.onNode(hasContentDescription(konteks.resources.getQuantityString(R.plurals.jumlah_orang, 4, 4))).assertExists()
            aturan.onNode(barisJudul(R.string.selera_keluarga)).assertExists()
            aturan.onNode(barisJudul(R.string.harga_bahan)).assertExists()
            aturan.onNode(hasText(teks(R.string.versi_aplikasi), substring = true)).performScrollTo()
            aturan.onNode(hasText(BuildConfig.VERSION_NAME, substring = true)).assertExists()
            aturan.onNode(barisJudul(R.string.hubungi_bantuan)).performScrollTo()
            aturan.onNode(barisJudul(R.string.kebijakan_privasi)).performScrollTo()
            aturan.periksaMt7("60-Pengaturan")
        }
    }

    @Test
    fun `HI-19 uang belanja diubah di Pengaturan, Hari Ini langsung memakai uang baru`() {
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(barisJudul(R.string.uang_belanja_sehari)).performClick()
            aturan.tungguTampil(hasSetTextAction())
            aturan.onNode(hasSetTextAction()).performTextReplacement("25000")
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()
            aturan.tungguTampil(hasText("Rp25.000"))
            aturan.waitUntil(10_000) { pengaturan().uangBelanja == 25_000 }
            bukaTab(R.string.tab_hari_ini)
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            aturan.onNodeWithText("Rp25.000").assertExists()
        }
    }

    @Test
    fun `HI-19 anggota diubah di Pengaturan, pilihan Hari Ini langsung disusun ulang`() {
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            val sebelum = isiKartu()
            bukaPengaturan()
            aturan.onNode(hasContentDescription(teks(R.string.tambah_orang)) and hasClickAction()).performClick()
            aturan.onNode(hasContentDescription(konteks.resources.getQuantityString(R.plurals.jumlah_orang, 5, 5))).assertExists()
            aturan.waitUntil(10_000) { pengaturan().anggota == 5 }
            bukaTab(R.string.tab_hari_ini)
            aturan.tungguTampil(hasText(konteks.resources.getQuantityString(R.plurals.uang_belanja_orang, 5, 5)))
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            assertTrue("kartu Hari Ini terbaca", sebelum.all { it.contains("Rp") })
            assertNotEquals("kisaran biaya dihitung ulang untuk 5 orang", sebelum, isiKartu())
        }
    }

    @Test
    fun `AT-1 jam pengingat bisa diubah dan jadwalnya ikut berubah`() {
        shadowOf(konteks as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        pakaiPengguna { it.simpanPengaturan(it.pengaturan()!!.copy(pengingatAktif = true)) }
        bukaAplikasi().use {
            bukaPengaturan()
            // Baris jam muncul setelah pengaturan pengingat selesai dimuat.
            aturan.tungguTampil(barisJudul(R.string.jam_pengingat))
            aturan.onNode(barisJudul(R.string.jam_pengingat)).performScrollTo().performClick()
            aturan.tungguTampil(isSelectable() and hasText("17.00"))
            aturan.periksaMt7("Jam pengingat")
            aturan.onNode(isSelectable() and hasText("17.00")).performClick()
            aturan.waitUntil(10_000) { pengaturan().jamPengingat == LocalTime.of(17, 0) }
            aturan.tungguTampil(hasText(teks(R.string.pengingat_setiap_hari, "17.00")))
            assertEquals(1, jadwal().size)
        }
    }

    @Test
    fun `AT-1 jam pengingat tidak tampil selama pengingat mati`() {
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.ingatkan_tiap_sore))).performScrollTo()
            aturan.onNodeWithText(teks(R.string.jam_pengingat)).assertDoesNotExist()
        }
    }

    @Test
    fun `AT-2 Hubungi bantuan membuka email ke kontak bantuan`() {
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(barisJudul(R.string.hubungi_bantuan)).performScrollTo().performClick()
            val buka = shadowOf(konteks as Application).nextStartedActivity
            assertEquals(Intent.ACTION_SENDTO, buka.action)
            assertEquals("mailto:${InfoRilis.KONTAK_BANTUAN}", buka.dataString)
            assertTrue(buka.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty().contains(BuildConfig.VERSION_NAME))
        }
    }

    @Test
    fun `AT-2 tanpa aplikasi email, alamat bantuan ditampilkan dan aplikasi tidak berhenti`() {
        shadowOf(konteks as Application).checkActivities(true)
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(barisJudul(R.string.hubungi_bantuan)).performScrollTo().performClick()
            aturan.tungguTampil(hasText(teks(R.string.tidak_ada_aplikasi_email, InfoRilis.KONTAK_BANTUAN)))
        }
    }

    @Test
    fun `AT-2 Kebijakan privasi terbuka di aplikasi dan Kembali ke Pengaturan`() {
        bukaAplikasi().use { layar ->
            bukaPengaturan()
            aturan.onNode(barisJudul(R.string.kebijakan_privasi)).performScrollTo().performClick()
            aturan.tungguTampil(hasText(teks(R.string.kebijakan_privasi)) and isHeading())
            aturan.onNode(hasText(teks(R.string.privasi_tanpa_internet))).assertExists()
            aturan.periksaMt7("Kebijakan privasi")
            aturan.onNode(hasContentDescription(teks(R.string.kembali)) and hasClickAction()).performClick()
            aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)))
            aturan.onNode(barisJudul(R.string.kebijakan_privasi)).performScrollTo().performClick()
            aturan.tungguTampil(hasText(teks(R.string.kebijakan_privasi)) and isHeading())
            layar.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            aturan.tungguTampil(hasText(teks(R.string.uang_belanja_sehari)))
        }
    }
}
