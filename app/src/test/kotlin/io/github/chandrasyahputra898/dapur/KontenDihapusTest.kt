package io.github.chandrasyahputra898.dapur

import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/**
 * T-DT-2: pengguna.db dari versi lama menunjuk masakan dan bahan yang sudah dihapus dari konten.db
 * (DT-2). Barisnya diabaikan; Hari Ini, Resep, dan Selera Keluarga tetap terbuka.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class KontenDihapusTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 10)

    private val konten: KontenBawaan by lazy { runBlocking { SumberKonten.buka(konteks).use { it.muat() } } }

    private fun idPertama(jenis: JenisMasakan) = konten.konten.masakan.first { it.jenis == jenis }.id.nilai

    @Before
    fun siapkan() {
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(3), hari)) }
        aturJam(hari.atTime(9, 0))
    }

    @After
    fun pulihkan() = jamAsli()

    /** Baris lama yang menunjuk masakan dan bahan yang sudah tidak ada di konten. */
    private fun isiDataLama(vararg tambahan: String) {
        val lauk = idPertama(JenisMasakan.LAUK)
        val sayur = idPertama(JenisMasakan.SAYUR)
        SQLiteDatabase.openDatabase(konteks.getDatabasePath("pengguna.db").path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            (
                listOf(
                    "INSERT INTO riwayat_masak VALUES ('${hari.minusDays(1)}', 'L-HAPUS', '$sayur', NULL)",
                    "INSERT INTO riwayat_masak VALUES ('${hari.minusDays(2)}', '$lauk', 'S-HAPUS', NULL)",
                    "INSERT INTO lauk_tampil VALUES ('$hari', 'L-HAPUS')",
                    "INSERT INTO tidak_doyan VALUES ('masakan', 'L-HAPUS')",
                    "INSERT INTO tidak_doyan VALUES ('bahan', 'bahan-hapus')",
                    "INSERT INTO bahan_tersedia VALUES ('bahan-hapus', 'rumah', '$hari')",
                    "INSERT INTO harga_ibu VALUES ('bahan-hapus', 9000, '${hari.minusDays(5)}')",
                    "INSERT INTO belanja_centang VALUES ('$hari', 'bahan-hapus')",
                    "INSERT INTO resep_dibuka VALUES ('L-HAPUS')",
                ) + tambahan
                ).forEach(db::execSQL)
        }
    }

    private fun bukaTab(judul: Int) =
        aturan.onNode(hasText(teks(judul)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick()

    /** Resep dan Selera Keluarga tetap terbuka. */
    private fun resepDanSeleraTerbuka() {
        bukaTab(R.string.tab_resep)
        aturan.tungguTampil(hasTestTag(TAG_BARIS_RESEP))
        bukaTab(R.string.tab_pengaturan)
        aturan.tungguTampil(hasText(teks(R.string.belum_ada_ditandai)))
        aturan.onNode(hasText(teks(R.string.selera_keluarga)) and hasClickAction()).performClick()
        aturan.tungguTampil(judul(R.string.selera_keluarga))
        aturan.tungguTampil(hasTestTag(TAG_BAHAN_TIDAK_DOYAN))
    }

    @Test
    fun `T-DT-2 masakan yang pernah dimasak dihapus dari konten, Hari Ini tetap menampilkan pilihan`() {
        pakaiPengguna { it.pengaturan() }
        val lauk = idPertama(JenisMasakan.LAUK)
        val sayur = idPertama(JenisMasakan.SAYUR)
        // Pilihan hari ini yang tersimpan: satu kartu menunjuk lauk yang sudah dihapus.
        isiDataLama(
            "INSERT INTO pilihan_hari VALUES ('$hari', 0, 1, 'L-HAPUS', '$sayur', NULL)",
            "INSERT INTO pilihan_hari VALUES ('$hari', 0, 2, '$lauk', '$sayur', 'P-HAPUS')",
        )
        bukaAplikasi().use {
            aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
            aturan.onNode(tombol(teks(R.string.ganti_pilihan))).performScrollTo()
            resepDanSeleraTerbuka()
        }
    }

    @Test
    fun `T-DT-2 menu hari ini yang pelengkapnya dihapus tetap terbuka bersama daftar belanjanya`() {
        pakaiPengguna { it.pengaturan() }
        val lauk = idPertama(JenisMasakan.LAUK)
        val sayur = idPertama(JenisMasakan.SAYUR)
        isiDataLama("INSERT INTO riwayat_masak VALUES ('$hari', '$lauk', '$sayur', 'P-HAPUS')")
        bukaAplikasi().use {
            aturan.tungguTampil(tombol(teks(R.string.buka_daftar_belanja)))
            aturan.onNode(tombol(teks(R.string.buka_daftar_belanja))).performScrollTo().performClick()
            aturan.tungguTampil(judul(R.string.daftar_belanja))
            aturan.tungguTampil(hasTestTag(TAG_BARIS_DAFTAR))
        }
        bukaAplikasi().use {
            aturan.tungguTampil(tombol(teks(R.string.buka_daftar_belanja)))
            resepDanSeleraTerbuka()
        }
    }
}
