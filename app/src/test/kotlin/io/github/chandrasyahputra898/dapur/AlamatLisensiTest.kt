package io.github.chandrasyahputra898.dapur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Lisensi CC BY dan CC BY-SA meminta alamat lisensinya ikut disebut di keterangan foto. */
class AlamatLisensiTest {
    @Test
    fun `alamat lisensi dibuat dari nama lisensi di keterangan foto`() {
        val harap = mapOf(
            "Gunawan Kartapranata, CC BY-SA 4.0, Wikimedia Commons" to "creativecommons.org/licenses/by-sa/4.0",
            "Midori, CC BY 3.0, Wikimedia Commons" to "creativecommons.org/licenses/by/3.0",
            "Budi, CC BY 2.1 JP, Wikimedia Commons" to "creativecommons.org/licenses/by/2.1/jp",
            "Budi, cc by-sa 2.0, Flickr" to "creativecommons.org/licenses/by-sa/2.0",
            "Miansari66, CC0, Wikimedia Commons" to "creativecommons.org/publicdomain/zero/1.0",
        )
        assertEquals(harap, harap.keys.associateWith { alamatLisensi(it) })
    }

    @Test
    fun `domain publik dan keterangan tanpa versi lisensi tidak punya alamat`() {
        assertNull(alamatLisensi("Budi, domain publik, Wikimedia Commons"))
        assertNull(alamatLisensi("Budi, CC BY, Wikimedia Commons"))
        assertNull(alamatLisensi(""))
    }
}
