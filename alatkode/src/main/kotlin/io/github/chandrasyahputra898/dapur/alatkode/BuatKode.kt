package io.github.chandrasyahputra898.dapur.alatkode

import io.github.chandrasyahputra898.dapur.inti.SidikKode
import java.nio.file.Path
import java.security.SecureRandom
import java.time.YearMonth

/** Kode satu bulan, hanya untuk pemilik (BY-12). */
data class KodeBulan(val bulan: YearMonth, val kode: String)

/** Sidik satu bulan beserta masa berlakunya, untuk konten.db (BY-10). */
data class SidikBulan(val bulan: YearMonth, val sidik: SidikKode)

/** Hasil satu kali menjalankan alat: kode bulan baru dan seluruh daftar sidik (lama ditambah baru). */
data class HasilKode(val baru: List<KodeBulan>, val sidik: List<SidikBulan>)

/** BY-7: satu kode XXXX-XXXX-XXXX dari [HURUF_KODE] dengan pengacak kriptografis. */
fun buatKode(acak: SecureRandom): String = TODO()

/**
 * BY-8 dan BY-10: kode untuk [jumlahBulan] bulan sejak [mulai]. Bulan yang sudah ada di [lama] tidak
 * dibuat ulang, supaya kode yang pernah dibagikan tetap berlaku; semua kode berbeda.
 */
fun susunKode(mulai: YearMonth, jumlahBulan: Int, lama: List<SidikBulan>, acak: SecureRandom): HasilKode = TODO()

/** Daftar sidik CSV: bulan,sidik,berlaku_dari,berlaku_sampai. Kosong kalau berkasnya belum ada. */
fun bacaSidik(berkas: Path): List<SidikBulan> = TODO()

fun tulisSidik(berkas: Path, daftar: List<SidikBulan>): Unit = TODO()

/**
 * Daftar kode untuk pemilik di [folder], satu berkas per kali menjalankan alat. Ditolak kalau
 * berkasnya bisa ikut ter-commit (BY-12).
 */
fun tulisKode(folder: Path, baru: List<KodeBulan>): Path = TODO()

/** BY-12: gagal kalau [berkas] ada di dalam repositori git dan tidak diabaikan .gitignore. */
fun pastikanDiabaikanGit(berkas: Path): Unit = TODO()
