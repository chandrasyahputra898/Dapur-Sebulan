package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FotoWebpTest {
    @Test
    fun `KN-2 ukuran dibaca dari ketiga jenis WebP`() {
        assertEquals(UkuranGambar(1200, 900), ukuranWebp(webpVp8x(1200, 900)))
        assertEquals(UkuranGambar(800, 600), ukuranWebp(webpVp8(800, 600)))
        assertEquals(UkuranGambar(640, 480), ukuranWebp(webpVp8l(640, 480)))
    }

    @Test
    fun `berkas yang bukan WebP atau terpotong tidak punya ukuran`() {
        assertNull(ukuranWebp("bukan gambar, hanya teks biasa yang cukup panjang".toByteArray()))
        assertNull(ukuranWebp(webpVp8x(800, 600).copyOf(20)))
        assertNull(ukuranWebp(ByteArray(0)))
    }
}
