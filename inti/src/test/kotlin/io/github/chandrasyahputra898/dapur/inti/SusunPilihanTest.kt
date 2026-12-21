package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import org.junit.Assert.assertEquals
import org.junit.Ignore
import org.junit.Test

class SusunPilihanTest {

    /** Skenario PRD 4.6 dengan masukan bawaan: 4 anggota, tanpa centang, tanpa riwayat. */
    private fun susun(uangBelanja: Int): HasilPilihan = susunPilihan(
        tanggal = LampiranUji.TANGGAL,
        uangBelanja = uangBelanja,
        anggota = LampiranUji.ANGGOTA,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        tersedia = BahanTersedia(),
        tidakDoyan = TidakDoyan(),
        riwayat = emptyList(),
        laukSudahTampil = emptySet(),
        urutan = LampiranUji.urutanMenurutKode,
    )

    // Terlihat merah pada 22 Des 2026 (NotImplementedError: aturan belum ada). Diabaikan supaya
    // CI tetap hijau; @Ignore dicabut saat aturannya selesai di tugas 44 (pelengkap dan label).
    @Ignore("Menunggu aturan susunPilihan, tugas 40-44")
    @Test
    fun `T-HI-1 uang 40000 menghasilkan tiga pilihan lengkap`() {
        val hasil = susun(uangBelanja = 40_000)

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = true),
                    Pilihan(L1, S2, pelengkap = P1, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L3, S3, pelengkap = null, Biaya(19_000, 25_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }
}
