package io.github.chandrasyahputra898.dapur.inti

/**
 * SM-2: tautan `http` atau `https` pertama di [teks] yang dibagikan, tanpa tanda baca penutup
 * kalimat di ujungnya; null kalau tidak ada.
 */
fun ambilTautan(teks: String): String? = TODO()

/**
 * SM-3: judul simpanan. Isian ibu lebih dulu; kalau kosong, judul dari aplikasi pengirim (kecuali
 * isinya tautan itu sendiri); kalau tidak ada juga, nama situs [tautan] tanpa "www." atau "m.".
 */
fun judulSimpanan(isianIbu: String?, judulPengirim: String?, tautan: String): String = TODO()
