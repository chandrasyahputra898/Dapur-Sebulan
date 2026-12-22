package io.github.chandrasyahputra898.dapur.alatkonten

/** Lebar dan tinggi gambar dalam piksel. */
data class UkuranGambar(val lebar: Int, val tinggi: Int)

/**
 * Lebar dan tinggi dari kepala berkas WebP (VP8, VP8L, atau VP8X), tanpa membuka gambarnya.
 * Null kalau isinya bukan WebP.
 */
fun ukuranWebp(isi: ByteArray): UkuranGambar? = TODO("Baca ukuran WebP belum dibuat (tugas 50)")
