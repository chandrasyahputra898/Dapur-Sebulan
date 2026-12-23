package io.github.chandrasyahputra898.dapur.alatkonten

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Satu kesalahan di lembar kerja. [baris] kosong untuk kesalahan tab atau kolom. */
data class Kesalahan(val tab: String, val baris: Int?, val pesan: String) {
    override fun toString(): String = if (baris == null) "$tab: $pesan" else "$tab baris $baris: $pesan"
}

sealed interface HasilSusun {
    data class Berhasil(val konten: KontenLembar) : HasilSusun
    data class Gagal(val kesalahan: List<Kesalahan>) : HasilSusun
}

/**
 * Membaca tab masakan, langkah, bahan, masakan_bahan, harga_awal, dan harga_kg (boleh tidak ada)
 * menjadi isi konten.db. Semua kesalahan dikumpulkan sekaligus, bukan berhenti di yang pertama.
 * Aturan isi seperti foto wajib dan minimal dua langkah diperiksa terpisah (T-KN-1 sampai T-KN-10).
 */
fun susunKonten(lembar: LembarKerja): HasilSusun {
    val struktur = periksaStruktur(lembar)
    if (struktur.isNotEmpty()) return HasilSusun.Gagal(struktur)
    return Penyusun(lembar).susun()
}

private const val MASAKAN = "masakan"
private const val LANGKAH = "langkah"
private const val BAHAN = "bahan"
private const val MASAKAN_BAHAN = "masakan_bahan"
private const val HARGA_AWAL = "harga_awal"
private const val HARGA_KG = "harga_kg"

/**
 * Kolom wajib setiap tab, sesuai PRD 7.1. Tab harga_kg boleh tidak ada. Kolom alergen di tab bahan
 * hanya untuk pemeriksaan T-KN-7 dan tidak ditulis ke konten.db. Kolom sumber_foto wajib ada walau isinya
 * boleh kosong, supaya judul yang salah ketik tidak menghapus keterangan foto orang lain diam-diam.
 */
private val KOLOM = linkedMapOf(
    MASAKAN to listOf("id", "nama", "jenis", "waktu_menit", "pedas", "asal_daerah", "foto", "alergen", "sumber_foto"),
    LANGKAH to listOf("masakan_id", "urutan", "teks"),
    BAHAN to listOf("id", "nama", "kelompok", "satuan_dasar", "satuan_pasar", "isi_per_satuan", "bumbu_dapur", "alergen"),
    MASAKAN_BAHAN to listOf("masakan_id", "bahan_id", "jumlah", "pengganti"),
    HARGA_AWAL to listOf("bahan_id", "bawah", "atas", "sumber", "tanggal"),
    HARGA_KG to listOf("bahan_id", "terendah_per_kg", "tertinggi_per_kg", "gram_per_satuan", "sumber", "tanggal"),
)

private val JENIS = listOf("lauk", "sayur", "pelengkap")
private val SATUAN_DASAR = listOf("gram", "ml", "butir")
private val ALERGEN = listOf("telur", "kacang", "udang", "susu")
private val PEDAS = 0..3

/** Lisensi foto yang boleh dipakai di aplikasi berbayar; NC (bukan untuk dijual) dan ND (tidak boleh diubah) tidak. */
private val LISENSI_FOTO = Regex("""\bCC0\b|\bCC BY(-SA)?\b|domain publik|public domain""", RegexOption.IGNORE_CASE)
private val LISENSI_FOTO_DILARANG = Regex("""\bCC BY([- ]SA)?[- ](NC|ND)\b""", RegexOption.IGNORE_CASE)
private const val PANJANG_SUMBER_FOTO = 150
private val POLA_BULAT = Regex("""-?\d+""")
private val POLA_TANGGAL = Regex("""\d{4}-\d{2}-\d{2}""")
private val POLA_ANGKA_TANGGAL = Regex("""\d{1,6}""")

/** Hari nol angka tanggal Google Sheets dan Excel. */
private val AWAL_ANGKA_TANGGAL: LocalDate = LocalDate.of(1899, 12, 30)

private fun periksaStruktur(lembar: LembarKerja): List<Kesalahan> = buildList {
    for ((nama, kolom) in KOLOM) {
        val tab = lembar.tab[nama]
        if (tab == null) {
            if (nama != HARGA_KG) add(Kesalahan(nama, null, "tab tidak ada"))
            continue
        }
        kolom.filter { it !in tab.judul }.forEach { add(Kesalahan(nama, null, "kolom $it tidak ada")) }
    }
}

private class Penyusun(private val lembar: LembarKerja) {
    private val kesalahan = mutableListOf<Kesalahan>()

    private fun baris(tab: String): List<Baris> = lembar.tab[tab]?.baris.orEmpty()

    private fun idDi(tab: String): Set<String> = baris(tab).map { it.sel["id"].orEmpty().trim() }.toSet()

    private val idMasakan = idDi(MASAKAN)
    private val idBahan = idDi(BAHAN)

    fun susun(): HasilSusun {
        val masakan = baris(MASAKAN).let { semua ->
            val ganda = PenjagaGanda()
            val namaGanda = PenjagaGanda()
            semua.mapNotNull { masakan(Sel(MASAKAN, it), ganda, namaGanda) }
        }
        val langkah = baris(LANGKAH).let { semua -> val ganda = PenjagaGanda(); semua.mapNotNull { langkah(Sel(LANGKAH, it), ganda) } }
        val alergenBahan = mutableMapOf<String, Set<String>>()
        val bahan = baris(BAHAN).let { semua ->
            val ganda = PenjagaGanda()
            val namaGanda = PenjagaGanda()
            semua.mapNotNull { bahan(Sel(BAHAN, it), ganda, namaGanda, alergenBahan) }
        }
        val masakanBahan = baris(MASAKAN_BAHAN).let { semua ->
            val ganda = PenjagaGanda()
            semua.mapNotNull { masakanBahan(Sel(MASAKAN_BAHAN, it), ganda) }
        }
        val bahanMenurutId = bahan.associateBy { it.id }
        val tempatHarga = mutableMapOf<String, String>()
        val harga = baris(HARGA_AWAL).mapNotNull { hargaAwal(Sel(HARGA_AWAL, it), tempatHarga) } +
            baris(HARGA_KG).mapNotNull { hargaKg(Sel(HARGA_KG, it), tempatHarga, bahanMenurutId) }
        return if (kesalahan.isEmpty()) {
            HasilSusun.Berhasil(
                KontenLembar(
                    isi = IsiKontenDb(masakan, langkah, bahan, masakanBahan, harga),
                    alergenBahan = alergenBahan,
                    letakMasakan = letak(MASAKAN) { it.teks("id") },
                    letakBahan = letak(BAHAN) { it.teks("id") },
                    letakMasakanBahan = letak(MASAKAN_BAHAN) { it.teks("masakan_id") to it.teks("bahan_id") },
                    letakHarga = letak(HARGA_AWAL) { it.teks("bahan_id") } + letak(HARGA_KG) { it.teks("bahan_id") },
                ),
            )
        } else {
            HasilSusun.Gagal(kesalahan.toList())
        }
    }

    /** Letak setiap baris menurut kuncinya. Dipanggil setelah semua baris sah, jadi kuncinya unik. */
    private fun <K> letak(tab: String, kunci: (Sel) -> K): Map<K, Letak> =
        baris(tab).associate { kunci(Sel(tab, it)) to Letak(tab, it.nomor) }

    private fun masakan(sel: Sel, ganda: PenjagaGanda, namaGanda: PenjagaGanda): MasakanDb? {
        val id = sel.id(ganda)
        val nama = sel.nama(namaGanda)
        val jenis = sel.pilihan("jenis", JENIS, "lauk, sayur, atau pelengkap")
        val waktu = sel.bulat("waktu_menit")
        val pedas = sel.bulat("pedas")?.let { if (it in PEDAS) it else sel.salah("pedas harus 0 sampai 3, tertulis \"$it\"") }
        val alergen = sel.alergen()
        val sumberFoto = sel.sumberFoto()
        if (id == null || nama == null || jenis == null || waktu == null || pedas == null || alergen == null || sumberFoto == null) return null
        return MasakanDb(id, nama, jenis, waktu, pedas, sel.teks("asal_daerah"), sel.teks("foto"), alergen.joinToString(", "), sumberFoto)
    }

    private fun langkah(sel: Sel, ganda: PenjagaGanda): LangkahDb? {
        val masakanId = sel.rujukan("masakan_id", idMasakan, MASAKAN)
        val urutan = sel.bulat("urutan")
        val teks = sel.wajib("teks")
        if (masakanId == null || urutan == null || teks == null) return null
        ganda.sudahAda(masakanId to urutan, sel.nomor)?.let { return sel.salah("urutan $urutan untuk $masakanId sudah dipakai di baris $it") }
        return LangkahDb(masakanId, urutan, teks)
    }

    private fun bahan(
        sel: Sel,
        ganda: PenjagaGanda,
        namaGanda: PenjagaGanda,
        alergenBahan: MutableMap<String, Set<String>>,
    ): BahanDb? {
        val id = sel.id(ganda)
        val nama = sel.nama(namaGanda)
        val kelompok = sel.wajib("kelompok")
        val satuanDasar = sel.pilihan("satuan_dasar", SATUAN_DASAR, "gram, ml, atau butir")
        val satuanPasar = sel.wajib("satuan_pasar")
        val isi = sel.bulat("isi_per_satuan")
        val bumbuDapur = sel.centang("bumbu_dapur")
        val alergen = sel.alergen()
        if (id == null || nama == null || kelompok == null || satuanDasar == null || satuanPasar == null || isi == null ||
            bumbuDapur == null || alergen == null
        ) {
            return null
        }
        alergenBahan[id] = alergen.toSet()
        return BahanDb(id, nama, kelompok, satuanDasar, satuanPasar, isi, bumbuDapur)
    }

    private fun masakanBahan(sel: Sel, ganda: PenjagaGanda): MasakanBahanDb? {
        val masakanId = sel.rujukan("masakan_id", idMasakan, MASAKAN)
        val bahanId = sel.rujukan("bahan_id", idBahan, BAHAN)
        val jumlah = sel.bulat("jumlah")
        if (masakanId == null || bahanId == null || jumlah == null) return null
        ganda.sudahAda(masakanId to bahanId, sel.nomor)?.let { return sel.salah("bahan $bahanId untuk $masakanId sudah ada di baris $it") }
        return MasakanBahanDb(masakanId, bahanId, jumlah, sel.teks("pengganti").ifEmpty { null })
    }

    private fun hargaAwal(sel: Sel, tempatHarga: MutableMap<String, String>): HargaAwalDb? {
        val bahanId = sel.bahanHarga(tempatHarga)
        val bawah = sel.bulat("bawah")
        val atas = sel.bulat("atas")
        val sumber = sel.wajib("sumber")
        val tanggal = sel.tanggal("tanggal")
        if (bahanId == null || bawah == null || atas == null || sumber == null || tanggal == null) return null
        return HargaAwalDb(bahanId, bawah, atas, sumber, tanggal)
    }

    /** KN-5: harga per kg menjadi harga per satuan pasar. */
    private fun hargaKg(sel: Sel, tempatHarga: MutableMap<String, String>, bahan: Map<String, BahanDb>): HargaAwalDb? {
        val bahanId = sel.bahanHarga(tempatHarga)
        val terendah = sel.bulat("terendah_per_kg")
        val tertinggi = sel.bulat("tertinggi_per_kg")
        val gram = if (sel.teks("gram_per_satuan").isNotEmpty()) {
            sel.bulat("gram_per_satuan")
        } else {
            // Bahan yang barisnya salah sudah dilaporkan di tab bahan.
            bahanId?.let(bahan::get)?.let { b ->
                if (b.satuanDasar == "gram") {
                    b.isiPerSatuan
                } else {
                    sel.salah("gram_per_satuan wajib diisi karena satuan dasar ${b.id} bukan gram")
                }
            }
        }
        val sumber = sel.wajib("sumber")
        val tanggal = sel.tanggal("tanggal")
        if (bahanId == null || terendah == null || tertinggi == null || gram == null || sumber == null || tanggal == null) return null
        val harga = hargaPerSatuan(terendah, tertinggi, gram)
        return HargaAwalDb(bahanId, harga.bawah, harga.atas, sumber, tanggal)
    }

    /** Mencatat kunci yang sudah dipakai beserta nomor barisnya. */
    private class PenjagaGanda {
        private val dipakai = mutableMapOf<Any, Int>()

        /** Nomor baris pemakai pertama kalau [kunci] sudah dipakai; kalau belum, dicatat untuk [nomor]. */
        fun sudahAda(kunci: Any, nomor: Int): Int? = dipakai.putIfAbsent(kunci, nomor)
    }

    /** Pembaca sel satu baris. Setiap fungsi mengembalikan null dan mencatat kesalahan kalau isinya salah. */
    private inner class Sel(private val tab: String, private val baris: Baris) {
        val nomor: Int get() = baris.nomor

        fun salah(pesan: String): Nothing? {
            kesalahan += Kesalahan(tab, baris.nomor, pesan)
            return null
        }

        fun teks(kolom: String): String = baris.sel[kolom].orEmpty().trim()

        fun wajib(kolom: String): String? = teks(kolom).ifEmpty { return salah("$kolom kosong") }

        fun id(ganda: PenjagaGanda): String? {
            val id = wajib("id") ?: return null
            ganda.sudahAda(id, nomor)?.let { return salah("id \"$id\" sudah dipakai di baris $it") }
            return id
        }

        /**
         * Nama yang tampil ke ibu. Dua masakan atau dua bahan dengan nama yang sama tidak bisa dibedakan
         * di daftar, jadi ditolak; huruf besar kecil dan spasi ganda tidak membuat nama berbeda.
         */
        fun nama(ganda: PenjagaGanda): String? {
            val nama = wajib("nama") ?: return null
            val kunci = nama.lowercase().replace(Regex("""\s+"""), " ")
            ganda.sudahAda(kunci, nomor)?.let { return salah("nama \"$nama\" sudah dipakai di baris $it") }
            return nama
        }

        fun rujukan(kolom: String, ada: Set<String>, tabTujuan: String): String? {
            val id = wajib(kolom) ?: return null
            return if (id in ada) id else salah("$kolom \"$id\" tidak ada di tab $tabTujuan")
        }

        /** bahan_id di harga_awal atau harga_kg: harus ada di tab bahan dan hanya punya satu harga. */
        fun bahanHarga(tempatHarga: MutableMap<String, String>): String? {
            val id = rujukan("bahan_id", idBahan, BAHAN) ?: return null
            tempatHarga.putIfAbsent(id, "$tab baris $nomor")?.let { return salah("harga $id sudah ada di $it") }
            return id
        }

        fun bulat(kolom: String): Int? {
            val isi = wajib(kolom) ?: return null
            // Sel angka sudah dibaca tanpa ".0". Sel teks seperti "1.000" ditolak, jangan dibaca satu.
            val angka = if (POLA_BULAT.matches(isi)) isi.toIntOrNull() else null
            return angka ?: salah("$kolom harus bilangan bulat, tertulis \"$isi\"")
        }

        fun pilihan(kolom: String, boleh: List<String>, uraian: String): String? {
            val isi = wajib(kolom) ?: return null
            return isi.lowercase().takeIf { it in boleh } ?: salah("$kolom harus $uraian, tertulis \"$isi\"")
        }

        fun centang(kolom: String): Boolean? = when (teks(kolom).uppercase()) {
            "TRUE" -> true
            "FALSE", "" -> false
            else -> salah("$kolom harus TRUE atau FALSE, tertulis \"${teks(kolom)}\"")
        }

        /** Daftar alergen dari kolom alergen, dipisah koma, ditulis huruf kecil. Kosong kalau tidak ada. */
        fun alergen(): List<String>? {
            val daftar = teks("alergen").split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            val asing = daftar.filter { it !in ALERGEN }
            if (asing.isNotEmpty()) {
                return salah("alergen hanya boleh telur, kacang, udang, atau susu, tertulis \"${asing.joinToString(", ")}\"")
            }
            return daftar
        }

        /**
         * Kolom sumber_foto: kosong untuk foto sendiri. Foto orang lain wajib menyebut
         * lisensi yang boleh dipakai untuk dijual, karena kalimat ini yang tampil sebagai keterangan foto.
         */
        fun sumberFoto(): String? {
            val isi = teks("sumber_foto")
            if (isi.isEmpty()) return isi
            if (!LISENSI_FOTO.containsMatchIn(isi) || LISENSI_FOTO_DILARANG.containsMatchIn(isi)) {
                return salah("sumber_foto harus menyebut lisensi yang boleh dipakai untuk dijual (CC0, CC BY, CC BY-SA, atau domain publik), tertulis \"$isi\"")
            }
            return if (isi.length <= PANJANG_SUMBER_FOTO) isi else salah("sumber_foto paling panjang $PANJANG_SUMBER_FOTO huruf")
        }

        /** YYYY-MM-DD, atau angka tanggal kalau Google Sheets menyimpannya sebagai sel tanggal. */
        fun tanggal(kolom: String): LocalDate? {
            val isi = wajib(kolom) ?: return null
            val tanggal = when {
                POLA_TANGGAL.matches(isi) -> try {
                    LocalDate.parse(isi)
                } catch (_: DateTimeParseException) {
                    null
                }
                POLA_ANGKA_TANGGAL.matches(isi) -> AWAL_ANGKA_TANGGAL.plusDays(isi.toLong())
                else -> null
            }
            return tanggal ?: salah("$kolom harus YYYY-MM-DD, tertulis \"$isi\"")
        }
    }
}
