package io.github.chandrasyahputra898.dapur.inti

/**
 * SM-2: tautan `http` atau `https` pertama di [teks] yang dibagikan, tanpa tanda baca penutup
 * kalimat di ujungnya; null kalau tidak ada.
 */
fun ambilTautan(teks: String): String? =
    CALON_TAUTAN.findAll(teks).map { buangTandaBacaAkhir(it.value) }.firstOrNull { namaHost(it) != null }

/** Skema http atau https yang tidak menempel pada huruf atau angka di depannya. */
private val CALON_TAUTAN = Regex("""(?<![\p{L}\p{N}])https?://\S+""", RegexOption.IGNORE_CASE)

private const val TANDA_BACA_AKHIR = ".,;:!?'\"”’»>]}"

/** Tanda baca di ujung tautan biasanya milik kalimat; kurung tutup ikut kalau ada pasangannya. */
private fun buangTandaBacaAkhir(calon: String): String {
    var s = calon
    while (s.isNotEmpty()) {
        val akhir = s.last()
        val buang = akhir in TANDA_BACA_AKHIR || (akhir == ')' && s.count { it == ')' } > s.count { it == '(' })
        if (!buang) break
        s = s.dropLast(1)
    }
    return s
}

/** Nama host [tautan] dalam huruf kecil tanpa nama pengguna dan port; null kalau tidak berisi huruf atau angka. */
private fun namaHost(tautan: String): String? {
    val sisa = tautan.substringAfter("://", "")
    val host = sisa.takeWhile { it !in "/?#" }.substringAfterLast('@').substringBefore(':').lowercase()
    return host.takeIf { h -> h.any { it.isLetterOrDigit() } }
}

/**
 * SM-3: judul simpanan. Isian ibu lebih dulu; kalau kosong, judul dari aplikasi pengirim (kecuali
 * isinya tautan itu sendiri); kalau tidak ada juga, nama situs [tautan] tanpa "www." atau "m.".
 */
fun judulSimpanan(isianIbu: String?, judulPengirim: String?, tautan: String): String {
    isianIbu?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
    judulPengirim?.trim()?.takeIf { it.isNotEmpty() && !it.contains(tautan, ignoreCase = true) }?.let { return it }
    val host = namaHost(tautan) ?: return tautan
    return host.removePrefix("www.").removePrefix("m.")
}
