package io.github.chandrasyahputra898.dapur.alatkonten

/** Lebar dan tinggi gambar dalam piksel. */
data class UkuranGambar(val lebar: Int, val tinggi: Int)

/** Byte awal berkas yang cukup untuk membaca ukuran WebP. */
internal const val KEPALA_WEBP_BYTE = 30

/**
 * Lebar dan tinggi dari kepala berkas WebP (VP8, VP8L, atau VP8X), tanpa membuka gambarnya.
 * Null kalau isinya bukan WebP. Tata letak kepala menurut spesifikasi format WebP.
 */
fun ukuranWebp(isi: ByteArray): UkuranGambar? {
    if (isi.size < KEPALA_WEBP_BYTE || teks(isi, 0) != "RIFF" || teks(isi, 8) != "WEBP") return null
    return when (teks(isi, 12)) {
        // Diperluas: lebar-1 dan tinggi-1, masing-masing 24 bit.
        "VP8X" -> UkuranGambar(angka(isi, 24, 3) + 1, angka(isi, 27, 3) + 1)
        // Lossy: kode awal 9D 01 2A, lalu lebar dan tinggi 14 bit (2 bit atasnya untuk skala).
        "VP8 " -> if (angka(isi, 23, 3) == 0x2a019d) {
            UkuranGambar(angka(isi, 26, 2) and 0x3fff, angka(isi, 28, 2) and 0x3fff)
        } else {
            null
        }
        // Lossless: tanda 2F, lalu lebar-1 dan tinggi-1 masing-masing 14 bit.
        "VP8L" -> if (isi[20] == 0x2f.toByte()) {
            val bit = angka(isi, 21, 4)
            UkuranGambar((bit and 0x3fff) + 1, ((bit ushr 14) and 0x3fff) + 1)
        } else {
            null
        }
        else -> null
    }
}

private fun teks(isi: ByteArray, mulai: Int): String = String(isi, mulai, 4, Charsets.US_ASCII)

/** Bilangan little-endian sepanjang [panjang] byte. */
private fun angka(isi: ByteArray, mulai: Int, panjang: Int): Int =
    (0 until panjang).fold(0) { hasil, i -> hasil or ((isi[mulai + i].toInt() and 0xff) shl (8 * i)) }
