package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.AYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.BAYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L4
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TELUR
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Skenario pemilihan menu PRD 4.6. */
class SusunPilihanTest {

    /** Masukan bawaan PRD 4.6: 4 anggota, tanpa centang, tanpa riwayat, seri menurut kode. */
    private fun susun(
        uangBelanja: Int,
        tersedia: BahanTersedia = BahanTersedia(),
        tidakDoyan: TidakDoyan = TidakDoyan(),
        riwayat: List<MenuDimasak> = emptyList(),
    ): HasilPilihan = susunPilihan(
        tanggal = LampiranUji.TANGGAL,
        uangBelanja = uangBelanja,
        anggota = LampiranUji.ANGGOTA,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        tersedia = tersedia,
        tidakDoyan = tidakDoyan,
        riwayat = riwayat,
        laukSudahTampil = emptySet(),
        urutan = LampiranUji.urutanMenurutKode,
    )

    private val hasilTHI1 = HasilPilihan.Lengkap(
        listOf(
            Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = true),
            Pilihan(L1, S2, pelengkap = P1, Biaya(31_000, 40_000), palingHemat = false),
            Pilihan(L3, S3, pelengkap = null, Biaya(19_000, 25_000), palingHemat = false),
        ),
    )

    @Test
    fun `T-HI-1 uang 40000 menghasilkan tiga pilihan lengkap`() {
        assertEquals(hasilTHI1, susun(uangBelanja = 40_000))
    }

    @Test
    fun `T-HI-2 kangkung dan telur di rumah mendahulukan telur bumbu merah`() {
        val hasil = susun(uangBelanja = 40_000, tersedia = BahanTersedia(diRumah = setOf(KANGKUNG, TELUR)))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L3, S1, pelengkap = null, Biaya(8_000, 12_000), palingHemat = true),
                    Pilihan(L1, S2, pelengkap = P1, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L2, S3, pelengkap = null, Biaya(16_000, 21_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun `T-HI-3 bayam dan ayam dijual memilih ayam kecap di pilihan kedua`() {
        val hasil = susun(uangBelanja = 40_000, tersedia = BahanTersedia(dijual = setOf(BAYAM, AYAM)))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = true),
                    Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
                    Pilihan(L1, S3, pelengkap = null, Biaya(29_000, 37_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun `T-HI-7 tempe orek tidak doyan`() {
        val hasil = susun(uangBelanja = 40_000, tidakDoyan = TidakDoyan(masakan = setOf(L2)))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L3, S2, pelengkap = null, Biaya(17_000, 23_000), palingHemat = true),
                    Pilihan(L1, S1, pelengkap = null, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun `HI-10 pelengkap yang kemarin dimasak tidak dijeda`() {
        // Lauk L4 tidak terpilih di T-HI-1 dan S9 sudah tidak ada di konten, jadi hanya P1 yang diuji.
        val kemarin = MenuDimasak(LocalDate.of(2027, 1, 31), L4, MasakanId("S9"), pelengkap = P1)

        assertEquals(hasilTHI1, susun(uangBelanja = 40_000, riwayat = listOf(kemarin)))
    }
}
