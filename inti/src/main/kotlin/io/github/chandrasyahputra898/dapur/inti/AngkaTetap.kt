package io.github.chandrasyahputra898.dapur.inti

/**
 * Semua angka usulan PRD di satu tempat, supaya mudah diubah (PRD 13, baris "angka usulan").
 * Uang selalu bilangan bulat rupiah (HI-5).
 */
object AngkaTetap {
    /** Semua resep ditulis untuk 4 porsi (HI-1). */
    const val PORSI_RESEP: Int = 4

    /** Masakan yang dimasak pada tanggal D dijeda sampai D+9, tampil lagi mulai D+10 (HI-10). */
    const val MASA_JEDA_HARI: Long = 10

    /** Nilai menu: bahan di rumah 2 poin, bahan dijual 1 poin (HI-11). */
    const val POIN_DI_RUMAH: Int = 2
    const val POIN_DIJUAL: Int = 1

    /** Biaya dibulatkan ke kelipatan ini hanya saat tampil (HI-6). */
    const val PEMBULATAN_TAMPIL_RUPIAH: Int = 500

    /** Jumlah pilihan yang disusun untuk satu hari. */
    const val JUMLAH_PILIHAN: Int = 3

    /**
     * Usulan daftar bumbu dapur: dianggap selalu ada, tidak dihitung biayanya (istilah 4.1, HI-4).
     * Alat konten memakai daftar ini untuk mengisi kolom bumbu_dapur; aturan membaca tanda
     * [Bahan.bumbuDapur] dari konten.
     */
    val BUMBU_DAPUR_USULAN: Set<BahanId> = setOf(
        "bawang_merah", "bawang_putih", "minyak", "kecap", "garam", "gula", "gula_merah",
        "merica", "ketumbar", "kunyit", "jahe", "lengkuas", "kemiri", "serai", "daun_salam",
        "daun_jeruk", "terasi",
    ).map(::BahanId).toSet()
}
