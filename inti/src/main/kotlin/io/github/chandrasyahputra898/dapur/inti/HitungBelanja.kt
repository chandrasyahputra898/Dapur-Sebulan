package io.github.chandrasyahputra898.dapur.inti

/** Satu baris daftar belanja: berapa satuan pasar yang dibeli dan biayanya. */
data class BarangBelanja(
    val bahan: BahanId,
    val jumlahBeli: Int,
    val biaya: Biaya,
)

/** Daftar belanja satu menu dan biaya totalnya. */
data class Belanja(
    val barang: List<BarangBelanja>,
    val biaya: Biaya,
)

@Suppress("UNUSED_PARAMETER")
fun hitungBelanja(
    masakan: List<MasakanId>,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
): Belanja = TODO("HI-1 sampai HI-5")
