package io.github.chandrasyahputra898.dapur.inti

/**
 * Teks biaya untuk layar (HI-6): bawah dibulatkan turun dan atas dibulatkan naik ke kelipatan
 * [AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH]. Kalau hasilnya sama, cukup satu angka.
 * Pembulatan ini hanya untuk tampil; perhitungan tetap memakai angka asli.
 */
fun tampilkanBiaya(biaya: Biaya): String {
    val bawah = bulatkanBawahTampil(biaya.bawah)
    val atas = bulatkanAtasTampil(biaya.atas)
    return if (bawah == atas) tulisRupiah(bawah) else "${tulisRupiah(bawah)} - ${tulisRupiah(atas)}"
}

/** Biaya bawah untuk tampil: dibulatkan turun ke kelipatan [AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH]. */
internal fun bulatkanBawahTampil(rupiah: Int): Int =
    rupiah / AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH * AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH

/** Batas atas untuk tampil: dibulatkan naik ke kelipatan [AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH]. */
internal fun bulatkanAtasTampil(rupiah: Int): Int =
    (rupiah + AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH - 1) / AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH *
        AngkaTetap.PEMBULATAN_TAMPIL_RUPIAH

/** "Rp15.000": titik sebagai pemisah ribuan, tanpa bergantung pada locale ponsel. */
fun tulisRupiah(nilai: Int): String = "Rp" + nilai.toString().reversed().chunked(3).joinToString(".").reversed()

/**
 * Harga yang dibetulkan ibu menjadi harga bawah dan atas sekaligus (HG-2) dan selalu menang
 * atas harga awal (HG-4).
 */
fun DaftarHarga.denganHargaIbu(hargaIbu: Map<BahanId, Int>): DaftarHarga =
    DaftarHarga(harga + hargaIbu.mapValues { (_, nilai) -> Harga(bawah = nilai, atas = nilai) })

/** HG-3: harga yang dibetulkan ibu harus Rp100 sampai Rp1.000.000 per satuan pasar. */
fun hargaIbuSah(rupiah: Int): Boolean = rupiah in AngkaTetap.HARGA_IBU_MIN..AngkaTetap.HARGA_IBU_MAKS

/** "Desember 2026": bulan dan tahun data harga (HG-5), tanpa bergantung pada locale ponsel. */
fun tulisBulanTahun(tanggal: java.time.LocalDate): String = "${NAMA_BULAN[tanggal.monthValue - 1]} ${tanggal.year}"

private val NAMA_BULAN = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)
