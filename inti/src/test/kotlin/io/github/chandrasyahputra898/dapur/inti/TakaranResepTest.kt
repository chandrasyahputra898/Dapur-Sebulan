package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Test

/** Takaran resep mengikuti jumlah anggota keluarga (RS-2). */
class TakaranResepTest {
    @Test
    fun `T-RS-2 500 gram tongkol untuk 4 porsi, 6 anggota, tertulis 750 gram`() {
        assertEquals("750 gram", tulisTakaranResep(takaranKeluarga(500, 6, SatuanDasar.GRAM), SatuanDasar.GRAM))
    }

    @Test
    fun `RS-2 untuk 4 anggota takarannya sama dengan resep`() {
        assertEquals(500, takaranKeluarga(500, 4, SatuanDasar.GRAM))
        assertEquals(4, takaranKeluarga(4, 4, SatuanDasar.BUTIR))
        assertEquals(200, takaranKeluarga(200, 4, SatuanDasar.ML))
    }

    @Test
    fun `RS-2 gram dan ml dibulatkan ke kelipatan 5 terdekat, paling sedikit 5`() {
        assertEquals(75, takaranKeluarga(100, 3, SatuanDasar.GRAM))
        // 97,5 gram dibulatkan ke 100.
        assertEquals(100, takaranKeluarga(130, 3, SatuanDasar.GRAM))
        // 31,25 ml dibulatkan ke 30.
        assertEquals(30, takaranKeluarga(125, 1, SatuanDasar.ML))
        assertEquals(5, takaranKeluarga(10, 1, SatuanDasar.GRAM))
        assertEquals(1500, takaranKeluarga(400, 15, SatuanDasar.GRAM))
    }

    @Test
    fun `RS-2 butir dibulatkan ke atas, paling sedikit 1`() {
        assertEquals(6, takaranKeluarga(4, 6, SatuanDasar.BUTIR))
        assertEquals(8, takaranKeluarga(5, 6, SatuanDasar.BUTIR))
        assertEquals(1, takaranKeluarga(1, 1, SatuanDasar.BUTIR))
        assertEquals(1, takaranKeluarga(3, 1, SatuanDasar.BUTIR))
    }

    @Test
    fun `satuan dasar dibaca dari teks konten db`() {
        assertEquals(listOf(SatuanDasar.GRAM, SatuanDasar.ML, SatuanDasar.BUTIR), listOf("gram", "ml", "butir").map(SatuanDasar::dariTeks))
    }
}
