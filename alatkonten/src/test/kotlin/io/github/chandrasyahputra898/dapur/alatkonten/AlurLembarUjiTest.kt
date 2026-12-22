package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager

/**
 * Alur penuh dengan konten/data-uji.xlsx (unduhan asli lembar kerja data uji: lampiran 15 ditambah
 * delapan lauk contoh) dan konten/foto (foto contoh untuk uji).
 */
class AlurLembarUjiTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun jalur(nama: String): Path = Path.of(checkNotNull(System.getProperty(nama)) { "$nama tidak diatur" })

    private val lembarUji = jalur("lembar.uji")
    private val fotoUji = jalur("foto.uji")

    private fun konten(lembar: LembarKerja = bacaXlsx(lembarUji)): KontenLembar =
        (susunKonten(lembar) as? HasilSusun.Berhasil)?.konten ?: error("Lembar uji ditolak: ${susunKonten(lembar)}")

    @Test
    fun `xlsx Google Sheets dibaca dengan angka tanpa desimal, centang, dan tanpa baris centang kosong`() {
        val bahan = checkNotNull(bacaXlsx(lembarUji).tab["bahan"])
        assertEquals(
            listOf("id", "nama", "kelompok", "satuan_dasar", "satuan_pasar", "isi_per_satuan", "bumbu_dapur", "alergen"),
            bahan.judul,
        )
        assertEquals((2..25).toList(), bahan.baris.map { it.nomor })
        assertEquals(
            mapOf(
                "id" to "garam", "nama" to "Garam", "kelompok" to "Bumbu dapur", "satuan_dasar" to "gram",
                "satuan_pasar" to "bungkus", "isi_per_satuan" to "250", "bumbu_dapur" to "TRUE", "alergen" to "",
            ),
            bahan.baris.single { it.sel["id"] == "garam" }.sel,
        )
    }

    @Test
    fun `lembar kerja data uji menjadi konten db`() {
        val isi = konten().isi
        val berkas = folder.root.toPath().resolve("konten.db")
        tulisKontenDb(isi, berkas)

        val jumlah = DriverManager.getConnection("jdbc:sqlite:$berkas").use { db ->
            listOf("masakan", "langkah", "bahan", "masakan_bahan", "harga_awal").associateWith { tabel ->
                db.createStatement().use { s -> s.executeQuery("SELECT COUNT(*) FROM $tabel").use { it.next(); it.getInt(1) } }
            }
        }
        assertEquals(mapOf("masakan" to 16, "langkah" to 41, "bahan" to 24, "masakan_bahan" to 101, "harga_awal" to 13), jumlah)
        assertEquals(9_000 to 11_000, isi.hargaAwal.first().let { it.bawah to it.atas })
        // Tomat dari tab harga_kg: 18.875 dan 20.443 per kg, 1/4 kg, sama dengan tabel PRD 8.
        assertEquals(4_200 to 5_700, isi.hargaAwal.single { it.bahanId == "tomat" }.let { it.bawah to it.atas })
        assertEquals("telur", isi.masakan.single { it.id == "L3" }.alergen)
    }

    @Test
    fun `foto contoh dibaca ukurannya`() {
        assertEquals(UkuranGambar(800, 600), ukuranWebp(Files.readAllBytes(fotoUji.resolve("L1.webp"))))
    }

    @Test
    fun `lembar data uji dengan foto contoh lulus T-KN-1 sampai T-KN-8`() {
        assertEquals(emptyList<Kesalahan>(), periksaKonten(konten(), fotoUji))
    }

    @Test
    fun `KN-3 satu baris yang dirusak menyebut barisnya`() {
        val lembar = bacaXlsx(lembarUji)
        val masakanBahan = checkNotNull(lembar.tab["masakan_bahan"])
        val rusak = masakanBahan.copy(
            baris = masakanBahan.baris.map { if (it.nomor == 32) it.copy(sel = it.sel + ("jumlah" to "0")) else it },
        )
        assertEquals(
            listOf(
                "masakan_bahan baris 32: [T-KN-5] jumlah harus lebih dari nol, tertulis 0",
                "masakan: [T-KN-8] belum bisa dihitung karena ada pelanggaran T-KN-3 sampai T-KN-5",
            ),
            periksaKonten(konten(lembar.ganti("masakan_bahan", rusak)), fotoUji).map { it.toString() },
        )
    }
}
