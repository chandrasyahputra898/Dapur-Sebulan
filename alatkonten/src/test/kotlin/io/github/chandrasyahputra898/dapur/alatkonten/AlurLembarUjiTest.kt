package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Path
import java.sql.DriverManager

/** Alur penuh dengan konten/data-uji.xlsx, unduhan asli lembar kerja data uji lampiran 15. */
class AlurLembarUjiTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val lembarUji: Path = Path.of(checkNotNull(System.getProperty("lembar.uji")) { "lembar.uji tidak diatur" })

    @Test
    fun `xlsx Google Sheets dibaca dengan angka tanpa desimal, centang, dan tanpa baris centang kosong`() {
        val bahan = checkNotNull(bacaXlsx(lembarUji).tab["bahan"])
        assertEquals(listOf("id", "nama", "kelompok", "satuan_dasar", "satuan_pasar", "isi_per_satuan", "bumbu_dapur"), bahan.judul)
        assertEquals((2..15).toList(), bahan.baris.map { it.nomor })
        assertEquals(
            mapOf(
                "id" to "garam", "nama" to "Garam", "kelompok" to "Bumbu dapur", "satuan_dasar" to "gram",
                "satuan_pasar" to "bungkus", "isi_per_satuan" to "250", "bumbu_dapur" to "TRUE",
            ),
            bahan.baris.last().sel,
        )
    }

    @Test
    fun `lembar kerja data uji lampiran 15 menjadi konten db`() {
        val hasil = susunKonten(bacaXlsx(lembarUji))
        val isi = (hasil as? HasilSusun.Berhasil)?.isi ?: error("Lembar uji ditolak: $hasil")
        val berkas = folder.root.toPath().resolve("konten.db")
        tulisKontenDb(isi, berkas)

        val jumlah = DriverManager.getConnection("jdbc:sqlite:$berkas").use { db ->
            listOf("masakan", "langkah", "bahan", "masakan_bahan", "harga_awal").associateWith { tabel ->
                db.createStatement().use { s -> s.executeQuery("SELECT COUNT(*) FROM $tabel").use { it.next(); it.getInt(1) } }
            }
        }
        assertEquals(mapOf("masakan" to 8, "langkah" to 17, "bahan" to 14, "masakan_bahan" to 30, "harga_awal" to 9), jumlah)
        assertEquals(HargaAwalDb("tongkol", 9_000, 11_000, isi.hargaAwal.first().sumber, isi.hargaAwal.first().tanggal), isi.hargaAwal.first())
        assertEquals("telur", isi.masakan.single { it.id == "L3" }.alergen)
    }
}
