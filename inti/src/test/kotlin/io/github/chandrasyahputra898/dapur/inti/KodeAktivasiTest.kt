package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** BY-7 dan BY-9: kode diambil dari ketikan atau pesan yang ditempel. */
class KodeAktivasiTest {
    private val kode = "KPRT-7MXQ-4WNE"

    @Test
    fun `T-BY-5 huruf kecil, spasi, dan tanda hubung tidak berpengaruh`() {
        assertEquals(kode, ambilKode("kprt 7mxq 4wne"))
        assertEquals(kode, ambilKode("KPRT7MXQ4WNE"))
        assertEquals(kode, ambilKode(kode))
        assertEquals(kode, ambilKode("  kp rt-7mxq--4w ne \n"))
    }

    @Test
    fun `T-BY-6 dari pesan utuh diambil bagian berpola kode`() {
        assertEquals(kode, ambilKode("Terima kasih, Bu! Kodenya KPRT-7MXQ-4WNE, disimpan ya."))
    }

    @Test
    fun `batas kata - dari Kodenya KPRT 7MXQ 4WNE tidak terambil ENYA KPRT 7MXQ`() {
        val calon = calonKode("Kodenya KPRT 7MXQ 4WNE")
        assertEquals(kode, calon.first())
        assertFalse("ENYA-KPRT-7MXQ" in calon)
    }

    @Test
    fun `kata biasa yang mirip kode tidak menyembunyikan kode sebenarnya`() {
        // "saja mana KPRT" juga berpola kode; kode yang ditulis huruf besar didahulukan.
        val calon = calonKode("Bu baru saja mana KPRT-7MXQ-4WNE")
        assertEquals(kode, calon.first())
    }

    @Test
    fun `bukan kode - terlalu pendek, terlalu panjang, atau memakai huruf yang tidak dipakai`() {
        assertNull(ambilKode(""))
        assertNull(ambilKode("Terima kasih, Bu!"))
        assertNull(ambilKode("KPRT-7MXQ"))
        assertNull(ambilKode("XKPRT7MXQ4WNE"))
        assertNull(ambilKode("KPRT-7MXQ-4WN0"))
        assertNull(ambilKode("KPRT-7MXQ-4WNI"))
        assertNull(ambilKode("Kodenya KPRT-7MXQ-4WNEX ya"))
    }

    @Test
    fun `BY-7 huruf kode tanpa I, O, 0, dan 1`() {
        assertEquals(32, HURUF_KODE.length)
        assertEquals(HURUF_KODE.length, HURUF_KODE.toSet().size)
        "IO01".forEach { assertFalse(it in HURUF_KODE) }
    }

    private val februari = masaKode(YearMonth.of(2027, 2), sidikKode(kode))
    private val daftar = listOf(masaKode(YearMonth.of(2027, 1), sidikKode("AAAA-BBBB-CCCC")), februari)
    private fun tanggal(bulan: Int, hari: Int) = LocalDate.of(2027, bulan, hari)

    @Test
    fun `BY-10 sidik SHA-256 dari 12 karakter kode, sama untuk semua cara menulis`() {
        assertEquals("b5a093d7161230cfe22ea1e1fc9c016d69f26a20ceaec53b5569dc54e2756344", sidikKode(kode))
        assertEquals(sidikKode(kode), sidikKode("kprt 7mxq 4wne"))
    }

    @Test
    fun `BY-8 kode berlaku dari tanggal 1 bulannya sampai hari terakhir bulan berikutnya`() {
        assertEquals(SidikKode("s", tanggal(2, 1), tanggal(3, 31)), masaKode(YearMonth.of(2027, 2), "s"))
        assertEquals(SidikKode("s", tanggal(12, 1), LocalDate.of(2028, 1, 31)), masaKode(YearMonth.of(2027, 12), "s"))
        assertEquals(SidikKode("s", LocalDate.of(2028, 1, 1), LocalDate.of(2028, 2, 29)), masaKode(YearMonth.of(2028, 1), "s"))
    }

    @Test
    fun `T-BY-4 kode Februari 2027 diterima 1 Februari dan 31 Maret, ditolak 1 April`() {
        assertEquals(HasilKode.Diterima(sidikKode(kode)), periksaKode(kode, daftar, tanggal(2, 1)))
        assertEquals(HasilKode.Diterima(sidikKode(kode)), periksaKode(kode, daftar, tanggal(3, 31)))
        assertEquals(HasilKode.Lewat, periksaKode(kode, daftar, tanggal(4, 1)))
    }

    @Test
    fun `T-BY-7 kode salah atau tanpa kode`() {
        assertEquals(HasilKode.Salah, periksaKode("KPRT-7MXQ-4WNF", daftar, tanggal(2, 10)))
        assertEquals(HasilKode.Salah, periksaKode("Terima kasih, Bu!", daftar, tanggal(2, 10)))
        assertEquals(HasilKode.Salah, periksaKode(kode, emptyList(), tanggal(2, 10)))
    }

    @Test
    fun `T-BY-13 dan BY-11 tanggal HP lebih awal dari masa kode`() {
        assertEquals(HasilKode.TanggalTerlaluAwal, periksaKode(kode, daftar, tanggal(1, 31)))
        // Tanggal HP yang jauh mundur pun dipakai apa adanya.
        assertEquals(HasilKode.TanggalTerlaluAwal, periksaKode(kode, daftar, LocalDate.of(2020, 1, 1)))
    }

    @Test
    fun `T-BY-6 semua calon kode di pesan dicoba, bukan hanya yang pertama`() {
        val pesan = "BAGU SAJA MANA KPRT-7MXQ-4WNE"
        assertEquals("BAGU-SAJA-MANA", calonKode(pesan).first())
        assertEquals(HasilKode.Diterima(sidikKode(kode)), periksaKode(pesan, daftar, tanggal(2, 10)))
        assertEquals(HasilKode.Diterima(sidikKode(kode)), periksaKode("Terima kasih, Bu! Kodenya KPRT-7MXQ-4WNE, disimpan ya.", daftar, tanggal(2, 10)))
    }
}
