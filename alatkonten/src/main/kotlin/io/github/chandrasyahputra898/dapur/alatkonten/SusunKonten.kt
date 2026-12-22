package io.github.chandrasyahputra898.dapur.alatkonten

/** Satu kesalahan di lembar kerja. [baris] kosong untuk kesalahan tab atau kolom. */
data class Kesalahan(val tab: String, val baris: Int?, val pesan: String) {
    override fun toString(): String = if (baris == null) "$tab: $pesan" else "$tab baris $baris: $pesan"
}

sealed interface HasilSusun {
    data class Berhasil(val isi: IsiKontenDb) : HasilSusun
    data class Gagal(val kesalahan: List<Kesalahan>) : HasilSusun
}

/**
 * Membaca tab masakan, langkah, bahan, masakan_bahan, harga_awal, dan harga_kg (boleh tidak ada)
 * menjadi isi konten.db. Semua kesalahan dikumpulkan sekaligus, bukan berhenti di yang pertama.
 * Aturan isi seperti foto wajib dan minimal dua langkah diperiksa terpisah (T-KN-1 sampai T-KN-10).
 */
fun susunKonten(lembar: LembarKerja): HasilSusun = TODO("Susun konten belum dibuat (tugas 49)")
