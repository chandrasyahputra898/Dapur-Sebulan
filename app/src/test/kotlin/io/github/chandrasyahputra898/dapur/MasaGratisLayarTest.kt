package io.github.chandrasyahputra898.dapur

import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import kotlinx.coroutines.runBlocking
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

/** BY-3, T-BY-11, dan T-BY-12 di layar (50-Sisa-Gratis, 51-Gratis-Habis, 52-Resep-Terkunci). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class MasaGratisLayarTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 22)
    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }
    /** Masakan ke-[ke] dari [jenis] yang namanya tidak kembar, supaya barisnya bisa dicari dengan nama. */
    private fun masakan(jenis: JenisMasakan, ke: Int = 0): Masakan = konten.konten.masakan
        .filter { m -> m.jenis == jenis && konten.konten.masakan.count { it.nama == m.nama } == 1 }[ke]

    @Before
    fun siapkan() {
        sudahDijawab()
        aturJam(hari.atTime(9, 0))
    }

    @After
    fun pulihkan() = jamAsli()

    private fun mulaiGratis(mulai: LocalDate) = pakaiPengguna { it.simpanMasaGratis(MasaGratis(mulai, mulai)) }

    private fun sisa(hariSisa: Int) = konteks.resources.getQuantityString(R.plurals.sisa_gratis, hariSisa, hariSisa)

    private fun bukaTab(judul: Int) =
        aturan.onNode(hasText(teks(judul)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    private fun tidakAda(matcher: SemanticsMatcher) = assertTrue(aturan.onAllNodes(matcher).fetchSemanticsNodes().isEmpty())

    @Test
    fun `T-BY-11 hari ke-19 baris Sisa gratis 3 hari tampil di atas kartu dan Lihat membuka Beli`() {
        mulaiGratis(hari.minusDays(18))
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            aturan.onNode(hasText(sisa(3))).assertExists()
            aturan.periksaMt7("50-Sisa-Gratis")
            aturan.onNode(tombol(teks(R.string.lihat))).performClick()
            aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
        }
    }

    @Test
    fun `T-BY-11 hari ke-18 belum ada baris Sisa gratis`() {
        mulaiGratis(hari.minusDays(17))
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            tidakAda(hasText("Sisa gratis", substring = true))
        }
    }

    @Test
    fun `T-BY-12 masa gratis habis, Hari Ini menampilkan penawaran dan daftar belanja terakhir tetap terbuka`() {
        val lauk = masakan(JenisMasakan.LAUK)
        val sayur = masakan(JenisMasakan.SAYUR)
        mulaiGratis(hari.minusDays(21))
        pakaiPengguna { it.catatMasak(MenuDimasak(hari.minusDays(2), lauk.id, sayur.id, null)) }
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            tidakAda(hasTestTag(TAG_KARTU_MENU))
            aturan.onNode(hasText(InfoRilis.HARGA)).assertExists()
            aturan.onNode(hasText(teks(R.string.harga_di_halaman_beli))).assertExists()
            aturan.onNode(tombol(teks(R.string.beli_di_lynk))).assertExists()
            aturan.periksaMt7("51-Gratis-Habis")
            aturan.onNode(tombol(teks(R.string.belanja_terakhir))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.tungguTampil(hasText(lauk.nama, substring = true))
        }
    }

    @Test
    fun `T-BY-12 Saya sudah punya kode membuka Beli, dan tanpa riwayat tidak ada daftar belanja terakhir`() {
        mulaiGratis(hari.minusDays(30))
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            tidakAda(hasText(teks(R.string.belanja_terakhir)))
            aturan.onNode(tombol(teks(R.string.sudah_punya_kode))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
            aturan.periksaMt7("53-Beli-Aktivasi")
        }
    }

    @Test
    fun `T-BY-12 resep yang pernah dibuka terbuka, resep lain terkunci dan membuka Beli`() {
        val dibuka = masakan(JenisMasakan.LAUK, 0)
        val lain = masakan(JenisMasakan.LAUK, 1)
        mulaiGratis(hari.minusDays(21))
        pakaiPengguna { it.catatResepDibuka(dibuka.id) }
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            bukaTab(R.string.tab_resep)
            aturan.tungguTampil(hasText(teks(R.string.sebagian_resep_terkunci)))
            aturan.periksaMt7("52-Resep-Terkunci")
            // Isi baris digabung ke barisnya karena barisnya bisa diketuk.
            val baris = { m: Masakan -> hasTestTag(TAG_BARIS_RESEP) and hasText(m.nama) }
            aturan.onNode(baris(dibuka)).assert(hasText(teks(R.string.terkunci)).not())
            aturan.onNode(baris(lain)).assert(hasText(teks(R.string.terkunci)))
            aturan.onNode(baris(dibuka)).performScrollTo().performClick()
            aturan.tungguTampil(hasText(dibuka.nama) and isHeading())
            aturan.onNode(hasContentDescription(teks(R.string.kembali))).performClick()
            aturan.tungguTampil(hasText(teks(R.string.sebagian_resep_terkunci)))
            aturan.onNode(baris(lain)).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.beli_dan_aktivasi))
        }
    }

    @Test
    fun `T-BY-12 Simpanan tetap bisa ditambah dan dibuka setelah masa gratis habis`() {
        mulaiGratis(hari.minusDays(21))
        bukaDariBagikan("Coba ini https://contoh.id/habis-gratis").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            aturan.onNode(tombol(teks(R.string.simpan))).performClick()
            aturan.tungguTampil(hasTestTag(TAG_BARIS_SIMPANAN))
            assertEquals(listOf("https://contoh.id/habis-gratis"), pakaiPengguna { it.simpanan() }.map { it.tautan })
        }
    }

    @Test
    fun `sudah aktif setelah masa gratis habis, tiga pilihan tampil dan tidak ada resep terkunci`() {
        mulaiGratis(hari.minusDays(40))
        SQLiteDatabase.openDatabase(konteks.getDatabasePath("pengguna.db").path, null, SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("INSERT INTO aktivasi VALUES (1, 'sidik-uji', '${hari.minusDays(30)}')")
        }
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            tidakAda(hasText("Sisa gratis", substring = true))
            bukaTab(R.string.tab_resep)
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            tidakAda(hasText(teks(R.string.sebagian_resep_terkunci)))
            tidakAda(hasText(teks(R.string.terkunci)))
        }
    }
}
