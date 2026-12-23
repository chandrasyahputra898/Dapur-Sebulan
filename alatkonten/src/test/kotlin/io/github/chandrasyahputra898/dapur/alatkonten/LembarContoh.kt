package io.github.chandrasyahputra898.dapur.alatkonten

/** Tab dari teks: kolom dipisah "|", baris pertama data bernomor 2 seperti di Google Sheets. */
internal fun tab(judul: String, vararg baris: String): Tab {
    val kolom = judul.split("|")
    return Tab(kolom, baris.mapIndexed { i, isi -> Baris(i + 2, kolom.zip(isi.split("|")).toMap()) })
}

internal fun LembarKerja.ganti(nama: String, tabBaru: Tab) = LembarKerja(tab + (nama to tabBaru))

internal fun LembarKerja.tanpa(nama: String) = LembarKerja(tab - nama)

internal const val JUDUL_MASAKAN = "id|nama|jenis|waktu_menit|pedas|asal_daerah|foto|alergen|sumber_foto"
internal const val JUDUL_LANGKAH = "masakan_id|urutan|teks"
internal const val JUDUL_BAHAN = "id|nama|kelompok|satuan_dasar|satuan_pasar|isi_per_satuan|bumbu_dapur|alergen"
internal const val JUDUL_MASAKAN_BAHAN = "masakan_id|bahan_id|jumlah|pengganti"
internal const val JUDUL_HARGA_AWAL = "bahan_id|bawah|atas|sumber|tanggal"
internal const val JUDUL_HARGA_KG = "bahan_id|terendah_per_kg|tertinggi_per_kg|gram_per_satuan|sumber|tanggal"

internal val BARIS_MASAKAN = arrayOf(
    "L1|Tongkol balado|lauk|30|2|Sumatera Barat|L1.webp|",
    "L3|Telur bumbu merah|lauk|25|2|Jawa Timur|L3.webp|Telur",
    "S1|Tumis kangkung|sayur|15|1|DKI Jakarta|S1.webp|",
)
internal val BARIS_LANGKAH = arrayOf(
    "L1|1|Goreng tongkol.",
    "L1|2|Masak dengan sambal.",
    "L3|1|Rebus telur.",
    "L3|2|Masak dengan bumbu merah.",
    "S1|1|Tumis kangkung.",
    "S1|2|Beri garam.",
)
internal val BARIS_BAHAN = arrayOf(
    "tongkol|Tongkol|Lauk|gram|1/4 kg|250|FALSE|",
    "telur|Telur|Lauk|butir|1/4 kg|4|FALSE|telur",
    "kangkung|Kangkung|Sayur|gram|ikat|200|FALSE|",
    "garam|Garam|Bumbu dapur|gram|bungkus|250|TRUE|",
)
internal val BARIS_MASAKAN_BAHAN = arrayOf("L1|tongkol|500|ikan kembung", "L1|garam|5|", "L3|telur|4|", "S1|kangkung|400|bayam")
internal val BARIS_HARGA_AWAL = arrayOf("kangkung|2500|3000|Survei pasar|2026-12-20")

/** 46363 adalah 7 Desember 2026 sebagai angka tanggal Google Sheets. */
internal val BARIS_HARGA_KG = arrayOf(
    "tongkol|39792|39792||SISP Kemendag|46363",
    "telur|27149|29000|250|Info Pangan Jakarta, PIHPS BI, SISP Kemendag|2026-12-19",
)

/** Lembar kerja kecil yang sah, ditambah tab lain yang harus diabaikan. */
internal fun lembarSah() = LembarKerja(
    mapOf(
        "petunjuk" to tab("Lembar kerja konten", "Isi saat ini: data uji"),
        "masakan" to tab(JUDUL_MASAKAN, *BARIS_MASAKAN),
        "langkah" to tab(JUDUL_LANGKAH, *BARIS_LANGKAH),
        "bahan" to tab(JUDUL_BAHAN, *BARIS_BAHAN),
        "masakan_bahan" to tab(JUDUL_MASAKAN_BAHAN, *BARIS_MASAKAN_BAHAN),
        "harga_awal" to tab(JUDUL_HARGA_AWAL, *BARIS_HARGA_AWAL),
        "harga_kg" to tab(JUDUL_HARGA_KG, *BARIS_HARGA_KG),
    ),
)

/** Kepala berkas WebP VP8X (gambar diperluas) dengan lebar dan tinggi tertentu, diisi sampai [ukuranByte]. */
internal fun webpVp8x(lebar: Int, tinggi: Int, ukuranByte: Int = 64): ByteArray =
    kepalaWebp("VP8X", ukuranByte).also { b ->
        tulisLe(b, 24, lebar - 1, 3)
        tulisLe(b, 27, tinggi - 1, 3)
    }

/** Kepala berkas WebP VP8 (lossy): kode awal 9D 01 2A lalu lebar dan tinggi 14 bit. */
internal fun webpVp8(lebar: Int, tinggi: Int): ByteArray =
    kepalaWebp("VP8 ", 64).also { b ->
        b[23] = 0x9d.toByte()
        b[24] = 0x01
        b[25] = 0x2a
        tulisLe(b, 26, lebar, 2)
        tulisLe(b, 28, tinggi, 2)
    }

/** Kepala berkas WebP VP8L (lossless): tanda 2F lalu lebar-1 dan tinggi-1 masing-masing 14 bit. */
internal fun webpVp8l(lebar: Int, tinggi: Int): ByteArray =
    kepalaWebp("VP8L", 64).also { b ->
        b[20] = 0x2f
        tulisLe(b, 21, (lebar - 1) or ((tinggi - 1) shl 14), 4)
    }

private fun kepalaWebp(jenis: String, ukuranByte: Int): ByteArray =
    ByteArray(ukuranByte).also { b ->
        "RIFF".toByteArray().copyInto(b, 0)
        tulisLe(b, 4, ukuranByte - 8, 4)
        "WEBP".toByteArray().copyInto(b, 8)
        jenis.toByteArray().copyInto(b, 12)
        tulisLe(b, 16, ukuranByte - 20, 4)
    }

private fun tulisLe(b: ByteArray, mulai: Int, nilai: Int, panjang: Int) {
    for (i in 0 until panjang) b[mulai + i] = (nilai ushr (8 * i)).toByte()
}
