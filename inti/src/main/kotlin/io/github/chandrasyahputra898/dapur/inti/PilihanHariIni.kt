package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** Satu menu yang disimpan untuk hari ini (HI-19): lauk + sayur, boleh ditambah pelengkap. */
data class Menu(
    val lauk: MasakanId,
    val sayur: MasakanId,
    val pelengkap: MasakanId? = null,
)

/**
 * Urutan pemutus seri di produksi (HI-16): urutan acak semua masakan yang ditentukan dari
 * [tanggal] dan [putaran] (berapa kali Ganti ditekan hari itu). Masukan yang sama selalu memberi
 * urutan yang sama, apa pun urutan masakan di konten.
 */
fun urutanSeri(tanggal: LocalDate, putaran: Int, konten: Konten): PengurutSeri = TODO("Hari Ini belum dibuat (tugas 55)")

/**
 * Kartu Hari Ini dari menu yang sudah tersimpan untuk hari ini (HI-19): menunya tidak disusun
 * ulang, hanya biayanya dihitung dengan harga dan centang saat ini, lalu label "Paling hemat"
 * diberikan lagi (HI-18). Tiga menu berarti LENGKAP, kurang dari itu SEBAGIAN.
 */
fun pilihanDariSimpanan(
    menu: List<Menu>,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
): HasilPilihan = TODO("Hari Ini belum dibuat (tugas 55)")
