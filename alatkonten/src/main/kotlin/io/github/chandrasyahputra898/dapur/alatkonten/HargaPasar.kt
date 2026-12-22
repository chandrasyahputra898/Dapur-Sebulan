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
fun hargaPerSatuan(terendahPerKg: Int, tertinggiPerKg: Int, gramPerSatuan: Int): HargaSatuan {
    // Dihitung dengan bilangan bulat supaya tidak ada galat pecahan: persen, gram per kg, lalu Rp100.
    val pembagi = 100L * GRAM_PER_KG * PEMBULATAN_HARGA_RUPIAH
    val bawah = Math.floorDiv(kali(terendahPerKg, 100 - KELONGGARAN_HARGA_PERSEN, gramPerSatuan), pembagi)
    val atas = -Math.floorDiv(-kali(tertinggiPerKg, 100 + KELONGGARAN_HARGA_PERSEN, gramPerSatuan), pembagi)
    return HargaSatuan(
        bawah = Math.toIntExact(bawah * PEMBULATAN_HARGA_RUPIAH),
        atas = Math.toIntExact(atas * PEMBULATAN_HARGA_RUPIAH),
    )
}

private const val GRAM_PER_KG = 1_000L

/** Perkalian yang gagal kalau meluap, bukan diam-diam salah. */
private fun kali(a: Int, b: Int, c: Int): Long = Math.multiplyExact(Math.multiplyExact(a.toLong(), b.toLong()), c.toLong())
