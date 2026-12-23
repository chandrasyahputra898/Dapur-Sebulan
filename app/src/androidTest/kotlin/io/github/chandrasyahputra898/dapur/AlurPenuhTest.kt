package io.github.chandrasyahputra898.dapur

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.chandrasyahputra898.dapur.data.SumberPengguna
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Alur penuh di HP atau emulator sungguhan (PRD 11): Pertanyaan Awal, Hari Ini, Detail Menu,
 * Masak ini, Daftar Belanja, centang, lalu Kirim. Layar diputar di tengah isian dan di Daftar
 * Belanja tanpa isian atau centang hilang (MT-10). Tidak memakai internet (MT-5).
 */
@RunWith(AndroidJUnit4::class)
class AlurPenuhTest {
    // StandardTestDispatcher: lanjutan sesudah withContext(Dispatchers.IO) kembali ke utas utama seperti
    // di HP. Aturan bawaan memakai UnconfinedTestDispatcher dan lanjutannya tetap di utas IO.
    @get:Rule
    val aturan = createEmptyComposeRule(StandardTestDispatcher())

    private val konteks: Context get() = ApplicationProvider.getApplicationContext()

    private fun teks(id: Int, vararg isian: Any): String = konteks.getString(id, *isian)

    private fun judul(id: Int): SemanticsMatcher = hasText(teks(id)) and isHeading()

    private fun tombol(isi: String): SemanticsMatcher = hasText(isi) and hasClickAction()

    private fun ComposeTestRule.tunggu(matcher: SemanticsMatcher) =
        waitUntil(15_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun centang(): List<ToggleableState> =
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes()
            // Baris yang sedang digambar ulang bisa belum membawa keadaan centang; dianggap belum ada.
            .mapNotNull { it.config.getOrNull(SemanticsProperties.ToggleableState) }

    private lateinit var layar: ActivityScenario<MainActivity>

    @Before
    fun mulaiBersih() {
        // Seperti baru dipasang: Pertanyaan Awal belum dijawab.
        konteks.deleteDatabase("pengguna.db")
        Intents.init()
        // Menu bagikan tidak benar-benar dibuka; intent-nya diperiksa.
        intending(hasAction(Intent.ACTION_CHOOSER)).respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
    }

    @After
    fun selesai() {
        Intents.release()
        if (::layar.isInitialized) layar.close()
    }

    /** Memutar layar lalu menunggu tampilan yang sama muncul lagi di aktivitas yang dibuat ulang. */
    private fun putar(orientasi: Int, tetapTampil: SemanticsMatcher) {
        layar.onActivity { it.requestedOrientation = orientasi }
        aturan.waitForIdle()
        aturan.tunggu(tetapTampil)
    }

    @Test
    fun alurPenuhDariPertanyaanAwalSampaiKirimDaftarBelanja() {
        layar = ActivityScenario.launch(MainActivity::class.java)

        // Pertanyaan Awal: uang diketik sendiri dan jumlah orang ditambah satu.
        aturan.tunggu(judul(R.string.judul_pertanyaan_awal))
        // Jumlah orang lebih dulu, sebelum papan ketik terbuka dan menutupi penghitungnya.
        aturan.onNodeWithContentDescription(teks(R.string.tambah_orang)).performScrollTo().performClick()
        val limaOrang = konteks.resources.getQuantityString(R.plurals.jumlah_orang, 5, 5)
        aturan.tunggu(hasContentDescription(limaOrang))
        aturan.onNode(hasSetTextAction()).performScrollTo().performTextInput("50000")

        // MT-10: isian tetap setelah layar diputar.
        putar(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, judul(R.string.judul_pertanyaan_awal))
        aturan.onNode(hasSetTextAction() and hasText("50", substring = true)).assertExists()
        aturan.onNodeWithContentDescription(limaOrang).assertExists()
        putar(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, judul(R.string.judul_pertanyaan_awal))

        aturan.onNode(tombol(teks(R.string.lihat_menu_hari_ini))).performClick()
        aturan.tunggu(judul(R.string.judul_hari_ini))
        aturan.waitUntil(15_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().isNotEmpty() }
        val pengaturan = runBlocking { SumberPengguna.buka(konteks).use { it.pengaturan() } }!!
        assertEquals(50_000 to 5, pengaturan.uangBelanja to pengaturan.anggota)

        // Kartu pertama, Detail Menu, lalu Masak ini membuka Daftar Belanja (HI-22).
        aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
        aturan.tunggu(judul(R.string.menu_pilihan_ibu))
        aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
        aturan.tunggu(judul(R.string.daftar_belanja))
        aturan.waitUntil(15_000) { centang().isNotEmpty() }

        // Centang satu bahan, putar layar: masih di Daftar Belanja dan centangnya tetap (DB-4, MT-10).
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR)[0].performClick()
        aturan.waitUntil(5_000) { centang().firstOrNull() == ToggleableState.On }
        putar(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, judul(R.string.daftar_belanja))
        aturan.waitUntil(15_000) { centang().firstOrNull() == ToggleableState.On }
        putar(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, judul(R.string.daftar_belanja))
        aturan.waitUntil(15_000) { centang().firstOrNull() == ToggleableState.On }

        // Kirim: menu bagikan Android dengan teks biasa, tidak dikunci ke WhatsApp (DB-5).
        aturan.onNode(tombol(teks(R.string.kirim_daftar_belanja))).performClick()
        aturan.waitForIdle()
        val pilihan = Intents.getIntents().single { it.action == Intent.ACTION_CHOOSER }
        @Suppress("DEPRECATION")
        val kirim = pilihan.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals(Intent.ACTION_SEND, kirim.action)
        assertEquals("text/plain", kirim.type)
        val isi = kirim.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        assertTrue(isi, isi.startsWith("Belanja hari ini (5 orang)\nMenu: "))
        assertTrue(isi, isi.contains("\nPerkiraan: Rp"))
        assertNull(kirim.`package`)
        aturan.onNode(judul(R.string.daftar_belanja)).assertIsDisplayed()
    }
}
