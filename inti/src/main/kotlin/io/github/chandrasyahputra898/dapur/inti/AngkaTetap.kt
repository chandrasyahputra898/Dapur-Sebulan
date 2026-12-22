package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalTime

/**
 * Semua angka usulan PRD di satu tempat, supaya mudah diubah (PRD 13, baris "angka usulan").
 * Uang selalu bilangan bulat rupiah (HI-5).
 */
object AngkaTetap {
    /** Semua resep ditulis untuk 4 porsi (HI-1). */
    const val PORSI_RESEP: Int = 4

    /** BY-1: lama masa gratis dalam hari kalender, termasuk hari pertama. */
    const val HARI_GRATIS: Long = 21

    /** BY-3: baris "Sisa gratis" tampil kalau sisa masa gratis paling banyak sekian hari. */
    const val HARI_SISA_GRATIS_TAMPIL: Int = 3

    /** Takaran gram dan ml di Detail Resep dibulatkan ke kelipatan ini (RS-2). */
    const val KELIPATAN_TAKARAN_RESEP: Int = 5

    /** Masakan yang dimasak pada tanggal D dijeda sampai D+9, tampil lagi mulai D+10 (HI-10). */
    const val MASA_JEDA_HARI: Long = 10

    /** Nilai menu: bahan di rumah 2 poin, bahan dijual 1 poin (HI-11). */
    const val POIN_DI_RUMAH: Int = 2
    const val POIN_DIJUAL: Int = 1

    /** Biaya dibulatkan ke kelipatan ini hanya saat tampil (HI-6). */
    const val PEMBULATAN_TAMPIL_RUPIAH: Int = 500

    /** Batas uang belanja sehari di Pertanyaan Awal (AW-2). */
    const val UANG_BELANJA_MIN: Int = 5_000
    const val UANG_BELANJA_MAKS: Int = 1_000_000

    /** Uang belanja yang diketik dibulatkan turun ke kelipatan ini (AW-2). */
    const val KELIPATAN_UANG_BELANJA: Int = 500

    /** Pilihan cepat uang belanja di Pertanyaan Awal (AW-2). */
    val PILIHAN_CEPAT_UANG: List<Int> = listOf(20_000, 30_000, 40_000, 50_000)

    /** Harga yang dibetulkan ibu per satuan pasar (HG-3). */
    const val HARGA_IBU_MIN: Int = 100
    const val HARGA_IBU_MAKS: Int = 1_000_000

    /** Anggota keluarga 1 sampai 15, awalnya 4 (AW-3). */
    const val ANGGOTA_MIN: Int = 1
    const val ANGGOTA_MAKS: Int = 15
    const val ANGGOTA_AWAL: Int = 4

    /** Pengingat awalnya mati dan berbunyi pukul 15.00 kalau dinyalakan (PG-1, PG-3). */
    const val PENGINGAT_AKTIF_AWAL: Boolean = false
    val JAM_PENGINGAT_AWAL: LocalTime = LocalTime.of(15, 0)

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
