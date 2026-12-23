package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.inti.SidikKode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.LocalDate

class TulisKontenDbTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val isiKecil = IsiKontenDb(
        masakan = listOf(MasakanDb("L1", "Tongkol balado", "lauk", 30, 2, "Sumatera Barat", "L1.webp", "", "Budi, CC BY-SA 4.0, Wikimedia Commons")),
        langkah = listOf(LangkahDb("L1", 1, "Goreng tongkol."), LangkahDb("L1", 2, "Masak dengan sambal.")),
        bahan = listOf(
            BahanDb("tongkol", "Tongkol", "Lauk", "gram", "1/4 kg", 250, false),
            BahanDb("garam", "Garam", "Bumbu dapur", "gram", "bungkus", 250, true),
        ),
        masakanBahan = listOf(MasakanBahanDb("L1", "tongkol", 500, "ikan kembung"), MasakanBahanDb("L1", "garam", 5, null)),
        hargaAwal = listOf(HargaAwalDb("tongkol", 8_900, 11_000, "SISP Kemendag", LocalDate.of(2026, 12, 7))),
        kodeAktivasi = listOf(SidikKode("b5a093d7", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 3, 31))),
    )

    private fun <T> buka(berkas: Path, kerja: (Connection) -> T): T =
        DriverManager.getConnection("jdbc:sqlite:$berkas").use(kerja)

    private fun Connection.baris(sql: String): List<List<Any?>> =
        createStatement().use { s ->
            s.executeQuery(sql).use { rs ->
                buildList {
                    while (rs.next()) add((1..rs.metaData.columnCount).map { rs.getObject(it) })
                }
            }
        }

    @Test
    fun `PRD 7_1 enam tabel dengan kolomnya dan versi skema`() {
        val berkas = folder.root.toPath().resolve("konten.db")
        tulisKontenDb(isiKecil, berkas)
        buka(berkas) { db ->
            val kolom = listOf("masakan", "langkah", "bahan", "masakan_bahan", "harga_awal", "kode_aktivasi").associateWith { tabel ->
                db.baris("PRAGMA table_info($tabel)").map { it[1] }
            }
            assertEquals(
                mapOf(
                    "masakan" to listOf("id", "nama", "jenis", "waktu_menit", "pedas", "asal_daerah", "foto", "alergen", "sumber_foto"),
                    "langkah" to listOf("masakan_id", "urutan", "teks"),
                    "bahan" to listOf("id", "nama", "kelompok", "satuan_dasar", "satuan_pasar", "isi_per_satuan", "bumbu_dapur"),
                    "masakan_bahan" to listOf("masakan_id", "bahan_id", "jumlah", "pengganti"),
                    "harga_awal" to listOf("bahan_id", "bawah", "atas", "sumber", "tanggal"),
                    "kode_aktivasi" to listOf("sidik", "berlaku_dari", "berlaku_sampai"),
                ),
                kolom,
            )
            assertEquals(listOf(listOf<Any?>(VERSI_SKEMA_KONTEN)), db.baris("PRAGMA user_version"))
        }
    }

    @Test
    fun `isi tabel sama dengan isi lembar kerja`() {
        val berkas = folder.root.toPath().resolve("konten.db")
        tulisKontenDb(isiKecil, berkas)
        buka(berkas) { db ->
            assertEquals(
                listOf(listOf<Any?>("L1", "Tongkol balado", "lauk", 30, 2, "Sumatera Barat", "L1.webp", "", "Budi, CC BY-SA 4.0, Wikimedia Commons")),
                db.baris("SELECT * FROM masakan"),
            )
            assertEquals(
                listOf(listOf<Any?>("L1", 1, "Goreng tongkol."), listOf<Any?>("L1", 2, "Masak dengan sambal.")),
                db.baris("SELECT * FROM langkah ORDER BY urutan"),
            )
            assertEquals(
                listOf(listOf<Any?>("garam", 1), listOf<Any?>("tongkol", 0)),
                db.baris("SELECT id, bumbu_dapur FROM bahan ORDER BY id"),
            )
            assertEquals(
                listOf(listOf<Any?>("L1", "garam", 5, null), listOf<Any?>("L1", "tongkol", 500, "ikan kembung")),
                db.baris("SELECT * FROM masakan_bahan ORDER BY bahan_id"),
            )
            assertEquals(
                listOf(listOf<Any?>("tongkol", 8_900, 11_000, "SISP Kemendag", "2026-12-07")),
                db.baris("SELECT * FROM harga_awal"),
            )
            assertEquals(
                listOf(listOf<Any?>("b5a093d7", "2027-02-01", "2027-03-31")),
                db.baris("SELECT * FROM kode_aktivasi"),
            )
        }
    }

    @Test
    fun `konten db lama diganti utuh`() {
        val berkas = folder.root.toPath().resolve("konten.db")
        tulisKontenDb(isiKecil, berkas)
        tulisKontenDb(isiKecil.copy(langkah = isiKecil.langkah.take(1), hargaAwal = emptyList()), berkas)
        buka(berkas) { db ->
            assertEquals(listOf(listOf<Any?>(1, 0)), db.baris("SELECT (SELECT COUNT(*) FROM langkah), (SELECT COUNT(*) FROM harga_awal)"))
        }
    }
}
