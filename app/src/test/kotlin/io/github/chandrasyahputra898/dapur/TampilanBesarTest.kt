package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** MT-6: huruf 200% di layar selebar 320dp, tidak ada tulisan terpotong di semua layar. */
// Grafik asli Robolectric: lebar huruf diukur dengan font sungguhan, jadi teks yang terpotong terdeteksi.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h640dp", fontScale = 2.0f)
class TampilanBesarTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 22)

    @Before
    fun siapkan() = aturJam(hari.atTime(9, 0))

    @After
    fun pulihkan() = jamAsli()

    private fun bukaTab(judul: Int) =
        aturan.onNode(hasText(teks(judul)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    /** Tombol yang mungkin di dalam daftar bergulir, atau menempel di bawah layar. */
    private fun klik(id: Int) {
        val node = aturan.onNode(tombol(teks(id)))
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    @Test
    fun `MT-6 Pertanyaan Awal`() {
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(teks(R.string.lihat_menu_hari_ini)))
            aturan.periksaTidakTerpotong("Pertanyaan Awal")
        }
    }

    @Test
    fun `MT-6 Hari Ini, Detail Menu, Daftar Belanja, dan Menu Sudah Dipilih`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            aturan.periksaTidakTerpotong("Hari Ini")
            aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
            aturan.periksaTidakTerpotong("Detail Menu")
            klik(R.string.masak_ini)
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.periksaTidakTerpotong("Daftar Belanja")
            aturan.onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(teks(R.string.kembali)))).performClick()
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            aturan.periksaTidakTerpotong("Menu Sudah Dipilih")
        }
    }

    @Test
    fun `MT-6 Ada Bahan Apa dan Ubah uang`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            klik(R.string.ada_bahan_apa)
            aturan.waitForIdle()
            aturan.periksaTidakTerpotong("Ada Bahan Apa")
        }
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            klik(R.string.ubah)
            aturan.waitForIdle()
            aturan.periksaTidakTerpotong("Ubah uang")
        }
    }

    @Test
    fun `MT-6 Resep, Detail Resep, dan Simpanan`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            bukaTab(R.string.tab_resep)
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            aturan.periksaTidakTerpotong("Resep")
            aturan.onAllNodes(hasTestTag(TAG_BARIS_RESEP) and hasClickAction())[0].performClick()
            aturan.waitForIdle()
            aturan.periksaTidakTerpotong("Detail Resep")
            aturan.onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(teks(R.string.kembali)))).performClick()
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            bukaTab(R.string.tab_simpanan)
            aturan.tungguTampil(judul(R.string.judul_simpanan))
            aturan.periksaTidakTerpotong("Simpanan")
        }
    }

    @Test
    fun `MT-6 Pengaturan, Selera Keluarga, Harga Bahan, dan Beli dan aktivasi`() {
        sudahDijawab()
        listOf(R.string.selera_keluarga, R.string.harga_bahan, R.string.beli_dan_aktivasi).forEach { baris ->
            bukaAplikasi().use {
                aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
                bukaTab(R.string.tab_pengaturan)
                aturan.tungguTampil(judul(R.string.judul_pengaturan))
                aturan.periksaTidakTerpotong("Pengaturan")
                aturan.onNode(hasText(teks(baris)) and hasClickAction()).performScrollTo().performClick()
                aturan.waitForIdle()
                aturan.periksaTidakTerpotong(teks(baris))
            }
        }
    }

    private fun bukaPengaturan() {
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        bukaTab(R.string.tab_pengaturan)
        aturan.tungguTampil(judul(R.string.judul_pengaturan))
    }

    @Test
    fun `MT-6 Hapus semua data, Kebijakan privasi, dan kode salah`() {
        sudahDijawab()
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.hapus_semua_data_saya)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.hapus_semua_data_judul))
            aturan.periksaTidakTerpotong("Hapus semua data")
        }
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.kebijakan_privasi)) and hasClickAction()).performScrollTo().performClick()
            aturan.waitForIdle()
            aturan.periksaTidakTerpotong("Kebijakan privasi")
        }
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.beli_dan_aktivasi)) and hasClickAction()).performScrollTo().performClick()
            aturan.onNode(hasSetTextAction()).performScrollTo().performTextInput("AAAA-BBBB-CCCC")
            klik(R.string.aktifkan)
            aturan.tungguTampil(hasText(teks(R.string.kode_salah)))
            aturan.periksaTidakTerpotong("Kode salah")
        }
    }

    @Test
    fun `MT-6 baris harga lama`() {
        sudahDijawab()
        pakaiPengguna { it.aktifkan("a".repeat(64), hari) }
        aturJam(hari.plusYears(1).atTime(9, 0))
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(teks(R.string.cek_versi_baru)))
            aturan.periksaTidakTerpotong("Harga lama")
        }
    }

    @Test
    fun `MT-6 masa gratis habis`() {
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(21), hari.minusDays(21))) }
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            aturan.periksaTidakTerpotong("Gratis Habis")
        }
    }
}
