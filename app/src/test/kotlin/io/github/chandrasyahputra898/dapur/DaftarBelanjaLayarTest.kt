package io.github.chandrasyahputra898.dapur

import android.app.Application
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.susunDaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.inti.teksKirim
import io.github.chandrasyahputra898.dapur.inti.urutanSeri
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime

/** 04-Daftar-Belanja dengan konten.db dan pengguna.db sungguhan: HI-22, DB-4, DB-5, T-DB-4, dan T-DB-6. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class DaftarBelanjaLayarTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val senin: LocalDateTime = LocalDateTime.of(2027, 2, 1, 9, 0)
    private val hari: LocalDate = senin.toLocalDate()

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    @Before
    fun siapkan() {
        aturJam(senin)
        sudahDijawab()
    }

    @After
    fun pulihkan() = jamAsli()

    private fun pilihanPertama(tanggal: LocalDate): Pilihan {
        val hasil = susunPilihan(
            tanggal, 40_000, 4, konten.konten, konten.harga, BahanTersedia(), TidakDoyan(), emptyList(), emptySet(),
            urutanSeri(tanggal, 0, konten.konten),
        )
        return (hasil as HasilPilihan.Lengkap).pilihan[0]
    }

    private fun daftar(p: Pilihan): DaftarBelanja =
        susunDaftarBelanja(listOfNotNull(p.lauk, p.sayur, p.pelengkap), 4, konten.konten, konten.harga, emptySet())

    private fun teksDiTag(tag: String): List<List<String>> =
        aturan.onAllNodesWithTag(tag).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].map { it.text } }

    private fun centangDiTag(): List<ToggleableState> =
        aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes()
            // Baris yang sedang digambar ulang bisa belum membawa keadaan centang; dianggap belum ada.
            .mapNotNull { it.config.getOrNull(SemanticsProperties.ToggleableState) }

    /** Kartu pertama, Masak ini, lalu Daftar Belanja terbuka (HI-22). */
    private fun masakKartuPertama() {
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_KARTU_MENU).fetchSemanticsNodes().size == 3 }
        aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
        aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
        aturan.onNode(tombol(teks(R.string.masak_ini))).performClick()
        aturan.tungguTampil(judul(R.string.daftar_belanja))
        aturan.waitUntil(10_000) { aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun maju(n: Int, total: Int): String =
        if (n == 0) konteks.resources.getQuantityString(R.plurals.bahan_perlu_dibeli, total, total)
        else konteks.resources.getQuantityString(R.plurals.sudah_dibeli_dari, total, n, total)

    private fun barisMaju(n: Int, total: Int): String = konteks.resources.getQuantityString(R.plurals.untuk_orang_maju, 4, 4, maju(n, total))

    @Test
    fun `04 Masak ini membuka Daftar Belanja yang urut per kelompok, dengan Cek di rumah, perkiraan, dan Kirim`() {
        val p = pilihanPertama(hari)
        val d = daftar(p)
        bukaAplikasi().use {
            masakKartuPertama()
            aturan.onNodeWithText(d.menu.joinToString(" + ")).assertIsDisplayed()
            aturan.onNodeWithText(barisMaju(0, d.barang.size)).assertIsDisplayed()
            assertEquals(d.barang.map { listOf(it.nama, it.takaran, tampilkanBiaya(it.biaya)) }, teksDiTag(TAG_BARIS_DAFTAR))
            val kelompok = konteks.resources.getStringArray(R.array.kelompok_bahan)
            d.barang.map { it.kelompok }.distinct().forEach { aturan.onNode(hasText(kelompok[it.ordinal]) and isHeading()).performScrollTo().assertIsDisplayed() }
            if (d.cekDiRumah.isNotEmpty()) {
                aturan.onNodeWithText("${teks(R.string.cek_di_rumah_label)} ${d.cekDiRumah.joinToString(", ")}").performScrollTo().assertIsDisplayed()
            }
            assertEquals(listOf(listOf(teks(R.string.perkiraan), tampilkanBiaya(d.biaya))), teksDiTag(TAG_PERKIRAAN))
            aturan.onNode(tombol(teks(R.string.kirim_daftar_belanja))).assertIsDisplayed()
            aturan.periksaMt7("Daftar Belanja")
            aturan.onNodeWithContentDescription(teks(R.string.kembali)).performClick()
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            aturan.onNodeWithText(maju(0, d.barang.size)).performScrollTo().assertIsDisplayed()
            aturan.onNode(tombol(teks(R.string.buka_daftar_belanja))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
        }
    }

    @Test
    fun `T-DB-6 centang bertahan saat aplikasi dibuka lagi hari itu, besoknya kosong`() {
        val p = pilihanPertama(hari)
        val d = daftar(p)
        val total = d.barang.size
        bukaAplikasi().use {
            masakKartuPertama()
            aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR)[0].performClick()
            aturan.waitUntil(5_000) { centangDiTag().firstOrNull() == ToggleableState.On }
            assertEquals(listOf(ToggleableState.On) + List(total - 1) { ToggleableState.Off }, centangDiTag())
            aturan.onNodeWithText(barisMaju(1, total)).assertIsDisplayed()
            // Disimpan di luar utas utama: tunggu sampai tercatat di pengguna.db.
            aturan.waitUntil(5_000) { pakaiPengguna { it.centangBelanja(hari, konten.konten) } == setOf(d.barang[0].bahan) }
        }
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            aturan.onNodeWithText(maju(1, total)).performScrollTo().assertIsDisplayed()
            aturan.onNode(tombol(teks(R.string.buka_daftar_belanja))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.waitUntil(5_000) { centangDiTag().firstOrNull() == ToggleableState.On }
            // Dicentang lagi untuk dilepas: kembali belum dibeli.
            aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR)[0].performClick()
            aturan.waitUntil(5_000) { centangDiTag().firstOrNull() == ToggleableState.Off }
            aturan.onAllNodesWithTag(TAG_BARIS_DAFTAR)[0].performClick()
            aturan.waitUntil(5_000) { centangDiTag().firstOrNull() == ToggleableState.On }
        }
        val selasa = hari.plusDays(1)
        aturJam(selasa.atTime(9, 0))
        bukaAplikasi().use {
            masakKartuPertama()
            assertTrue(centangDiTag().all { it == ToggleableState.Off })
        }
        assertEquals(emptySet<BahanId>(), pakaiPengguna { it.centangBelanja(selasa, konten.konten) })
    }

    @Test
    fun `T-DB-4 Kirim membuka menu bagikan berisi teks biasa tanpa mengunci ke WhatsApp`() {
        val d = daftar(pilihanPertama(hari))
        bukaAplikasi().use {
            masakKartuPertama()
            aturan.onNode(tombol(teks(R.string.kirim_daftar_belanja))).performClick()
            val dibuka = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
            assertEquals(Intent.ACTION_CHOOSER, dibuka.action)
            @Suppress("DEPRECATION")
            val kirim = dibuka.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
            assertEquals(Intent.ACTION_SEND, kirim.action)
            assertEquals("text/plain", kirim.type)
            assertEquals(d.teksKirim(), kirim.getStringExtra(Intent.EXTRA_TEXT))
            // Tidak dikunci ke satu aplikasi: ibu bebas memilih WhatsApp, WhatsApp Business, atau lainnya.
            assertNull(kirim.`package`)
            assertNull(kirim.component)
            // WhatsApp tidak terpasang di HP uji ini; aplikasi tetap berjalan di Daftar Belanja.
            aturan.onNode(judul(R.string.daftar_belanja)).assertIsDisplayed()
        }
    }
}
