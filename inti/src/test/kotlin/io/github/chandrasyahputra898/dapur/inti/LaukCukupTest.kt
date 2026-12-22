package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.ANGGOTA
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.harga
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.konten
import org.junit.Assert.assertEquals
import org.junit.Test

class LaukCukupTest {
    @Test
    fun `T-KN-8 lampiran dengan Rp30000 untuk 4 orang hanya tempe orek dan telur bumbu merah yang cukup`() {
        // Lampiran 15: batas atas termurah L1 35.000, L2 18.000, L3 23.000, L4 40.000.
        assertEquals(setOf(L2, L3), laukYangCukup(30_000, ANGGOTA, konten, harga))
    }

    @Test
    fun `T-KN-8 batas atas yang sama dengan uang masih cukup`() {
        // L1 dengan S2 bening bayam tepat 35.000; L4 termurah 40.000 tetap tidak cukup.
        assertEquals(setOf(L1, L2, L3), laukYangCukup(35_000, ANGGOTA, konten, harga))
    }
}
