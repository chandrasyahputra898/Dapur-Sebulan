package io.github.chandrasyahputra898.dapur.inti

/**
 * Teks biaya untuk layar (HI-6): bawah dibulatkan turun dan atas dibulatkan naik ke kelipatan
 * [AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH]. Kalau hasilnya sama, cukup satu angka.
 * Pembulatan ini hanya untuk tampil; perhitungan tetap memakai angka asli.
 */
fun tampilkanBiaya(biaya: Biaya): String {
    val kelipatan = AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH
    val bawah = biaya.bawah / kelipatan * kelipatan
    val atas = (biaya.atas + kelipatan - 1) / kelipatan * kelipatan
    return if (bawah == atas) rupiah(bawah) else "${rupiah(bawah)} - ${rupiah(atas)}"
}

/** "Rp15.000": titik sebagai pemisah ribuan, tanpa bergantung pada locale ponsel. */
private fun rupiah(nilai: Int): String = "Rp" + nilai.toString().reversed().chunked(3).joinToString(".").reversed()

/**
 * Harga yang dibetulkan ibu menjadi harga bawah dan atas sekaligus (HG-2) dan selalu menang
 * atas harga awal (HG-4).
 */
fun DaftarHarga.denganHargaIbu(hargaIbu: Map<BahanId, Int>): DaftarHarga =
    DaftarHarga(harga + hargaIbu.mapValues { (_, nilai) -> Harga(bawah = nilai, atas = nilai) })
