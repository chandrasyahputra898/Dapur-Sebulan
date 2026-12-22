package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/**
 * Data uji PRD bagian 15. Harga dan takaran ini hanya untuk tes, bukan harga pasar.
 *
 * Lampiran tidak menyebut takaran bumbu dapur; diisi 10 sebagai pengisi karena bumbu dapur
 * tidak pernah dihitung (HI-4), tetapi tetap harus ada supaya HI-7 (misalnya kecap tidak doyan)
 * bisa diuji.
 */
object LampiranUji {
    // Bahan berbayar
    val TONGKOL = BahanId("tongkol")
    val AYAM = BahanId("ayam")
    val TELUR = BahanId("telur")
    val TEMPE = BahanId("tempe")
    val TAHU = BahanId("tahu")
    val KANGKUNG = BahanId("kangkung")
    val BAYAM = BahanId("bayam")
    val WORTEL = BahanId("wortel")
    val CABAI_MERAH = BahanId("cabai_merah")

    // Bumbu dapur
    val BAWANG_MERAH = BahanId("bawang_merah")
    val BAWANG_PUTIH = BahanId("bawang_putih")
    val MINYAK = BahanId("minyak")
    val KECAP = BahanId("kecap")
    val GARAM = BahanId("garam")

    // Masakan
    val L1 = MasakanId("L1")
    val L2 = MasakanId("L2")
    val L3 = MasakanId("L3")
    val L4 = MasakanId("L4")
    val S1 = MasakanId("S1")
    val S2 = MasakanId("S2")
    val S3 = MasakanId("S3")
    val P1 = MasakanId("P1")

    /** Tanggal bawaan skenario PRD 4.6. */
    val TANGGAL: LocalDate = LocalDate.of(2027, 2, 1)

    /** Jumlah anggota bawaan skenario PRD 4.6. */
    const val ANGGOTA: Int = 4

    private const val PENGISI_BUMBU = 10

    private fun bumbu(vararg id: String): List<BahanResep> = id.map { BahanResep(BahanId(it), PENGISI_BUMBU) }

    val bahan: List<Bahan> = listOf(
        Bahan(TONGKOL, "Tongkol", isiPerSatuan = 250, bumbuDapur = false, KelompokBahan.LAUK, "1/4 kg"),
        Bahan(AYAM, "Ayam", isiPerSatuan = 250, bumbuDapur = false, KelompokBahan.LAUK, "1/4 kg"),
        Bahan(TELUR, "Telur", isiPerSatuan = 1, bumbuDapur = false, KelompokBahan.LAUK, "butir"),
        Bahan(TEMPE, "Tempe", isiPerSatuan = 300, bumbuDapur = false, KelompokBahan.LAUK, "papan"),
        Bahan(TAHU, "Tahu", isiPerSatuan = 5, bumbuDapur = false, KelompokBahan.LAUK, "bungkus"),
        Bahan(KANGKUNG, "Kangkung", isiPerSatuan = 200, bumbuDapur = false, KelompokBahan.SAYUR, "ikat"),
        Bahan(BAYAM, "Bayam", isiPerSatuan = 200, bumbuDapur = false, KelompokBahan.SAYUR, "ikat"),
        Bahan(WORTEL, "Wortel", isiPerSatuan = 250, bumbuDapur = false, KelompokBahan.SAYUR, "1/4 kg"),
        Bahan(CABAI_MERAH, "Cabai merah", isiPerSatuan = 100, bumbuDapur = false, KelompokBahan.BUMBU_SEGAR, "ons"),
        Bahan(BAWANG_MERAH, "Bawang merah", isiPerSatuan = 250, bumbuDapur = true, KelompokBahan.LAINNYA, "1/4 kg"),
        Bahan(BAWANG_PUTIH, "Bawang putih", isiPerSatuan = 250, bumbuDapur = true, KelompokBahan.LAINNYA, "1/4 kg"),
        Bahan(MINYAK, "Minyak", isiPerSatuan = 1000, bumbuDapur = true, KelompokBahan.LAINNYA, "liter"),
        Bahan(KECAP, "Kecap manis", isiPerSatuan = 220, bumbuDapur = true, KelompokBahan.LAINNYA, "botol"),
        Bahan(GARAM, "Garam", isiPerSatuan = 250, bumbuDapur = true, KelompokBahan.LAINNYA, "bungkus"),
    )

    val masakan: List<Masakan> = listOf(
        Masakan(
            L1, "Tongkol balado", JenisMasakan.LAUK,
            listOf(BahanResep(TONGKOL, 500), BahanResep(CABAI_MERAH, 100)) +
                bumbu("bawang_merah", "bawang_putih", "minyak"),
        ),
        Masakan(
            L2, "Tempe orek", JenisMasakan.LAUK,
            listOf(BahanResep(TEMPE, 300), BahanResep(CABAI_MERAH, 50)) +
                bumbu("bawang_merah", "kecap", "minyak"),
        ),
        Masakan(
            L3, "Telur bumbu merah", JenisMasakan.LAUK,
            listOf(BahanResep(TELUR, 4), BahanResep(CABAI_MERAH, 100)) +
                bumbu("bawang_merah", "minyak"),
        ),
        Masakan(
            L4, "Ayam kecap", JenisMasakan.LAUK,
            listOf(BahanResep(AYAM, 750)) + bumbu("bawang_putih", "kecap"),
        ),
        Masakan(
            S1, "Tumis kangkung", JenisMasakan.SAYUR,
            listOf(BahanResep(KANGKUNG, 400), BahanResep(CABAI_MERAH, 50)) +
                bumbu("bawang_putih", "minyak"),
        ),
        Masakan(
            S2, "Bening bayam", JenisMasakan.SAYUR,
            listOf(BahanResep(BAYAM, 400)) + bumbu("bawang_merah", "garam"),
        ),
        Masakan(
            S3, "Sop wortel", JenisMasakan.SAYUR,
            listOf(BahanResep(WORTEL, 500)) + bumbu("bawang_putih", "garam"),
        ),
        Masakan(
            P1, "Tahu goreng", JenisMasakan.PELENGKAP,
            listOf(BahanResep(TAHU, 5)) + bumbu("minyak", "garam"),
        ),
    )

    val konten: Konten = Konten(masakan, bahan)

    val harga: DaftarHarga = DaftarHarga(
        mapOf(
            TONGKOL to Harga(9_000, 11_000),
            AYAM to Harga(9_500, 11_000),
            TELUR to Harga(2_000, 2_500),
            TEMPE to Harga(5_000, 6_000),
            TAHU to Harga(4_000, 5_000),
            KANGKUNG to Harga(2_500, 3_000),
            BAYAM to Harga(2_500, 3_500),
            WORTEL to Harga(3_500, 4_500),
            CABAI_MERAH to Harga(4_000, 6_000),
        ),
    )

    /** Seri diputuskan menurut urutan kode: L1 lebih dulu dari L2, lalu S1 dari S2 (PRD 4.6). */
    val urutanMenurutKode: PengurutSeri = PengurutSeri(listOf(L1, L2, L3, L4, S1, S2, S3, P1))
}
