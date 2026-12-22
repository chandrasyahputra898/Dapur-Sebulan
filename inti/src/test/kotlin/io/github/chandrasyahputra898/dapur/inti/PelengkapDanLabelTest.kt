package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TEMPE
import org.junit.Assert.assertEquals
import org.junit.Test

/** HI-17 (pelengkap) dan HI-18 (label Paling hemat). */
class PelengkapDanLabelTest {

    /** Pelengkap kedua khusus tes ini: tempe goreng, supaya ada dua pelengkap untuk dibandingkan. */
    private val p2 = Masakan(
        MasakanId("P2"), "Tempe goreng", JenisMasakan.PELENGKAP,
        listOf(BahanResep(TEMPE, 300), BahanResep(LampiranUji.MINYAK, 10)),
    )
    private val kontenDuaPelengkap = LampiranUji.konten.copy(masakan = LampiranUji.masakan + p2)

    private fun pasangan(lauk: MasakanId, sayur: MasakanId, konten: Konten = LampiranUji.konten) = Pasangan(
        lauk = lauk,
        sayur = sayur,
        biaya = hitungBelanja(listOf(lauk, sayur), LampiranUji.ANGGOTA, konten, LampiranUji.harga, emptySet()).biaya,
        kelompok = Kelompok.BELUM_TAMPIL,
        dimasakTerakhir = null,
    )

    private fun tambah(
        uangBelanja: Int,
        konten: Konten = LampiranUji.konten,
        tersedia: BahanTersedia = BahanTersedia(),
    ): List<MasakanId?> = tambahPelengkap(
        pasangan = listOf(pasangan(L2, S1, konten), pasangan(L1, S2, konten), pasangan(L3, S3, konten)),
        pelengkap = konten.masakan.filter { it.jenis == JenisMasakan.PELENGKAP },
        uangBelanja = uangBelanja,
        anggota = LampiranUji.ANGGOTA,
        konten = konten,
        harga = LampiranUji.harga,
        tersedia = tersedia,
        urutan = LampiranUji.urutanMenurutKode,
    ).map { it.pelengkap }

    private fun kartu(atas: Int) = Pilihan(L1, S1, pelengkap = null, Biaya(atas, atas), palingHemat = false)

    // HI-17

    @Test
    fun `HI-17 pilihan pertama tidak diberi pelengkap walaupun uangnya cukup`() {
        assertEquals(null, tambah(uangBelanja = 100_000).first())
    }

    @Test
    fun `HI-17 pelengkap untuk pilihan kedua dulu lalu ketiga dan tidak boleh sama`() {
        assertEquals(listOf(null, P1, null), tambah(uangBelanja = 100_000))
    }

    @Test
    fun `HI-17 pelengkap hanya ditambahkan kalau batas atas totalnya masih cukup`() {
        // L1+S2 35.000 dan L3+S3 25.000; ditambah tahu 5.000 menjadi 40.000 dan 30.000.
        assertEquals(listOf(null, null, P1), tambah(uangBelanja = 39_999))
    }

    @Test
    fun `HI-17 dan T-HI-P1 batas atas dengan pelengkap dibandingkan setelah dibulatkan`() {
        // Tahu dari ibu 4.200: L1+S2+P1 batas atas asli 39.200 tampil 39.500, melebihi uang 39.300.
        val hasil = tambahPelengkap(
            pasangan = listOf(pasangan(L2, S1), pasangan(L1, S2)),
            pelengkap = LampiranUji.konten.masakan.filter { it.jenis == JenisMasakan.PELENGKAP },
            uangBelanja = 39_300,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga.denganHargaIbu(mapOf(LampiranUji.TAHU to 4_200)),
            tersedia = BahanTersedia(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(listOf(null, null), hasil.map { it.pelengkap })
    }

    @Test
    fun `HI-17 pelengkap dengan nilai menu tertinggi didahulukan`() {
        val hasil = tambah(
            uangBelanja = 100_000,
            konten = kontenDuaPelengkap,
            tersedia = BahanTersedia(dijual = setOf(TEMPE)),
        )

        assertEquals(listOf(null, p2.id, P1), hasil)
    }

    @Test
    fun `HI-17 biaya pilihan ikut pelengkapnya`() {
        val hasil = tambahPelengkap(
            pasangan = listOf(pasangan(L2, S1), pasangan(L1, S2)),
            pelengkap = LampiranUji.konten.masakan.filter { it.jenis == JenisMasakan.PELENGKAP },
            uangBelanja = 40_000,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga,
            tersedia = BahanTersedia(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(Biaya(31_000, 40_000), hasil[1].biaya)
    }

    // HI-18

    @Test
    fun `HI-18 label untuk batas atas terendah walaupun bukan kartu pertama`() {
        val hasil = beriLabelPalingHemat(listOf(kartu(40_000), kartu(40_000), kartu(26_000)))

        assertEquals(listOf(false, false, true), hasil.map { it.palingHemat })
    }

    @Test
    fun `HI-18 kalau sama label diberikan ke kartu yang lebih atas`() {
        val hasil = beriLabelPalingHemat(listOf(kartu(40_000), kartu(25_000), kartu(25_000)))

        assertEquals(listOf(false, true, false), hasil.map { it.palingHemat })
    }

    @Test
    fun `HI-18 satu kartu tidak diberi label`() {
        assertEquals(listOf(false), beriLabelPalingHemat(listOf(kartu(18_000))).map { it.palingHemat })
    }
}
