package io.github.chandrasyahputra898.dapur.inti

/** BY-7: huruf yang dipakai kode aktivasi, A-Z tanpa I dan O, lalu angka 2-9. */
const val HURUF_KODE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

/** BY-7: panjang kode tanpa tanda hubung, ditulis dalam tiga kelompok empat karakter. */
const val PANJANG_KODE = 12

/**
 * BY-9: semua kode yang mungkin dimaksud dari [masukan], dalam bentuk `XXXX-XXXX-XXXX`, yang paling
 * mungkin lebih dulu. Huruf kecil, spasi, dan tanda hubung tidak berpengaruh; dari pesan utuh diambil
 * bagian berpola kode menurut batas kata. Kosong kalau tidak ada.
 */
fun calonKode(masukan: String): List<String> = TODO()

/** BY-9: kode yang paling mungkin dimaksud dari [masukan], atau null. */
fun ambilKode(masukan: String): String? = calonKode(masukan).firstOrNull()
