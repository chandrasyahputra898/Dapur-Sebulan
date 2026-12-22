package io.github.chandrasyahputra898.dapur.inti

import java.security.MessageDigest
import java.time.LocalDate
import java.time.YearMonth

/** BY-7: huruf yang dipakai kode aktivasi, A-Z tanpa I dan O, lalu angka 2-9. */
const val HURUF_KODE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

/** BY-7: panjang kode tanpa tanda hubung, ditulis dalam tiga kelompok empat karakter. */
const val PANJANG_KODE = 12

/**
 * BY-9: semua kode yang mungkin dimaksud dari [masukan], dalam bentuk `XXXX-XXXX-XXXX`, yang paling
 * mungkin lebih dulu. Huruf kecil, spasi, dan tanda hubung tidak berpengaruh; dari pesan utuh diambil
 * bagian berpola kode menurut batas kata. Kosong kalau tidak ada.
 */
fun calonKode(masukan: String): List<String> {
    // Seluruh ketikan tanpa spasi dan tanda hubung, seperti "kp rt-7mxq 4wne".
    val utuh = masukan.filterNot { it.isWhitespace() || it == '-' }.uppercase()
    val dariPesan = mutableListOf<MatchResult>()
    // Dicoba dari setiap awal kata, supaya kata biasa yang mirip kode tidak menelan kode sebenarnya.
    masukan.indices.filter { i -> masukan[i].isLetterOrDigit() && (i == 0 || !masukan[i - 1].isLetterOrDigit()) }
        .forEach { i -> POLA_KODE.matchAt(masukan, i)?.let(dariPesan::add) }
    // Kode dikirim dengan huruf besar, jadi yang ditulis huruf besar didahulukan.
    val berurut = dariPesan.sortedBy { m -> if (m.value == m.value.uppercase()) 0 else 1 }
    return (listOf(utuh).filter(::bentukKode) + berurut.map { it.groupValues.drop(1).joinToString("").uppercase() })
        .distinct()
        .map { it.chunked(PANJANG_KODE / 3).joinToString("-") }
}

private fun bentukKode(teks: String) = teks.length == PANJANG_KODE && teks.all { it in HURUF_KODE }

/** Tiga kelompok empat karakter kode, dipisah paling banyak satu spasi atau tanda hubung, utuh satu kata. */
private val POLA_KODE = run {
    val k = "[${HURUF_KODE}${HURUF_KODE.lowercase().filter { it.isLetter() }}]{4}"
    Regex("($k)[\\s-]?($k)[\\s-]?($k)(?![\\p{L}\\p{N}])")
}

/** BY-9: kode yang paling mungkin dimaksud dari [masukan], atau null. */
fun ambilKode(masukan: String): String? = calonKode(masukan).firstOrNull()

/** BY-10: satu baris tabel kode_aktivasi di konten.db: sidik SHA-256 kode dan masa berlakunya. */
data class SidikKode(val sidik: String, val berlakuDari: LocalDate, val berlakuSampai: LocalDate)

/** BY-10: sidik SHA-256 (heksadesimal huruf kecil) dari 12 karakter kode tanpa tanda hubung. */
fun sidikKode(kode: String): String {
    val polos = kode.filterNot { it.isWhitespace() || it == '-' }.uppercase()
    return MessageDigest.getInstance("SHA-256").digest(polos.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}

/** BY-8: kode bulan [bulan] berlaku sejak tanggal 1 bulan itu sampai hari terakhir bulan berikutnya. */
fun masaKode(bulan: YearMonth, sidik: String): SidikKode =
    SidikKode(sidik, bulan.atDay(1), bulan.plusMonths(1).atEndOfMonth())

/** Hasil memeriksa kode yang dimasukkan (BY-8, BY-11, PRD 3). */
sealed interface HasilKode {
    data class Diterima(val sidik: String) : HasilKode
    data object Salah : HasilKode
    data object Lewat : HasilKode
    data object TanggalTerlaluAwal : HasilKode
}

/**
 * BY-8, BY-10, dan BY-11: mencocokkan semua [calonKode] dari [masukan] dengan [daftar] sidik, dan
 * memeriksa masa berlakunya dengan [hariIni] apa adanya (tanggal HP, bukan aturan BY-2).
 */
fun periksaKode(masukan: String, daftar: List<SidikKode>, hariIni: LocalDate): HasilKode {
    val sidik = calonKode(masukan).map(::sidikKode).toSet()
    val cocok = daftar.filter { it.sidik in sidik }
    cocok.firstOrNull { hariIni >= it.berlakuDari && hariIni <= it.berlakuSampai }?.let { return HasilKode.Diterima(it.sidik) }
    return when {
        cocok.isEmpty() -> HasilKode.Salah
        cocok.any { hariIni < it.berlakuDari } -> HasilKode.TanggalTerlaluAwal
        else -> HasilKode.Lewat
    }
}
