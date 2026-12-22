package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Aturan pengingat sore (PG-3, PG-4) dan masa gratis yang dipakainya (BY-1, BY-2). */
class PengingatTest {
    private val mulai = LocalDate.of(2027, 2, 1)
    private val jam15 = LocalTime.of(15, 0)
    private val hari = LocalDate.of(2027, 2, 10)

    @Test
    fun `T-BY-1 mulai 1 Februari masih aktif pada 21 Februari, habis pada 22 Februari`() {
        assertTrue(masaGratisAktif(mulai, mulai, mulai))
        assertTrue(masaGratisAktif(mulai, LocalDate.of(2027, 2, 21), LocalDate.of(2027, 2, 21)))
        assertFalse(masaGratisAktif(mulai, LocalDate.of(2027, 2, 22), LocalDate.of(2027, 2, 22)))
    }

    @Test
    fun `T-BY-2 tanggal HP dimundurkan ke 5 Februari setelah dibuka 22 Februari, masa gratis tetap habis`() {
        assertFalse(masaGratisAktif(mulai, LocalDate.of(2027, 2, 22), LocalDate.of(2027, 2, 5)))
        // Tanggal HP yang lebih maju dari tanggal terakhir dibuka tetap dipakai.
        assertFalse(masaGratisAktif(mulai, LocalDate.of(2027, 2, 10), LocalDate.of(2027, 2, 22)))
    }

    @Test
    fun `T-BY-11 mulai 1 Februari, Sisa gratis 3 hari belum ada pada 18 Februari dan muncul pada 19 Februari`() {
        fun tampil(tanggal: LocalDate) = tampilSisaGratis(mulai, tanggal, tanggal)
        assertFalse(tampil(LocalDate.of(2027, 2, 18)))
        assertTrue(tampil(LocalDate.of(2027, 2, 19)))
        assertTrue(tampil(LocalDate.of(2027, 2, 21)))
        // Setelah habis, baris sisa diganti penawaran (PRD 6.2), jadi tidak tampil lagi.
        assertFalse(tampil(LocalDate.of(2027, 2, 22)))
        // Tanggal HP dimundurkan setelah dibuka 19 Februari: barisnya tetap ada (BY-2).
        assertTrue(tampilSisaGratis(mulai, LocalDate.of(2027, 2, 19), LocalDate.of(2027, 2, 10)))
    }

    @Test
    fun `BY-1 sisa hari gratis menghitung hari pertama dan tidak pernah di bawah nol`() {
        assertEquals(21, sisaHariGratis(mulai, mulai, mulai))
        assertEquals(3, sisaHariGratis(mulai, mulai, LocalDate.of(2027, 2, 19)))
        assertEquals(1, sisaHariGratis(mulai, mulai, LocalDate.of(2027, 2, 21)))
        assertEquals(0, sisaHariGratis(mulai, mulai, LocalDate.of(2027, 2, 22)))
        assertEquals(0, sisaHariGratis(mulai, mulai, LocalDate.of(2027, 6, 1)))
        // BY-2: yang dipakai tanggal terakhir dibuka kalau tanggal HP lebih awal.
        assertEquals(0, sisaHariGratis(mulai, LocalDate.of(2027, 2, 22), LocalDate.of(2027, 2, 5)))
    }

    @Test
    fun `PG-3 pengingat berikutnya pukul 15, hari ini kalau belum lewat, kalau sudah besok`() {
        assertEquals(LocalDateTime.of(2027, 2, 10, 15, 0), waktuPengingatBerikut(LocalDateTime.of(2027, 2, 10, 9, 30), jam15))
        assertEquals(LocalDateTime.of(2027, 2, 10, 15, 0), waktuPengingatBerikut(LocalDateTime.of(2027, 2, 10, 14, 59, 59), jam15))
        assertEquals(LocalDateTime.of(2027, 2, 11, 15, 0), waktuPengingatBerikut(LocalDateTime.of(2027, 2, 10, 15, 0), jam15))
        assertEquals(LocalDateTime.of(2027, 3, 1, 15, 0), waktuPengingatBerikut(LocalDateTime.of(2027, 2, 28, 22, 0), jam15))
    }

    private fun boleh(
        aktif: Boolean = true,
        tujuan: LocalDate = hari,
        menuDipilih: Boolean = false,
        gratisAktif: Boolean = true,
        sudahBeli: Boolean = false,
    ) = bolehKirimPengingat(aktif, tujuan, hari, menuDipilih, gratisAktif, sudahBeli)

    @Test
    fun `PG-3 pengingat dikirim kalau aktif dan menu hari ini belum dipilih`() {
        assertTrue(boleh())
        assertFalse(boleh(aktif = false))
    }

    @Test
    fun `T-PG-1 menu sudah dipilih, tidak ada pengingat`() {
        assertFalse(boleh(menuDipilih = true))
    }

    @Test
    fun `T-PG-4 masa gratis habis dan belum membeli, tidak ada pengingat, setelah membeli jalan lagi`() {
        assertFalse(boleh(gratisAktif = false, sudahBeli = false))
        assertTrue(boleh(gratisAktif = false, sudahBeli = true))
    }

    @Test
    fun `PG-3 pengingat yang terlambat sampai hari lain dilewati, jadi paling banyak satu sehari`() {
        assertFalse(boleh(tujuan = hari.minusDays(1)))
        assertFalse(boleh(tujuan = hari.plusDays(1)))
    }

    @Test
    fun `PG-1 tawaran pengingat hanya pada hari kedua`() {
        assertFalse(tawarkanPengingat(mulai, mulai, pengingatAktif = false, tawaranSelesai = false))
        assertTrue(tawarkanPengingat(mulai, mulai.plusDays(1), pengingatAktif = false, tawaranSelesai = false))
        assertFalse(tawarkanPengingat(mulai, mulai.plusDays(2), pengingatAktif = false, tawaranSelesai = false))
        assertFalse(tawarkanPengingat(null, mulai, pengingatAktif = false, tawaranSelesai = false))
    }

    @Test
    fun `PG-1 tawaran tidak muncul lagi setelah dijawab, ditutup, atau pengingat sudah menyala`() {
        val hariKedua = mulai.plusDays(1)
        assertFalse(tawarkanPengingat(mulai, hariKedua, pengingatAktif = false, tawaranSelesai = true))
        assertFalse(tawarkanPengingat(mulai, hariKedua, pengingatAktif = true, tawaranSelesai = false))
    }
}
