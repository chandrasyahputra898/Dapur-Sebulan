package io.github.chandrasyahputra898.dapur

import android.util.Log
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalTime

/** T-PG-2: jadwal pengingat yang hilang dibuat lagi saat aplikasi dibuka. */
@RunWith(RobolectricTestRunner::class)
class PengingatAplikasiTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
    }

    private fun jadwal(): List<WorkInfo> =
        WorkManager.getInstance(konteks).getWorkInfosForUniqueWork("pengingat_sore").get().filter { it.state == WorkInfo.State.ENQUEUED }

    @Test
    fun `pengingat aktif tanpa jadwal, membuka aplikasi membuat jadwalnya`() {
        pakaiPengguna { it.simpanPengaturan(Pengaturan(40_000, 4, pengingatAktif = true, jamPengingat = LocalTime.of(15, 0))) }
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { jadwal().size == 1 }
        }
    }

    @Test
    fun `pengingat mati, membuka aplikasi tidak membuat jadwal`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.waitUntil(10_000) { aturan.onAllNodes(androidx.compose.ui.test.hasTestTag(TAG_KARTU_MENU)).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(emptyList<WorkInfo>(), jadwal())
        }
    }
}
