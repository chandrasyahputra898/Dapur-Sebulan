package io.github.chandrasyahputra898.dapur.inti

/** Hasil memeriksa uang belanja yang diketik di Pertanyaan Awal (AW-2). */
sealed interface IsianUang {
    /** Uang belanja yang disimpan, sudah dibulatkan turun ke kelipatan Rp500. */
    data class Sah(val rupiah: Int) : IsianUang

    /** Kosong atau di bawah Rp5.000. */
    data object TerlaluKecil : IsianUang

    /** Di atas Rp1.000.000. */
    data object TerlaluBesar : IsianUang
}

/**
 * Memeriksa ketikan uang belanja (AW-2). Selain angka diabaikan, jadi "Rp32.300" sama dengan
 * "32300". Batas diperiksa pada angka yang diketik, lalu dibulatkan turun ke kelipatan Rp500.
 */
fun periksaUangBelanja(ketikan: String): IsianUang = TODO("Pertanyaan Awal belum dibuat (tugas 54)")
