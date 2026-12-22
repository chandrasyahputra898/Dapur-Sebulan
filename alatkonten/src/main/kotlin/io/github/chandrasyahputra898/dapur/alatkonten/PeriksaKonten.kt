package io.github.chandrasyahputra898.dapur.alatkonten

import java.nio.file.Path
import java.time.LocalDate

/** Batas pemeriksaan konten (PRD 8). Nilai bawaan sesuai PRD; tes boleh memakai nilai lain. */
data class AturanPeriksa(
    /** T-KN-8: uang belanja dan anggota untuk menghitung lauk yang cukup. */
    val uangLaukCukup: Int = 30_000,
    val anggotaLaukCukup: Int = 4,
    val minimalLaukCukup: Int = 10,
    /** KN-2 dan T-KN-6: maksimal 80 KB dan sisi terpanjang 800 piksel. */
    val batasFotoByte: Long = 80L * 1024,
    val sisiFotoMaksimal: Int = 800,
    /** T-KN-10: umur harga paling lama saat rilis. */
    val umurHargaMaksimalHari: Long = 30,
)

/**
 * Pemeriksaan konten T-KN-1 sampai T-KN-8, ditambah T-KN-10 kalau [tanggalRilis] diisi.
 * [idRilisSebelumnya] adalah isi berkas id rilis terakhir (lihat [tulisIdRilis]); kalau null,
 * bagian "tidak ada yang hilang" di T-KN-1 dilewati. Keunikan id sudah diperiksa [susunKonten].
 */
fun periksaKonten(
    konten: KontenLembar,
    folderFoto: Path,
    idRilisSebelumnya: String? = null,
    tanggalRilis: LocalDate? = null,
    aturan: AturanPeriksa = AturanPeriksa(),
): List<Kesalahan> = TODO("Pemeriksaan konten belum dibuat (tugas 50)")

/** Isi berkas id rilis: satu baris "masakan <id>" atau "bahan <id>" untuk setiap id. */
fun tulisIdRilis(isi: IsiKontenDb): String = TODO("Catatan id rilis belum dibuat (tugas 50)")
