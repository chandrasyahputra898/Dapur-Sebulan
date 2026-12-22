package io.github.chandrasyahputra898.dapur

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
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

/** PG-1, PG-2, T-PG-3: tawaran pengingat di Hari Ini (16) dan sakelar di Pengaturan (60, 61). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class TawaranPengingatTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val mulai = LocalDate.of(2027, 2, 1)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(mulai, mulai)) }
    }

    @After
    fun pulihkan() = jamAsli()

    private fun hariKe(n: Long) = aturJam(mulai.plusDays(n - 1).atTime(9, 0))

    private val tawaran get() = teks(R.string.tawaran_pengingat)

    private fun pengaturan(): Pengaturan = pakaiPengguna { it.pengaturan()!! }

    private fun jadwal(): List<WorkInfo> =
        WorkManager.getInstance(konteks).getWorkInfosForUniqueWork("pengingat_sore").get().filter { !it.state.isFinished }

    private fun izinkan() = shadowOf(konteks as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    private fun tungguKartu() = aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))

    private fun bukaTabPengaturan() {
        aturan.onNode(hasText(teks(R.string.tab_pengaturan)) and hasClickAction()).performClick()
        aturan.tungguTampil(hasText(teks(R.string.ingatkan_tiap_sore)))
    }

    @Test
    fun `PG-1 tawaran muncul pada hari kedua, tidak pada hari pertama dan ketiga`() {
        for (n in listOf(1L, 3L)) {
            hariKe(n)
            bukaAplikasi().use {
                tungguKartu()
                aturan.onNodeWithText(tawaran).assertDoesNotExist()
            }
        }
        hariKe(2)
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(tawaran))
            aturan.periksaMt7("16-Tawaran-Pengingat")
        }
    }

    @Test
    fun `PG-1 Tutup menyembunyikan tawaran dan tidak muncul lagi`() {
        hariKe(2)
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(tawaran))
            aturan.onNode(hasContentDescription(teks(R.string.tutup)) and hasAnyAncestor(hasTestTag(TAG_TAWARAN_PENGINGAT))).performClick()
            aturan.waitUntil(10_000) { pengaturan().tawaranPengingatSelesai }
            aturan.onNodeWithText(tawaran).assertDoesNotExist()
        }
        assertFalse(pengaturan().pengingatAktif)
        bukaAplikasi().use {
            tungguKartu()
            aturan.onNodeWithText(tawaran).assertDoesNotExist()
        }
    }

    @Test
    fun `PG-2 Mau dengan izin menyalakan pengingat dan menjadwalkannya`() {
        izinkan()
        hariKe(2)
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(tawaran))
            aturan.onNode(tombol(teks(R.string.mau))).performClick()
            aturan.waitUntil(10_000) { pengaturan().pengingatAktif }
            aturan.tungguTampil(hasText(teks(R.string.pengingat_menyala)))
            aturan.onNodeWithText(tawaran).assertDoesNotExist()
        }
        assertTrue(pengaturan().tawaranPengingatSelesai)
        assertEquals(1, jadwal().size)
    }

    @Test
    fun `T-PG-3 izin ditolak, pengingat tetap mati, ada petunjuk, dan aplikasi berjalan normal`() {
        hariKe(2)
        bukaAplikasi().use { layar ->
            aturan.tungguTampil(hasText(tawaran))
            aturan.onNode(tombol(teks(R.string.mau))).performClick()
            aturan.waitForIdle()
            layar.onActivity { a ->
                val minta = shadowOf(a).lastRequestedPermission
                assertEquals(listOf(Manifest.permission.POST_NOTIFICATIONS), minta.requestedPermissions.toList())
                // Robolectric tidak punya jendela izin; jawaban "Tolak" dikirim lewat jalur yang sama dengan Android.
                @Suppress("DEPRECATION")
                a.onRequestPermissionsResult(minta.requestCode, minta.requestedPermissions, intArrayOf(PackageManager.PERMISSION_DENIED))
            }
            aturan.tungguTampil(hasText(teks(R.string.izin_ditolak_kabar)))
            aturan.waitUntil(10_000) { pengaturan().tawaranPengingatSelesai }
            assertFalse(pengaturan().pengingatAktif)
            assertEquals(emptyList<WorkInfo>(), jadwal())
            aturan.onNodeWithText(tawaran).assertDoesNotExist()
            tungguKartu()

            bukaTabPengaturan()
            aturan.onNode(isToggleable()).assertIsOff()
            aturan.tungguTampil(hasText(teks(R.string.izin_notifikasi_belum)))
            aturan.periksaMt7("61-Izin-Ditolak")
            // Kabar dari Hari Ini menutupi bagian bawah layar sampai hilang sendiri.
            aturan.waitUntil(15_000) { aturan.onAllNodes(hasText(teks(R.string.izin_ditolak_kabar))).fetchSemanticsNodes().isEmpty() }
            // Permintaan izin tadi juga tercatat sebagai activity yang dibuka; yang diperiksa hanya tombol ini.
            shadowOf(konteks as Application).clearNextStartedActivities()
            aturan.onNode(tombol(teks(R.string.buka_pengaturan_hp))).performScrollTo().performClick()
            val buka = shadowOf(konteks as Application).nextStartedActivity
            assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, buka.action)
            assertEquals(konteks.packageName, buka.getStringExtra(Settings.EXTRA_APP_PACKAGE))
        }
    }

    @Test
    fun `PG-2 Mau diketuk dua kali hanya meminta izin sekali`() {
        hariKe(2)
        bukaAplikasi().use { layar ->
            aturan.tungguTampil(hasText(tawaran))
            aturan.onNode(tombol(teks(R.string.mau))).performClick()
            aturan.waitForIdle()
            var pertama: Any? = null
            layar.onActivity { pertama = shadowOf(it).lastRequestedPermission }
            aturan.onNode(tombol(teks(R.string.mau))).performClick()
            aturan.waitForIdle()
            layar.onActivity { assertTrue("izin diminta lagi saat jendelanya masih terbuka", shadowOf(it).lastRequestedPermission === pertama) }
        }
    }

    @Test
    fun `PG-1 pengingat bisa dinyalakan dan dimatikan di Pengaturan`() {
        izinkan()
        hariKe(1)
        bukaAplikasi().use {
            tungguKartu()
            bukaTabPengaturan()
            // Sakelar baru bisa diketuk setelah pengaturan selesai dimuat.
            aturan.tungguTampil(isToggleable() and isEnabled())
            aturan.onNode(isToggleable()).assertIsOff().performScrollTo().performClick()
            aturan.waitUntil(10_000) { pengaturan().pengingatAktif }
            aturan.onNode(isToggleable()).assertIsOn()
            aturan.tungguTampil(hasText(teks(R.string.pengingat_setiap_hari, "15.00")))
            aturan.onNodeWithText(teks(R.string.izin_notifikasi_belum)).assertDoesNotExist()
            assertEquals(1, jadwal().size)

            aturan.onNode(isToggleable()).performScrollTo().performClick()
            aturan.waitUntil(10_000) { !pengaturan().pengingatAktif }
            aturan.onNode(isToggleable()).assertIsOff()
            aturan.waitUntil(10_000) { jadwal().isEmpty() }
        }
    }
}
