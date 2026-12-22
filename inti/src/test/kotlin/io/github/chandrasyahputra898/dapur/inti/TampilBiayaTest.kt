package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TEMPE
import org.junit.Assert.assertEquals
import org.junit.Test

/** Skenario tampilan biaya PRD 4.6 (HI-6) dan harga dari ibu (HG-2). */
class TampilBiayaTest {

    @Test
    fun `T-HI-F biaya bawah dibulatkan turun dan batas atas naik ke Rp500`() {
        assertEquals("Rp14.000 - Rp18.500", tampilkanBiaya(Biaya(14_250, 18_100)))
    }

    @Test
    fun `T-HI-G harga tempe dari ibu tampil sebagai satu angka`() {
        val harga = LampiranUji.harga.denganHargaIbu(mapOf(TEMPE to 7_000))

        val belanja = hitungBelanja(
            masakan = listOf(L2, S1),
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = harga,
            diRumah = setOf(KANGKUNG, CABAI_MERAH),
        )

        assertEquals("Rp7.000", tampilkanBiaya(belanja.biaya))
    }
}
