package io.github.chandrasyahputra898.dapur

import io.github.chandrasyahputra898.dapur.inti.HasilKode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** T-BY-4, T-BY-7, dan T-BY-13: pesan kode yang ditolak persis seperti di PRD 3. */
@RunWith(RobolectricTestRunner::class)
class PesanKodeTest {
    private fun pesan(hasil: HasilKode) = pesanKode(hasil)?.let(konteks::getString)

    @Test
    fun `pesan setiap hasil kode`() {
        assertEquals("Kodenya belum cocok. Coba salin lagi dari pesan pembelian.", pesan(HasilKode.Salah))
        assertEquals("Kode ini sudah lewat masanya. Hubungi kami dengan bukti beli, nanti kami kirim yang baru.", pesan(HasilKode.Lewat))
        assertEquals("Periksa tanggal di HP Ibu, lalu coba lagi.", pesan(HasilKode.TanggalTerlaluAwal))
        assertNull(pesan(HasilKode.Diterima("sidik")))
    }
}
