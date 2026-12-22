package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Test

class HargaPasarTest {
    @Test
    fun `T-KN-9 tongkol Rp39792 per kg satuan 250 gram menjadi 8900 dan 11000`() {
        assertEquals(HargaSatuan(bawah = 8_900, atas = 11_000), hargaPerSatuan(39_792, 39_792, 250))
    }

    @Test
    fun `KN-5 hasil yang tepat kelipatan Rp100 tidak digeser pembulatan`() {
        // 40.000 x 0,9 x 0,25 = 9.000 dan 40.000 x 1,1 x 0,25 = 11.000, keduanya sudah pas.
        assertEquals(HargaSatuan(bawah = 9_000, atas = 11_000), hargaPerSatuan(40_000, 40_000, 250))
    }

    @Test
    fun `KN-5 harga terendah dan tertinggi dari sumber berbeda`() {
        // Telur 27.149 (SISP) dan 29.000 (PIHPS) per kg, 1/4 kg: 6.108,5 turun ke 6.100, 7.975 naik ke 8.000.
        assertEquals(HargaSatuan(bawah = 6_100, atas = 8_000), hargaPerSatuan(27_149, 29_000, 250))
    }
}
