package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HargaLamaTest {
    private val harga = LocalDate.of(2027, 1, 1)

    @Test
    fun `T-PS-4 data harga 1 Januari 2027 belum lama pada 1 April dan lama pada 2 April`() {
        assertFalse(tampilHargaLama(harga, LocalDate.of(2027, 3, 31), null))
        assertFalse(tampilHargaLama(harga, LocalDate.of(2027, 4, 1), null))
        assertTrue(tampilHargaLama(harga, LocalDate.of(2027, 4, 2), null))
        assertTrue(tampilHargaLama(harga, LocalDate.of(2028, 1, 1), null))
    }

    @Test
    fun `PS-7 baris yang ditutup muncul lagi setelah 30 hari`() {
        val ditutup = LocalDate.of(2027, 4, 2)
        assertFalse(tampilHargaLama(harga, ditutup, ditutup))
        assertFalse(tampilHargaLama(harga, LocalDate.of(2027, 5, 1), ditutup))
        assertTrue(tampilHargaLama(harga, LocalDate.of(2027, 5, 2), ditutup))
    }

    @Test
    fun `tanpa data harga atau tanggal HP mundur, baris tidak tampil`() {
        assertFalse(tampilHargaLama(null, LocalDate.of(2030, 1, 1), null))
        // Ditutup pada tanggal yang lebih baru dari hari ini (jam HP dimundurkan): tetap tertutup.
        assertFalse(tampilHargaLama(harga, LocalDate.of(2027, 6, 1), LocalDate.of(2027, 7, 1)))
    }
}
