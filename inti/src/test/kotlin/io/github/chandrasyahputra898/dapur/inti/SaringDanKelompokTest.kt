package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.Kelompok.BELUM_TAMPIL
import io.github.chandrasyahputra898.dapur.inti.Kelompok.DALAM_JEDA
import io.github.chandrasyahputra898.dapur.inti.Kelompok.SUDAH_TAMPIL
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.GARAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KECAP
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L4
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TANGGAL
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** HI-7 sampai HI-10: menyaring, membuat pasangan, dan membaginya ke tiga kelompok. */
class SaringDanKelompokTest {

    private fun sisa(tidakDoyan: TidakDoyan): Set<MasakanId> =
        saringTidakDoyan(LampiranUji.konten, tidakDoyan).map { it.id }.toSet()

    private fun pasangan(
        uangBelanja: Int = 100_000,
        tidakDoyan: TidakDoyan = TidakDoyan(),
        riwayat: List<MenuDimasak> = emptyList(),
        laukSudahTampil: Set<MasakanId> = emptySet(),
    ): List<Pasangan> = susunPasangan(
        masakan = saringTidakDoyan(LampiranUji.konten, tidakDoyan),
        tanggal = TANGGAL,
        uangBelanja = uangBelanja,
        anggota = LampiranUji.ANGGOTA,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        diRumah = emptySet(),
        riwayat = riwayat,
        laukSudahTampil = laukSudahTampil,
    )

    private fun List<Pasangan>.kelompok(): Map<Pair<MasakanId, MasakanId>, Kelompok> =
        associate { (it.lauk to it.sayur) to it.kelompok }

    private fun dimasak(tanggal: LocalDate, lauk: MasakanId, sayur: MasakanId) = MenuDimasak(tanggal, lauk, sayur)

    // HI-7

    @Test
    fun `HI-7 masakan tidak doyan dibuang`() {
        assertEquals(setOf(L1, L3, L4, S1, S2, S3, P1), sisa(TidakDoyan(masakan = setOf(L2))))
    }

    @Test
    fun `HI-7 bahan tidak doyan membuang semua masakan yang memuatnya`() {
        assertEquals(setOf(L4, S2, S3, P1), sisa(TidakDoyan(bahan = setOf(CABAI_MERAH))))
    }

    @Test
    fun `HI-7 bumbu dapur tidak doyan juga membuang masakannya`() {
        assertEquals(setOf(L1, L3, S1, S2, S3, P1), sisa(TidakDoyan(bahan = setOf(KECAP))))
    }

    @Test
    fun `HI-7 pelengkap ikut disaring`() {
        assertEquals(setOf(L1, L2, L3, L4, S1), sisa(TidakDoyan(bahan = setOf(GARAM))))
    }

    @Test
    fun `HI-7 tidak doyan tidak dilonggarkan walaupun uangnya cukup untuk semua`() {
        val hasil = pasangan(uangBelanja = 1_000_000, tidakDoyan = TidakDoyan(bahan = setOf(CABAI_MERAH)))

        assertEquals(setOf(L4 to S2, L4 to S3), hasil.kelompok().keys)
    }

    @Test
    fun `T-HI-12 semua sayur tidak doyan menghasilkan HABIS`() {
        val hasil = susunPilihan(
            tanggal = TANGGAL,
            uangBelanja = 40_000,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga,
            tersedia = BahanTersedia(),
            tidakDoyan = TidakDoyan(masakan = setOf(S1, S2, S3)),
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(HasilPilihan.Habis(laukHabis = false, sayurHabis = true), hasil)
    }

    @Test
    fun `HI-7 semua lauk tidak doyan juga menghasilkan HABIS`() {
        val hasil = susunPilihan(
            tanggal = TANGGAL,
            uangBelanja = 40_000,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga,
            tersedia = BahanTersedia(),
            tidakDoyan = TidakDoyan(masakan = setOf(L1, L2, L3, L4)),
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(HasilPilihan.Habis(laukHabis = true, sayurHabis = false), hasil)
    }

    @Test
    fun `HI-7 semua lauk dan semua sayur tidak doyan, HABIS menyebut keduanya`() {
        val hasil = susunPilihan(
            tanggal = TANGGAL,
            uangBelanja = 40_000,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga,
            tersedia = BahanTersedia(),
            tidakDoyan = TidakDoyan(masakan = setOf(L1, L2, L3, L4, S1, S2, S3)),
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(HasilPilihan.Habis(laukHabis = true, sayurHabis = true), hasil)
    }

    // HI-8

    @Test
    fun `HI-8 hanya pasangan yang batas atasnya cukup yang disimpan`() {
        val hasil = pasangan(uangBelanja = 20_000)

        assertEquals(setOf(L2 to S1, L2 to S2), hasil.kelompok().keys)
        assertEquals(Biaya(14_000, 18_000), hasil.single { it.sayur == S1 }.biaya)
    }

    @Test
    fun `HI-8 batas atas sama dengan uang belanja masih cukup`() {
        assertEquals(setOf(L2 to S1), pasangan(uangBelanja = 18_000).kelompok().keys)
    }

    @Test
    fun `HI-8 dan T-HI-P1 batas atas dibandingkan setelah dibulatkan untuk tampil`() {
        // Tempe dari ibu 6.200: L2+S1 batas atas asli 18.200 tampil 18.500, melebihi uang 18.300.
        val hasil = susunPasangan(
            masakan = LampiranUji.masakan,
            tanggal = TANGGAL,
            uangBelanja = 18_300,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga.denganHargaIbu(mapOf(LampiranUji.TEMPE to 6_200)),
            diRumah = emptySet(),
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
        )

        assertEquals(emptySet<Pair<MasakanId, MasakanId>>(), hasil.kelompok().keys)
    }

    @Test
    fun `HI-8 semua pasangan lauk dan sayur dibuat tanpa pelengkap`() {
        assertEquals(12, pasangan().size)
    }

    // HI-9

    @Test
    fun `HI-9 lauk yang sudah tampil hari ini masuk kelompok 2`() {
        val kelompok = pasangan(laukSudahTampil = setOf(L1)).kelompok()

        assertEquals(SUDAH_TAMPIL, kelompok[L1 to S2])
        assertEquals(BELUM_TAMPIL, kelompok[L2 to S2])
    }

    @Test
    fun `HI-9 lauk atau sayur dalam masa jeda masuk kelompok 3 walaupun sudah tampil`() {
        val kelompok = pasangan(
            riwayat = listOf(dimasak(LocalDate.of(2027, 1, 30), L2, S1)),
            laukSudahTampil = setOf(L2, L3),
        ).kelompok()

        assertEquals(DALAM_JEDA, kelompok[L2 to S3])
        assertEquals(DALAM_JEDA, kelompok[L3 to S1])
        assertEquals(DALAM_JEDA, kelompok[L1 to S1])
        assertEquals(SUDAH_TAMPIL, kelompok[L3 to S2])
        assertEquals(BELUM_TAMPIL, kelompok[L1 to S2])
    }

    // HI-10

    @Test
    fun `HI-10 dimasak 9 hari lalu masih dalam masa jeda`() {
        val kelompok = pasangan(riwayat = listOf(dimasak(LocalDate.of(2027, 1, 23), L2, S3))).kelompok()

        assertEquals(DALAM_JEDA, kelompok[L2 to S1])
    }

    @Test
    fun `HI-10 dimasak 10 hari lalu sudah boleh tampil normal`() {
        val kelompok = pasangan(riwayat = listOf(dimasak(LocalDate.of(2027, 1, 22), L2, S3))).kelompok()

        assertEquals(BELUM_TAMPIL, kelompok[L2 to S1])
        assertEquals(BELUM_TAMPIL, kelompok[L1 to S3])
    }

    @Test
    fun `HI-10 yang dihitung tanggal memasak terakhir`() {
        val hasil = pasangan(
            riwayat = listOf(
                dimasak(LocalDate.of(2027, 1, 28), L2, S2),
                dimasak(LocalDate.of(2026, 12, 1), L2, S3),
            ),
        )
        val l2s1 = hasil.single { it.lauk == L2 && it.sayur == S1 }

        assertEquals(DALAM_JEDA, l2s1.kelompok)
        assertEquals(LocalDate.of(2027, 1, 28), l2s1.dimasakTerakhir)
    }

    @Test
    fun `HI-10 lauk dan sayur dalam jeda memakai tanggal yang lebih baru`() {
        val hasil = pasangan(
            riwayat = listOf(
                dimasak(LocalDate.of(2027, 1, 25), L2, S2),
                dimasak(LocalDate.of(2027, 1, 29), L3, S1),
            ),
        )

        assertEquals(LocalDate.of(2027, 1, 29), hasil.single { it.lauk == L2 && it.sayur == S1 }.dimasakTerakhir)
        assertEquals(null, hasil.single { it.lauk == L1 && it.sayur == S3 }.dimasakTerakhir)
    }
}
