package io.github.chandrasyahputra898.dapur

/**
 * Isian yang diganti saat rilis, di satu tempat (BY-6). Kontak bantuan masih alamat contoh (PRD 13)
 * sampai pemilik menetapkannya (tugas 25). Tautan beli masih halaman depan lynk.id sampai halaman
 * produk pemilik dibuat (tugas Persiapan pemilik).
 */
internal object InfoRilis {
    /** Alamat contoh yang tidak bisa menerima email; ganti dengan kontak bantuan pemilik sebelum rilis. */
    const val KONTAK_BANTUAN = "bantuan@dapursebulan.example"

    /** Halaman pembelian di lynk.id yang dibuka tombol Beli (BY-5); ganti dengan halaman produk pemilik. */
    const val TAUTAN_BELI = "https://lynk.id/"

    /** Tulisan harga di Hari Ini dan layar Beli; harga yang berlaku tetap yang di halaman pembelian (BY-6). */
    const val HARGA = "Rp15.000"
}
