package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanResep
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.KelompokBahan
import io.github.chandrasyahputra898.dapur.inti.Konten
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.LocalDate
import java.time.LocalTime

/**
 * T-DT-1: pengguna.db dari versi sebelumnya dibuka oleh versi baru, semua isinya tetap ada. Berkas
 * lama dibuat persis dari skema yang diekspor Room (data/schemas), lalu dibuka dengan Room sungguhan.
 */
@RunWith(RobolectricTestRunner::class)
class MigrasiPenggunaTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val hari = LocalDate.of(2027, 2, 1)

    private val konten = Konten(
        masakan = listOf(
            Masakan(MasakanId("L1"), "Tongkol balado", JenisMasakan.LAUK, listOf(BahanResep(BahanId("tongkol"), 250))),
            Masakan(MasakanId("L2"), "Tempe orek", JenisMasakan.LAUK, listOf(BahanResep(BahanId("tempe"), 300))),
            Masakan(MasakanId("S1"), "Tumis kangkung", JenisMasakan.SAYUR, listOf(BahanResep(BahanId("kangkung"), 200))),
            Masakan(MasakanId("P1"), "Kerupuk", JenisMasakan.PELENGKAP, emptyList()),
        ),
        bahan = listOf(
            Bahan(BahanId("tongkol"), "Tongkol", 250, false, KelompokBahan.LAUK, "1/4 kg"),
            Bahan(BahanId("tempe"), "Tempe", 300, false, KelompokBahan.LAUK, "papan"),
            Bahan(BahanId("kangkung"), "Kangkung", 200, false, KelompokBahan.SAYUR, "ikat"),
        ),
    )

    /** Membuat pengguna.db versi [versi] seperti yang ditulis Room versi itu, lalu mengisinya. */
    private fun buatBerkasLama(versi: Int, isi: List<String>) {
        val skema = JSONObject(File("schemas/${PenggunaDb::class.qualifiedName}/$versi.json").readText()).getJSONObject("database")
        val berkas = context.getDatabasePath(BERKAS_PENGGUNA).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(berkas, null).use { db ->
            val tabel = skema.getJSONArray("entities")
            for (i in 0 until tabel.length()) {
                val t = tabel.getJSONObject(i)
                val nama = t.getString("tableName")
                db.execSQL(t.getString("createSql").replace("\${TABLE_NAME}", nama))
                t.optJSONArray("indices")?.let { indeks ->
                    for (j in 0 until indeks.length()) db.execSQL(indeks.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", nama))
                }
            }
            val awal = skema.getJSONArray("setupQueries")
            for (i in 0 until awal.length()) db.execSQL(awal.getString(i))
            db.version = versi
            isi.forEach(db::execSQL)
        }
    }

    private fun <T> pakai(blok: suspend SumberPengguna.() -> T): T = SumberPengguna.buka(context).use { runBlocking { it.blok() } }

    private fun tabelDanIndeks(): Set<String> =
        SQLiteDatabase.openDatabase(context.getDatabasePath(BERKAS_PENGGUNA).path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT name FROM sqlite_master WHERE type IN ('table', 'index')", null).use { c ->
                buildSet { while (c.moveToNext()) add(c.getString(0)) }
            }
        }

    @Test
    fun `T-DT-1 skema 1 dibuka versi baru tanpa kehilangan isi`() {
        buatBerkasLama(
            1,
            listOf(
                "INSERT INTO pengaturan VALUES (1, 35000, 5, 1, '16:30')",
                "INSERT INTO masa_gratis VALUES (1, '2027-01-20', '2027-02-01')",
                "INSERT INTO pilihan_hari VALUES ('2027-02-01', 2, 1, 'L1', 'S1', 'P1')",
                "INSERT INTO pilihan_hari VALUES ('2027-02-01', 2, 2, 'L2', 'S1', NULL)",
                "INSERT INTO lauk_tampil VALUES ('2027-02-01', 'L1')",
                "INSERT INTO riwayat_masak VALUES ('2027-01-31', 'L2', 'S1', NULL)",
                "INSERT INTO belanja_centang VALUES ('2027-02-01', 'tempe')",
                "INSERT INTO tidak_doyan VALUES ('masakan', 'L1')",
                "INSERT INTO tidak_doyan VALUES ('bahan', 'tongkol')",
                "INSERT INTO bahan_tersedia VALUES ('kangkung', 'rumah', '2027-02-01')",
                "INSERT INTO bahan_tersedia VALUES ('tempe', 'dijual', '2027-02-01')",
                "INSERT INTO harga_ibu VALUES ('tempe', 7000, '2027-01-25')",
            ),
        )

        pakai {
            assertEquals(Pengaturan(35_000, 5, pengingatAktif = true, jamPengingat = LocalTime.of(16, 30)), pengaturan())
            assertEquals(MasaGratis(LocalDate.of(2027, 1, 20), hari), masaGratis())
            assertEquals(
                PilihanHari(
                    hari, 2,
                    listOf(
                        PilihanTersimpan(1, MasakanId("L1"), MasakanId("S1"), MasakanId("P1")),
                        PilihanTersimpan(2, MasakanId("L2"), MasakanId("S1"), null),
                    ),
                ),
                pilihanHari(hari, konten),
            )
            assertEquals(setOf(MasakanId("L1")), laukTampil(hari, konten))
            assertEquals(listOf(MenuDimasak(LocalDate.of(2027, 1, 31), MasakanId("L2"), MasakanId("S1"), null)), riwayat(konten))
            assertEquals(setOf(BahanId("tempe")), centangBelanja(hari, konten))
            assertEquals(TidakDoyan(setOf(MasakanId("L1")), setOf(BahanId("tongkol"))), tidakDoyan(konten))
            assertEquals(BahanTersedia(setOf(BahanId("kangkung")), setOf(BahanId("tempe"))), bahanTersedia(hari, konten))
            assertEquals(mapOf(BahanId("tempe") to 7_000), hargaIbu(konten))
        }
        // PRD 7.2: tabel yang belum ada di tahap 2, dengan tautan simpanan yang unik.
        val ada = tabelDanIndeks()
        listOf("aktivasi", "resep_dibuka", "simpanan", "index_simpanan_tautan").forEach { nama ->
            assertEquals("$nama ada setelah pembaruan", true, nama in ada)
        }
    }

    @Test
    fun `T-DT-1 skema 2 dibuka versi baru, pengaturan tetap dan tawaran pengingat belum selesai`() {
        buatBerkasLama(
            2,
            listOf(
                "INSERT INTO pengaturan VALUES (1, 35000, 5, 0, '15:00')",
                "INSERT INTO simpanan VALUES (1, 'https://contoh.id/resep', 'Resep contoh', '2027-01-30')",
            ),
        )
        pakai {
            assertEquals(Pengaturan(35_000, 5, pengingatAktif = false, jamPengingat = LocalTime.of(15, 0), tawaranPengingatSelesai = false), pengaturan())
            assertEquals(listOf("https://contoh.id/resep"), simpanan().map { it.tautan })
            simpanPengaturan(pengaturan()!!.copy(tawaranPengingatSelesai = true))
            assertEquals(true, pengaturan()!!.tawaranPengingatSelesai)
        }
    }

    @Test
    fun `T-DT-1 skema 3 dibuka versi baru, baris harga lama belum pernah ditutup`() {
        buatBerkasLama(3, listOf("INSERT INTO pengaturan VALUES (1, 35000, 5, 1, '16:30', 1)"))
        pakai {
            assertEquals(
                Pengaturan(35_000, 5, pengingatAktif = true, jamPengingat = LocalTime.of(16, 30), tawaranPengingatSelesai = true, hargaLamaDitutup = null),
                pengaturan(),
            )
            tutupHargaLama(hari)
            assertEquals(hari, pengaturan()!!.hargaLamaDitutup)
        }
    }
}
