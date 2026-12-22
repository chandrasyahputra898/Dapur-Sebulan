package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** PRD 6.1 dan 6.2: hak pakai selama masa gratis, setelah habis, dan setelah aktif. */
class HakPakaiTest {
    private val mulai = LocalDate.of(2027, 2, 1)
    private fun pada(tanggal: LocalDate, aktif: Boolean = false) = hakPakai(mulai, tanggal, tanggal, aktif)

    @Test
    fun `masa gratis yang belum dimulai dihitung penuh 21 hari`() {
        assertEquals(HakPakai.Gratis(21), hakPakai(null, null, mulai, sudahAktif = false))
    }

    @Test
    fun `BY-1 dan T-BY-11 sisa hari, baris sisa mulai 19 Februari, habis 22 Februari`() {
        assertEquals(HakPakai.Gratis(4), pada(LocalDate.of(2027, 2, 18)))
        assertFalse(pada(LocalDate.of(2027, 2, 18)).tampilSisaGratis)
        assertEquals(HakPakai.Gratis(3), pada(LocalDate.of(2027, 2, 19)))
        assertTrue(pada(LocalDate.of(2027, 2, 19)).tampilSisaGratis)
        assertTrue(pada(LocalDate.of(2027, 2, 21)).tampilSisaGratis)
        assertEquals(HakPakai.Habis, pada(LocalDate.of(2027, 2, 22)))
        assertFalse(HakPakai.Habis.tampilSisaGratis)
    }

    @Test
    fun `T-BY-2 tanggal HP dimundurkan setelah dibuka 22 Februari tetap habis`() {
        assertEquals(HakPakai.Habis, hakPakai(mulai, LocalDate.of(2027, 2, 22), LocalDate.of(2027, 2, 5), sudahAktif = false))
    }

    @Test
    fun `sudah aktif selalu aktif, juga selama masa gratis dan tanpa baris sisa`() {
        assertEquals(HakPakai.Aktif, pada(LocalDate.of(2027, 2, 19), aktif = true))
        assertEquals(HakPakai.Aktif, pada(LocalDate.of(2027, 9, 1), aktif = true))
        assertFalse(HakPakai.Aktif.tampilSisaGratis)
    }

    @Test
    fun `PRD 6_2 tiga pilihan hanya saat gratis atau aktif, resep lain terkunci saat habis`() {
        val dibuka = setOf(MasakanId("L1"))
        assertTrue(HakPakai.Gratis(5).bolehPilihMenu)
        assertTrue(HakPakai.Aktif.bolehPilihMenu)
        assertFalse(HakPakai.Habis.bolehPilihMenu)
        assertTrue(HakPakai.Gratis(5).resepTerbuka(MasakanId("L2"), dibuka))
        assertTrue(HakPakai.Aktif.resepTerbuka(MasakanId("L2"), dibuka))
        assertTrue(HakPakai.Habis.resepTerbuka(MasakanId("L1"), dibuka))
        assertFalse(HakPakai.Habis.resepTerbuka(MasakanId("L2"), dibuka))
    }
}
