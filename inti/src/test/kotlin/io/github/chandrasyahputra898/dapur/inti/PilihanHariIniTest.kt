package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Urutan pemutus seri dari tanggal (HI-16) dan kartu dari pilihan tersimpan (HI-19). */
class PilihanHariIniTest {
    private val konten = LampiranUji.konten
    private val tanggal = LampiranUji.TANGGAL

    @Test
    fun `HI-16 urutan seri sama untuk tanggal dan jumlah Ganti yang sama`() {
        assertEquals(urutanSeri(tanggal, 0, konten), urutanSeri(tanggal, 0, konten))
        assertEquals(urutanSeri(tanggal, 2, konten), urutanSeri(tanggal, 2, konten))
    }

    @Test
    fun `HI-16 urutan seri memuat setiap masakan tepat sekali`() {
        val urutan = urutanSeri(tanggal, 0, konten).urutan
        assertEquals(konten.masakan.map { it.id }.sortedBy { it.nilai }, urutan.sortedBy { it.nilai })
    }

    @Test
    fun `HI-16 urutan seri berubah kalau tanggal atau jumlah Ganti berubah`() {
        val awal = urutanSeri(tanggal, 0, konten)
        assertNotEquals(awal, urutanSeri(tanggal.plusDays(1), 0, konten))
        assertNotEquals(awal, urutanSeri(tanggal, 1, konten))
    }

    @Test
    fun `HI-16 urutan seri tidak bergantung pada urutan masakan di konten`() {
        val dibalik = konten.copy(masakan = konten.masakan.reversed())
        assertEquals(urutanSeri(tanggal, 3, konten), urutanSeri(tanggal, 3, dibalik))
    }

    @Test
    fun `HI-19 tiga menu tersimpan menjadi LENGKAP dengan biaya dan label seperti T-HI-1`() {
        val hasil = pilihanDariSimpanan(
            listOf(Menu(L2, S1), Menu(L1, S2, P1), Menu(L3, S3)),
            LampiranUji.ANGGOTA, konten, LampiranUji.harga, diRumah = emptySet(),
        )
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

    @Test
    fun `HI-19 dua menu tersimpan menjadi SEBAGIAN dan biayanya memakai centang saat ini`() {
        val hasil = pilihanDariSimpanan(
            listOf(Menu(L1, S1), Menu(L2, S1)),
            LampiranUji.ANGGOTA, konten, LampiranUji.harga, diRumah = setOf(KANGKUNG),
        )
        // T-HI-C: L1+S1 dengan kangkung di rumah Rp26.000 - Rp34.000.
        assertEquals(
            HasilPilihan.Sebagian(
                listOf(
                    Pilihan(L1, S1, pelengkap = null, Biaya(26_000, 34_000), palingHemat = false),
                    Pilihan(L2, S1, pelengkap = null, hitungBelanja(listOf(L2, S1), 4, konten, LampiranUji.harga, setOf(KANGKUNG)).biaya, palingHemat = true),
                ),
            ),
            hasil,
        )
    }
}
