package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.Konten
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import java.time.LocalDate
import java.time.LocalTime

/** Jawaban Pertanyaan Awal dan pengingat (PRD 7.2 tabel pengaturan). */
data class Pengaturan(
    val uangBelanja: Int,
    val anggota: Int,
    val pengingatAktif: Boolean,
    val jamPengingat: LocalTime,
)

/** Masa gratis (PRD 7.2 tabel masa_gratis). */
data class MasaGratis(val tanggalMulai: LocalDate, val tanggalTerakhirDibuka: LocalDate)

/** Satu kartu yang tersimpan di pilihan_hari; [urutan] mulai dari 1. */
data class PilihanTersimpan(val urutan: Int, val lauk: MasakanId, val sayur: MasakanId, val pelengkap: MasakanId?)

/** Pilihan satu tanggal (HI-19). [putaran] bertambah setiap kali Ganti ditekan. */
data class PilihanHari(val tanggal: LocalDate, val putaran: Int, val pilihan: List<PilihanTersimpan>)

/**
 * pengguna.db milik ibu (PRD 7.2): tidak pernah dihapus saat pembaruan. Baris yang menunjuk
 * masakan atau bahan yang sudah tidak ada di konten diabaikan saat dibaca (DT-2).
 */
class SumberPengguna private constructor() : AutoCloseable {
    suspend fun pengaturan(): Pengaturan? = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun simpanPengaturan(pengaturan: Pengaturan): Unit = TODO("pengguna.db belum dibuat (tugas 52)")

    suspend fun masaGratis(): MasaGratis? = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun simpanMasaGratis(masaGratis: MasaGratis): Unit = TODO("pengguna.db belum dibuat (tugas 52)")

    /** Pilihan tersimpan untuk [tanggal], tanpa kartu yang menunjuk masakan terhapus. Null kalau belum ada. */
    suspend fun pilihanHari(tanggal: LocalDate, konten: Konten): PilihanHari? = TODO("pengguna.db belum dibuat (tugas 52)")

    /** Mengganti seluruh pilihan untuk tanggalnya. */
    suspend fun simpanPilihanHari(pilihan: PilihanHari): Unit = TODO("pengguna.db belum dibuat (tugas 52)")

    /** Riwayat masak untuk masa jeda (HI-10), tanpa baris yang lauk atau sayurnya terhapus. */
    suspend fun riwayat(konten: Konten): List<MenuDimasak> = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun catatMasak(menu: MenuDimasak): Unit = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun hapusMasak(tanggal: LocalDate): Unit = TODO("pengguna.db belum dibuat (tugas 52)")

    /** Bahan yang dicentang di daftar belanja [tanggal]. */
    suspend fun centangBelanja(tanggal: LocalDate, konten: Konten): Set<BahanId> = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun ubahCentang(tanggal: LocalDate, bahan: BahanId, dicentang: Boolean): Unit = TODO("pengguna.db belum dibuat (tugas 52)")

    /** Masukan aturan yang diisi di tahap 3; tabelnya sudah ada supaya skema tidak berubah. */
    suspend fun tidakDoyan(konten: Konten): TidakDoyan = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun bahanTersedia(tanggal: LocalDate, konten: Konten): BahanTersedia = TODO("pengguna.db belum dibuat (tugas 52)")
    suspend fun hargaIbu(konten: Konten): Map<BahanId, Int> = TODO("pengguna.db belum dibuat (tugas 52)")

    override fun close() = TODO("pengguna.db belum dibuat (tugas 52)")

    companion object {
        fun buka(context: Context): SumberPengguna = TODO("pengguna.db belum dibuat (tugas 52)")
    }
}
