package io.github.chandrasyahputra898.dapur.alatkonten

/** Kelonggaran harga per kg (KN-5). Usulan 10%, disimpan sebagai angka tetap. */
const val KELONGGARAN_HARGA_PERSEN = 10

/** Harga per satuan pasar dibulatkan ke kelipatan Rp100 (KN-5). */
const val PEMBULATAN_HARGA_RUPIAH = 100

/** Harga satu satuan pasar dalam rupiah bulat. */
data class HargaSatuan(val bawah: Int, val atas: Int)

/**
 * KN-5: harga per kg menjadi harga per satuan pasar.
 * Bawah = terendah x 0,9 x berat satuan, dibulatkan turun ke Rp100.
 * Atas = tertinggi x 1,1 x berat satuan, dibulatkan naik ke Rp100.
 */
fun hargaPerSatuan(terendahPerKg: Int, tertinggiPerKg: Int, gramPerSatuan: Int): HargaSatuan =
    TODO("KN-5 belum dibuat (tugas 49)")
