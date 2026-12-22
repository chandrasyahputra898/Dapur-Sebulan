package io.github.chandrasyahputra898.dapur.inti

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tombol Ganti Pilihan (HI-20) dengan data lampiran PRD 4.6. */
class GantiPilihanTest {
    private fun susun(laukSudahTampil: Set<MasakanId> = emptySet(), tidakDoyan: TidakDoyan = TidakDoyan()) = susunPilihan(
        TANGGAL, 40_000, LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, BahanTersedia(), tidakDoyan,
        emptyList(), laukSudahTampil, LampiranUji.urutanMenurutKode,
    )

    private fun ganti(sebelumnya: HasilPilihan, laukSudahTampil: Set<MasakanId>, tidakDoyan: TidakDoyan = TidakDoyan()) = gantiPilihan(
        TANGGAL, 40_000, LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, BahanTersedia(), tidakDoyan,
        emptyList(), laukSudahTampil, sebelumnya.laukDiKartu, LampiranUji.urutanMenurutKode,
    )

    @Test
    fun `T-HI-17 Ganti pertama menampilkan lauk keempat, Ganti kedua mengulang dari awal`() {
        val awal = susun()
        assertEquals(listOf(L2, L1, L3), awal.laukDiKartu)

        val pertama = ganti(awal, emptySet())
        assertFalse(pertama.diulang)
        assertEquals(setOf(L1, L2, L3), pertama.laukSudahTampil)
        // Sama dengan T-HI-11: L4 yang belum tampil naik ke depan.
        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
                    Pilihan(L1, S1, pelengkap = null, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L2, S3, pelengkap = P1, Biaya(20_000, 26_000), palingHemat = true),
                ),
            ),
            pertama.hasil,
        )

        val kedua = ganti(pertama.hasil, pertama.laukSudahTampil)
        assertTrue(kedua.diulang)
        assertEquals(emptySet<MasakanId>(), kedua.laukSudahTampil)
        assertEquals(awal, kedua.hasil)
    }

    @Test
    fun `HI-20 lauk tidak doyan tidak dihitung sebagai lauk cukup yang belum tampil`() {
        val tidakDoyan = TidakDoyan(masakan = setOf(L4))
        val awal = susun(tidakDoyan = tidakDoyan)

        val pertama = ganti(awal, emptySet(), tidakDoyan)

        assertTrue(pertama.diulang)
        assertEquals(emptySet<MasakanId>(), pertama.laukSudahTampil)
    }

    @Test
    fun `HI-20 catatan tampil sebelumnya ikut dihitung saat Ganti`() {
        val awal = susun(laukSudahTampil = setOf(L4))

        val hasil = ganti(awal, setOf(L4))

        assertTrue(hasil.diulang)
        val sebagian = ganti(awal, emptySet())
        assertFalse(sebagian.diulang)
        assertEquals(awal.laukDiKartu.toSet(), sebagian.laukSudahTampil)
    }

    @Test
    fun `HI-20 KURANG tidak pernah mengulang karena tidak ada lauk yang cukup`() {
        val kurang = gantiPilihan(
            TANGGAL, 10_000, LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, BahanTersedia(), TidakDoyan(),
            emptyList(), emptySet(), listOf(L2), LampiranUji.urutanMenurutKode,
        )

        assertFalse(kurang.diulang)
        assertTrue(kurang.hasil is HasilPilihan.Kurang)
        assertEquals(setOf(L2), kurang.laukSudahTampil)
    }

    @Test
    fun `laukDiKartu mengikuti urutan kartu`() {
        assertEquals(listOf(L2, L1, L3), susun().laukDiKartu)
        assertEquals(emptyList<MasakanId>(), HasilPilihan.Habis(laukHabis = true, sayurHabis = false).laukDiKartu)
        assertEquals(listOf(L1), HasilPilihan.Kurang(Pilihan(L1, S1, null, Biaya(1, 2), false), 5).laukDiKartu)
    }
}
