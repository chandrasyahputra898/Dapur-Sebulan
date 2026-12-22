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
import java.time.LocalDate

/**
 * Menjelajahi semua layar aplikasi dan memanggil [periksa] di setiap layar. Subkelas menentukan
 * ukuran layar, ukuran huruf, dan apa yang diperiksa.
 */
abstract class JelajahSemuaLayar {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 22)

    @Before
    fun siapkan() = aturJam(hari.atTime(9, 0))

    @After
    fun pulihkan() = jamAsli()

    /** Pemeriksaan untuk satu layar; [tempat] nama layarnya untuk pesan gagal. */
    protected abstract fun periksa(tempat: String)

    private fun bukaTab(judul: Int) =
        aturan.onNode(hasText(teks(judul)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    /** Tombol yang mungkin di dalam daftar bergulir, atau menempel di bawah layar. */
    private fun klik(id: Int) {
        val node = aturan.onNode(tombol(teks(id)))
        runCatching { node.performScrollTo() }
        node.performClick()
    }

    @Test
    fun `Pertanyaan Awal`() {
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(teks(R.string.lihat_menu_hari_ini)))
            periksa("Pertanyaan Awal")
        }
    }

    @Test
    fun `Hari Ini, Detail Menu, Daftar Belanja, dan Menu Sudah Dipilih`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            periksa("Hari Ini")
            aturan.onAllNodesWithTag(TAG_KARTU_MENU)[0].performClick()
            aturan.tungguTampil(judul(R.string.menu_pilihan_ibu))
            // Bahan dan perkiraan belanja dihitung sesudah layar tampil; tunggu supaya ikut diperiksa.
            aturan.tungguTampil(hasTestTag(TAG_PERKIRAAN))
            periksa("Detail Menu")
            klik(R.string.masak_ini)
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            periksa("Daftar Belanja")
            aturan.onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(teks(R.string.kembali)))).performClick()
            aturan.tungguTampil(judul(R.string.judul_menu_siap))
            periksa("Menu Sudah Dipilih")
        }
    }

    @Test
    fun `Ada Bahan Apa dan Ubah uang`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            klik(R.string.ada_bahan_apa)
            aturan.waitForIdle()
            periksa("Ada Bahan Apa")
        }
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            klik(R.string.ubah)
            aturan.waitForIdle()
            periksa("Ubah uang")
        }
    }

    @Test
    fun `Resep, Detail Resep, dan Simpanan`() {
        sudahDijawab()
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            bukaTab(R.string.tab_resep)
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            periksa("Resep")
            aturan.onAllNodes(hasTestTag(TAG_BARIS_RESEP) and hasClickAction())[0].performClick()
            aturan.waitForIdle()
            periksa("Detail Resep")
            aturan.onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(teks(R.string.kembali)))).performClick()
            aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
            bukaTab(R.string.tab_simpanan)
            aturan.tungguTampil(judul(R.string.judul_simpanan))
            periksa("Simpanan")
        }
    }

    @Test
    fun `Pengaturan, Selera Keluarga, Harga Bahan, dan Beli dan aktivasi`() {
        sudahDijawab()
        listOf(R.string.selera_keluarga, R.string.harga_bahan, R.string.beli_dan_aktivasi).forEach { baris ->
            bukaAplikasi().use {
                aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
                bukaTab(R.string.tab_pengaturan)
                aturan.tungguTampil(judul(R.string.judul_pengaturan))
                periksa("Pengaturan")
                aturan.onNode(hasText(teks(baris)) and hasClickAction()).performScrollTo().performClick()
                aturan.waitForIdle()
                periksa(teks(baris))
            }
        }
    }

    private fun bukaPengaturan() {
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        bukaTab(R.string.tab_pengaturan)
        aturan.tungguTampil(judul(R.string.judul_pengaturan))
    }

    @Test
    fun `Hapus semua data, Kebijakan privasi, dan kode salah`() {
        sudahDijawab()
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.hapus_semua_data_saya)) and hasClickAction()).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.hapus_semua_data_judul))
            periksa("Hapus semua data")
        }
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.kebijakan_privasi)) and hasClickAction()).performScrollTo().performClick()
            aturan.waitForIdle()
            periksa("Kebijakan privasi")
        }
        bukaAplikasi().use {
            bukaPengaturan()
            aturan.onNode(hasText(teks(R.string.beli_dan_aktivasi)) and hasClickAction()).performScrollTo().performClick()
            aturan.onNode(hasSetTextAction()).performScrollTo().performTextInput("AAAA-BBBB-CCCC")
            klik(R.string.aktifkan)
            aturan.tungguTampil(hasText(teks(R.string.kode_salah)))
            periksa("Kode salah")
        }
    }

    @Test
    fun `baris harga lama`() {
        sudahDijawab()
        pakaiPengguna { it.aktifkan("a".repeat(64), hari) }
        aturJam(hari.plusYears(1).atTime(9, 0))
        bukaAplikasi().use {
            aturan.tungguTampil(hasText(teks(R.string.cek_versi_baru)))
            periksa("Harga lama")
        }
    }

    @Test
    fun `Simpan resep dari menu bagikan`() {
        sudahDijawab()
        bukaDariBagikan("https://contoh.id/resep/sayur-asem", "Sayur asem segar").use {
            aturan.tungguTampil(judul(R.string.simpan_resep_ini))
            periksa("Simpan resep ini")
        }
    }

    @Test
    fun `masa gratis habis`() {
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(21), hari.minusDays(21))) }
        bukaAplikasi().use {
            aturan.tungguTampil(judul(R.string.gratis_habis_judul))
            periksa("Gratis Habis")
        }
    }
}
