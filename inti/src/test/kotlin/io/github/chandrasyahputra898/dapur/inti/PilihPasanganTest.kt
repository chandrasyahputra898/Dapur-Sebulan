package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.AYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.BAYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KECAP
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L4
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TELUR
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TEMPE
import org.junit.Assert.assertEquals
import org.junit.Test

/** HI-11 sampai HI-13, HI-15, dan HI-16: nilai menu dan pemilihan tiga pasangan lauk-sayur. */
class PilihPasanganTest {

    private fun nilai(masakan: List<MasakanId>, tersedia: BahanTersedia): Int =
        nilaiMenu(masakan, LampiranUji.konten, tersedia)

    private fun pilih(
        uangBelanja: Int = 40_000,
        tersedia: BahanTersedia = BahanTersedia(),
        tidakDoyan: TidakDoyan = TidakDoyan(),
        urutan: PengurutSeri = LampiranUji.urutanMenurutKode,
    ): List<Pair<MasakanId, MasakanId>> {
        val pasangan = susunPasangan(
            masakan = saringTidakDoyan(LampiranUji.konten, tidakDoyan),
            tanggal = LampiranUji.TANGGAL,
            uangBelanja = uangBelanja,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga,
            diRumah = tersedia.diRumah,
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
        )
        return pilihPasangan(pasangan, LampiranUji.konten, tersedia, urutan).map { it.lauk to it.sayur }
    }

    // HI-11

    @Test
    fun `HI-11 bahan di rumah 2 poin dan bahan dijual 1 poin`() {
        assertEquals(3, nilai(listOf(L2, S2), tersedia = BahanTersedia(diRumah = setOf(TEMPE), dijual = setOf(BAYAM))))
    }

    @Test
    fun `HI-11 bahan yang dicentang di keduanya dihitung sebagai bahan di rumah`() {
        assertEquals(2, nilai(listOf(L2, S2), tersedia = BahanTersedia(diRumah = setOf(TEMPE), dijual = setOf(TEMPE))))
    }

    @Test
    fun `HI-11 bahan yang dipakai dua masakan dihitung sekali`() {
        assertEquals(1, nilai(listOf(L2, S1), tersedia = BahanTersedia(dijual = setOf(CABAI_MERAH))))
    }

    @Test
    fun `HI-11 bumbu dapur tidak memberi poin`() {
        assertEquals(0, nilai(listOf(L2, S2), tersedia = BahanTersedia(diRumah = setOf(KECAP))))
    }

    // HI-12

    @Test
    fun `HI-12 pilihan pertama batas atas paling rendah`() {
        assertEquals(L2 to S1, pilih().first())
    }

    @Test
    fun `HI-12 batas atas sama diputus dengan nilai lebih tinggi`() {
        // L2+S1 dan L3+S1 sama-sama batas atas 12.000; L3+S1 memakai telur dan kangkung di rumah.
        val tersedia = BahanTersedia(diRumah = setOf(KANGKUNG, TELUR))

        assertEquals(L3 to S1, pilih(tersedia = tersedia).first())
    }

    // HI-13

    @Test
    fun `HI-13 pilihan kedua nilai tertinggi walaupun lebih mahal`() {
        val tersedia = BahanTersedia(dijual = setOf(BAYAM, AYAM))

        assertEquals(listOf(L2 to S1, L4 to S2, L1 to S3), pilih(tersedia = tersedia))
    }

    // HI-15

    @Test
    fun `HI-15 sayur berbeda didahulukan daripada nilai`() {
        // L1+S1 bernilai 2 (kangkung di rumah), tetapi S1 sudah terpakai di pilihan pertama.
        val tersedia = BahanTersedia(diRumah = setOf(KANGKUNG, TELUR))

        assertEquals(listOf(L3 to S1, L1 to S2, L2 to S3), pilih(tersedia = tersedia))
    }

    @Test
    fun `HI-15 lauk wajib berbeda dan sayur diulang kalau tidak ada yang lain`() {
        assertEquals(
            listOf(L3 to S2, L1 to S1, L4 to S2),
            pilih(tidakDoyan = TidakDoyan(masakan = setOf(L2))),
        )
    }

    @Test
    fun `HI-15 pilihan berhenti kalau tidak ada lauk lain`() {
        assertEquals(listOf(L2 to S1), pilih(uangBelanja = 20_000))
    }

    // HI-16

    @Test
    fun `HI-16 seri diputus dengan urutan lauk lalu sayur`() {
        assertEquals(listOf(L2 to S1, L1 to S2, L3 to S3), pilih())
    }

    @Test
    fun `HI-16 urutan lain memberi hasil lain`() {
        val terbalik = PengurutSeri(listOf(L4, L3, L2, L1, S3, S2, S1))

        assertEquals(listOf(L2 to S1, L4 to S2, L3 to S3), pilih(urutan = terbalik))
    }
}
