package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.LocalTime

/** pengguna.db dengan Room sungguhan (PRD 7.2, PRD 11). */
@RunWith(RobolectricTestRunner::class)
class SumberPenggunaTest {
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

    private fun <T> pakai(blok: suspend SumberPengguna.() -> T): T = SumberPengguna.buka(context).use { runBlocking { it.blok() } }

    @Test
    fun `PRD 7_2 pengaturan dan masa gratis tetap ada setelah basis data dibuka ulang`() {
        assertNull(pakai { pengaturan() })
        assertNull(pakai { masaGratis() })
        pakai {
            simpanPengaturan(Pengaturan(uangBelanja = 30_000, anggota = 4, pengingatAktif = true, jamPengingat = LocalTime.of(16, 0)))
            simpanMasaGratis(MasaGratis(hari, hari))
        }
        pakai { simpanPengaturan(Pengaturan(uangBelanja = 25_000, anggota = 4, pengingatAktif = false, jamPengingat = LocalTime.of(16, 0))) }

        assertEquals(Pengaturan(25_000, 4, false, LocalTime.of(16, 0)), pakai { pengaturan() })
        assertEquals(MasaGratis(hari, hari), pakai { masaGratis() })
    }

    @Test
    fun `HI-19 pilihan hari disimpan per tanggal dan diganti utuh`() {
        val pertama = PilihanHari(hari, 0, listOf(PilihanTersimpan(1, MasakanId("L1"), MasakanId("S1"), MasakanId("P1")), PilihanTersimpan(2, MasakanId("L2"), MasakanId("S1"), null)))
        val setelahGanti = PilihanHari(hari, 1, listOf(PilihanTersimpan(1, MasakanId("L2"), MasakanId("S1"), null)))
        pakai { simpanPilihanHari(pertama) }
        assertEquals(pertama, pakai { pilihanHari(hari, konten) })

        pakai { simpanPilihanHari(setelahGanti) }
        assertEquals(setelahGanti, pakai { pilihanHari(hari, konten) })
        assertNull(pakai { pilihanHari(hari.plusDays(1), konten) })
    }

    @Test
    fun `HI-22 riwayat masak dan centang belanja dicatat dan dihapus`() {
        pakai {
            catatMasak(MenuDimasak(hari, MasakanId("L1"), MasakanId("S1"), MasakanId("P1")))
            catatMasak(MenuDimasak(hari.plusDays(1), MasakanId("L2"), MasakanId("S1")))
            ubahCentang(hari, BahanId("tongkol"), true)
            ubahCentang(hari, BahanId("kangkung"), true)
            ubahCentang(hari, BahanId("kangkung"), false)
            hapusMasak(hari.plusDays(1))
        }
        assertEquals(listOf(MenuDimasak(hari, MasakanId("L1"), MasakanId("S1"), MasakanId("P1"))), pakai { riwayat(konten) })
        assertEquals(setOf(BahanId("tongkol")), pakai { centangBelanja(hari, konten) })
        assertEquals(emptySet<BahanId>(), pakai { centangBelanja(hari.plusDays(1), konten) })
    }

    @Test
    fun `DT-3 tanggal disimpan sebagai teks YYYY-MM-DD`() {
        pakai {
            simpanMasaGratis(MasaGratis(LocalDate.of(2027, 1, 5), hari))
            catatMasak(MenuDimasak(hari, MasakanId("L1"), MasakanId("S1")))
        }
        val tersimpan = SQLiteDatabase.openDatabase(context.getDatabasePath("pengguna.db").path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            listOf("SELECT tanggal_mulai FROM masa_gratis", "SELECT tanggal FROM riwayat_masak").map { sql ->
                db.rawQuery(sql, null).use { it.moveToFirst(); it.getType(0) to it.getString(0) }
            }
        }
        assertEquals(listOf(android.database.Cursor.FIELD_TYPE_STRING to "2027-01-05", android.database.Cursor.FIELD_TYPE_STRING to "2027-02-01"), tersimpan)
    }

    @Test
    fun `DT-2 baris yang menunjuk masakan atau bahan terhapus diabaikan tanpa crash`() {
        // Room membuat berkasnya saat pertama kali dipakai.
        pakai { pengaturan() }
        // Isi dari versi lama: L9, S9, P9, dan bawang sudah tidak ada di konten.
        SQLiteDatabase.openDatabase(context.getDatabasePath("pengguna.db").path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            listOf(
                "INSERT INTO riwayat_masak VALUES ('2027-01-30', 'L9', 'S1', NULL)",
                "INSERT INTO riwayat_masak VALUES ('2027-01-31', 'L1', 'S1', 'P9')",
                "INSERT INTO pilihan_hari VALUES ('2027-02-01', 0, 1, 'L1', 'S9', NULL)",
                "INSERT INTO pilihan_hari VALUES ('2027-02-01', 0, 2, 'L2', 'S1', 'P9')",
                "INSERT INTO pilihan_hari VALUES ('2027-02-01', 0, 3, 'L1', 'S1', NULL)",
                "INSERT INTO pilihan_hari VALUES ('2027-02-02', 0, 1, 'L9', 'S1', NULL)",
                "INSERT INTO belanja_centang VALUES ('2027-02-01', 'bawang')",
                "INSERT INTO belanja_centang VALUES ('2027-02-01', 'tempe')",
                "INSERT INTO tidak_doyan VALUES ('masakan', 'L9')",
                "INSERT INTO tidak_doyan VALUES ('masakan', 'L2')",
                "INSERT INTO tidak_doyan VALUES ('bahan', 'bawang')",
                "INSERT INTO tidak_doyan VALUES ('bahan', 'tongkol')",
                "INSERT INTO bahan_tersedia VALUES ('bawang', 'rumah', '2027-02-01')",
                "INSERT INTO bahan_tersedia VALUES ('kangkung', 'rumah', '2027-02-01')",
                "INSERT INTO bahan_tersedia VALUES ('tempe', 'dijual', '2027-02-01')",
                "INSERT INTO harga_ibu VALUES ('bawang', 9000, '2027-01-20')",
                "INSERT INTO harga_ibu VALUES ('tempe', 5500, '2027-01-20')",
            ).forEach(db::execSQL)
        }

        pakai {
            // Pelengkap yang terhapus hanya dilepas; lauk atau sayur yang terhapus membuat barisnya diabaikan.
            assertEquals(listOf(MenuDimasak(LocalDate.of(2027, 1, 31), MasakanId("L1"), MasakanId("S1"), null)), riwayat(konten))
            assertEquals(
                PilihanHari(hari, 0, listOf(PilihanTersimpan(2, MasakanId("L2"), MasakanId("S1"), null), PilihanTersimpan(3, MasakanId("L1"), MasakanId("S1"), null))),
                pilihanHari(hari, konten),
            )
            assertNull(pilihanHari(hari.plusDays(1), konten))
            assertEquals(setOf(BahanId("tempe")), centangBelanja(hari, konten))
            assertEquals(TidakDoyan(setOf(MasakanId("L2")), setOf(BahanId("tongkol"))), tidakDoyan(konten))
            assertEquals(BahanTersedia(diRumah = setOf(BahanId("kangkung")), dijual = setOf(BahanId("tempe"))), bahanTersedia(hari, konten))
            assertEquals(mapOf(BahanId("tempe") to 5_500), hargaIbu(konten))
        }
    }

    @Test
    fun `HI-20 lauk yang sudah tampil diingat per tanggal dan tanggal lain dibuang`() {
        val kemarin = hari.minusDays(1)
        pakai { simpanLaukTampil(kemarin, setOf(MasakanId("L1"))) }
        pakai { simpanLaukTampil(hari, setOf(MasakanId("L1"), MasakanId("L2"))) }

        assertEquals(setOf(MasakanId("L1"), MasakanId("L2")), pakai { laukTampil(hari, konten) })
        assertEquals(emptySet<MasakanId>(), pakai { laukTampil(kemarin, konten) })

        pakai { simpanLaukTampil(hari, emptySet()) }
        assertEquals(emptySet<MasakanId>(), pakai { laukTampil(hari, konten) })
    }

    @Test
    fun `DT-2 lauk tampil yang sudah terhapus dari konten diabaikan`() {
        pakai { simpanLaukTampil(hari, setOf(MasakanId("L1"), MasakanId("L9"))) }

        assertEquals(setOf(MasakanId("L1")), pakai { laukTampil(hari, konten) })
    }

    @Test
    fun `SK-1 dan T-SK-2 masakan ditandai tidak doyan lalu dibatalkan`() {
        pakai { ubahTidakDoyan(MasakanId("L1"), tandai = true) }
        pakai { ubahTidakDoyan(MasakanId("S1"), tandai = true) }
        // Ditandai dua kali tetap satu tanda.
        pakai { ubahTidakDoyan(MasakanId("L1"), tandai = true) }
        assertEquals(TidakDoyan(setOf(MasakanId("L1"), MasakanId("S1")), emptySet()), pakai { tidakDoyan(konten) })

        pakai { ubahTidakDoyan(MasakanId("L1"), tandai = false) }
        assertEquals(TidakDoyan(setOf(MasakanId("S1")), emptySet()), pakai { tidakDoyan(konten) })
    }

    @Test
    fun `SK-2 bahan ditandai tidak doyan lalu dibatalkan, terpisah dari masakan`() {
        pakai {
            ubahTidakDoyan(MasakanId("L1"), tandai = true)
            ubahTidakDoyanBahan(BahanId("tongkol"), tandai = true)
            ubahTidakDoyanBahan(BahanId("tempe"), tandai = true)
        }
        assertEquals(TidakDoyan(setOf(MasakanId("L1")), setOf(BahanId("tongkol"), BahanId("tempe"))), pakai { tidakDoyan(konten) })

        pakai { ubahTidakDoyanBahan(BahanId("tongkol"), tandai = false) }
        assertEquals(TidakDoyan(setOf(MasakanId("L1")), setOf(BahanId("tempe"))), pakai { tidakDoyan(konten) })
    }

    @Test
    fun `RS-4 resep yang dibuka dicatat sekali, masakan yang hilang dari konten diabaikan`() {
        assertEquals(emptySet<MasakanId>(), pakai { resepDibuka(konten) })
        pakai {
            catatResepDibuka(MasakanId("L1"))
            catatResepDibuka(MasakanId("L1"))
            catatResepDibuka(MasakanId("S1"))
            catatResepDibuka(MasakanId("X9"))
        }
        assertEquals(setOf(MasakanId("L1"), MasakanId("S1")), pakai { resepDibuka(konten) })
    }

    @Test
    fun `SM-2 tautan disimpan dengan judul dan tanggalnya, yang terbaru di atas`() {
        assertEquals(emptyList<Simpanan>(), pakai { simpanan() })
        val hasil = pakai {
            listOf(
                simpanTautan("https://contoh.id/abc", "Sayur asem", LocalDate.of(2027, 2, 1)),
                simpanTautan("https://youtu.be/xyz", "youtu.be", LocalDate.of(2027, 2, 2)),
            )
        }
        assertEquals(listOf(HasilSimpan.TERSIMPAN, HasilSimpan.TERSIMPAN), hasil)
        assertEquals(
            listOf(
                Triple("https://youtu.be/xyz", "youtu.be", LocalDate.of(2027, 2, 2)),
                Triple("https://contoh.id/abc", "Sayur asem", LocalDate.of(2027, 2, 1)),
            ),
            pakai { simpanan() }.map { Triple(it.tautan, it.judul, it.dibuatPada) },
        )
    }

    @Test
    fun `T-SM-3 tautan yang sama disimpan sekali, judul pertama tetap`() {
        pakai { simpanTautan("https://contoh.id/abc", "Sayur asem", LocalDate.of(2027, 2, 1)) }
        assertEquals(HasilSimpan.SUDAH_ADA, pakai { simpanTautan("https://contoh.id/abc", "Judul lain", LocalDate.of(2027, 2, 3)) })
        assertEquals(listOf("https://contoh.id/abc" to "Sayur asem"), pakai { simpanan() }.map { it.tautan to it.judul })
    }

    @Test
    fun `SM-5 simpanan dihapus, lalu Batalkan memulihkannya di tempat semula`() {
        val semua = pakai {
            simpanTautan("https://satu.id/a", "Satu", LocalDate.of(2027, 2, 1))
            simpanTautan("https://dua.id/b", "Dua", LocalDate.of(2027, 2, 2))
            simpanTautan("https://tiga.id/c", "Tiga", LocalDate.of(2027, 2, 3))
            simpanan()
        }
        val dua = semua[1]
        pakai { hapusSimpanan(dua.id) }
        assertEquals(listOf("Tiga", "Satu"), pakai { simpanan() }.map { it.judul })
        pakai { pulihkanSimpanan(dua) }
        assertEquals(semua, pakai { simpanan() })
        // Memulihkan dua kali tidak menggandakan.
        pakai { pulihkanSimpanan(dua) }
        assertEquals(semua, pakai { simpanan() })
    }

    @Test
    fun `BY-2 tanggal terakhir dibuka hanya maju, tidak ikut mundur bersama tanggal HP`() {
        val mulai = MasaGratis(hari, hari)
        pakai {
            catatDibuka(hari.plusDays(3))
            assertEquals(null, masaGratis())
            simpanMasaGratis(mulai)
            catatDibuka(hari.plusDays(21))
            catatDibuka(hari.plusDays(4))
        }
        assertEquals(MasaGratis(hari, hari.plusDays(21)), pakai { masaGratis() })
    }

    @Test
    fun `AT-2 hapus data ibu menyisakan masa gratis, aktivasi, dan resep yang pernah dibuka`() {
        val gratis = MasaGratis(hari, hari.plusDays(9))
        pakai {
            simpanPengaturan(Pengaturan(uangBelanja = 30_000, anggota = 5, pengingatAktif = true, jamPengingat = LocalTime.of(16, 0)))
            simpanMasaGratis(gratis)
            simpanPilihanHari(PilihanHari(hari, 0, listOf(PilihanTersimpan(0, MasakanId("L1"), MasakanId("S1"), null))))
            simpanLaukTampil(hari, setOf(MasakanId("L1")))
            catatMasak(MenuDimasak(hari, MasakanId("L1"), MasakanId("S1")))
            ubahCentang(hari, BahanId("tongkol"), true)
            ubahTidakDoyan(MasakanId("L2"), true)
            ubahTidakDoyanBahan(BahanId("kangkung"), true)
            ubahDiRumah(hari.plusDays(1), BahanId("tempe"), true)
            simpanHargaIbu(BahanId("tongkol"), 9_000, hari)
            simpanTautan("https://contoh.id/sayur", "Sayur", hari)
            catatResepDibuka(MasakanId("L1"))
        }
        val db = Room.databaseBuilder(context, PenggunaDb::class.java, BERKAS_PENGGUNA).build()
        try {
            runBlocking { db.dao().simpanAktivasi(AktivasiEntitas(sidik = "sidik-uji", tanggalAktif = hari)) }
        } finally {
            db.close()
        }

        pakai { hapusDataIbu() }

        pakai {
            assertNull(pengaturan())
            assertNull(pilihanHari(hari, konten))
            assertEquals(emptySet<MasakanId>(), laukTampil(hari, konten))
            assertEquals(emptyList<MenuDimasak>(), riwayat(konten))
            assertEquals(emptySet<BahanId>(), centangBelanja(hari, konten))
            assertEquals(TidakDoyan(), tidakDoyan(konten))
            assertEquals(BahanTersedia(), bahanTersedia(hari.plusDays(1), konten))
            assertEquals(emptyMap<BahanId, Int>(), hargaIbu(konten))
            assertEquals(emptyList<Simpanan>(), simpanan())
            // Yang tidak ikut terhapus: masa gratis tidak mulai lagi, aktivasi tetap, resep yang sudah terbuka tetap terbuka.
            assertEquals(gratis, masaGratis())
            assertTrue(sudahAktif())
            assertEquals(setOf(MasakanId("L1")), resepDibuka(konten))
        }
    }

    @Test
    fun `PS-7 tanggal baris harga lama ditutup diingat dan ikut terhapus bersama data ibu`() {
        pakai {
            simpanPengaturan(Pengaturan(uangBelanja = 30_000, anggota = 4, pengingatAktif = false, jamPengingat = LocalTime.of(16, 0)))
            assertNull(pengaturan()!!.hargaLamaDitutup)
            tutupHargaLama(hari)
        }
        assertEquals(hari, pakai { pengaturan()!!.hargaLamaDitutup })
        pakai {
            // Uang belanja diubah: tanggal tutup tetap.
            ubahUangBelanja(40_000)
            assertEquals(hari, pengaturan()!!.hargaLamaDitutup)
            hapusDataIbu()
            assertNull(pengaturan())
        }
    }
}
