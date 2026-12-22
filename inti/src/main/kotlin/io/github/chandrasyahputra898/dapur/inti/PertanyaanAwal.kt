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
fun periksaUangBelanja(ketikan: String): IsianUang {
    val angka = ketikan.filter { it in '0'..'9' }.trimStart('0')
    // Lebih panjang dari batas atas pasti terlalu besar; sekaligus mencegah angka meluap.
    if (angka.length > AngkaTetap.UANG_BELANJA_MAKS.toString().length) return IsianUang.TerlaluBesar
    val nilai = angka.toIntOrNull() ?: 0
    return when {
        nilai < AngkaTetap.UANG_BELANJA_MIN -> IsianUang.TerlaluKecil
        nilai > AngkaTetap.UANG_BELANJA_MAKS -> IsianUang.TerlaluBesar
        else -> IsianUang.Sah(nilai / AngkaTetap.KELIPATAN_UANG_BELANJA * AngkaTetap.KELIPATAN_UANG_BELANJA)
    }
}
