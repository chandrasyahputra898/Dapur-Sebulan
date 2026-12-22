package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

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
}
