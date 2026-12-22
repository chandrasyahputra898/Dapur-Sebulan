package io.github.chandrasyahputra898.dapur.alatrilis

/** Domain yang tidak pernah bisa menerima pesan (RFC 2606, RFC 6761). */
private val DOMAIN_CONTOH = Regex("""(^|\.)(example|invalid|test|localhost)$""")
private val POLA_EMAIL = Regex("""[^@\s]+@([^@\s]+\.[^@\s]+)""")
private val POLA_TAUTAN_KONTAK = Regex("""https://\S+""")
private val POLA_PRODUK_LYNK = Regex("""https?://lynk\.id/\S+""")

/** Isi `const val NAMA = "..."` di sumber Kotlin, atau null kalau tidak ada. */
private fun konstanta(sumber: String, nama: String): String? =
    Regex("""const\s+val\s+$nama\s*=\s*"([^"]*)"""").find(sumber)?.groupValues?.get(1)

/**
 * BY-6, PRD 13: temuan kalau isian rilis di InfoRilis.kt belum siap dibagikan. KONTAK_BANTUAN harus
 * alamat email atau tautan https yang bisa dihubungi, bukan alamat contoh; TAUTAN_BELI harus halaman
 * produk lynk.id, bukan halaman depannya. Kosong kalau siap dirilis.
 */
fun periksaInfoRilis(sumber: String): List<String> = buildList {
    val kontak = konstanta(sumber, "KONTAK_BANTUAN")
    val domain = kontak?.let { POLA_EMAIL.matchEntire(it)?.groupValues?.get(1)?.lowercase() }
    when {
        kontak == null -> add("[BY-6] KONTAK_BANTUAN tidak ditemukan di InfoRilis.kt")
        domain != null && DOMAIN_CONTOH.containsMatchIn(domain) ->
            add("[BY-6] KONTAK_BANTUAN masih alamat contoh \"$kontak\"; ganti dengan kontak bantuan pemilik (tugas 25)")
        domain == null && !POLA_TAUTAN_KONTAK.matches(kontak) ->
            add("[BY-6] KONTAK_BANTUAN \"$kontak\" bukan alamat email atau tautan https")
    }
    val tautan = konstanta(sumber, "TAUTAN_BELI")
    when {
        tautan == null -> add("[BY-6] TAUTAN_BELI tidak ditemukan di InfoRilis.kt")
        !POLA_PRODUK_LYNK.matches(tautan) ->
            add("[BY-6] TAUTAN_BELI \"$tautan\" belum halaman produk lynk.id; isi dengan halaman produk pemilik (tugas 115)")
    }
}
