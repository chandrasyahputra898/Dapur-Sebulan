package io.github.chandrasyahputra898.dapur.alatrilis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** BY-6, PRD 13: APK rilis tidak boleh dibagikan dengan kontak bantuan contoh atau tautan beli yang belum jadi. */
class PeriksaInfoRilisTest {
    private fun info(kontak: String, tautan: String) = """
        package io.github.chandrasyahputra898.dapur

        internal object InfoRilis {
            /** Kontak bantuan. */
            const val KONTAK_BANTUAN = "$kontak"

            /** Halaman pembelian. */
            const val TAUTAN_BELI = "$tautan"

            const val HARGA = "Rp15.000"
        }
    """.trimIndent()

    @Test
    fun `kontak dan tautan asli lulus`() {
        assertEquals(emptyList<String>(), periksaInfoRilis(info("halo@dapursebulan.id", "https://lynk.id/dapursebulan/abc123")))
        assertEquals(emptyList<String>(), periksaInfoRilis(info("https://wa.me/6281234567890", "http://lynk.id/dapursebulan")))
    }

    @Test
    fun `kontak contoh dan tautan halaman depan lynk_id ditolak`() {
        val temuan = periksaInfoRilis(info("bantuan@dapursebulan.example", "https://lynk.id/"))
        assertEquals(temuan.toString(), 2, temuan.size)
        assertTrue(temuan[0], temuan[0].startsWith("[BY-6]") && temuan[0].contains("KONTAK_BANTUAN") && temuan[0].contains("bantuan@dapursebulan.example"))
        assertTrue(temuan[1], temuan[1].startsWith("[BY-6]") && temuan[1].contains("TAUTAN_BELI"))
    }

    @Test
    fun `alamat uji, kosong, dan tautan selain lynk_id ditolak`() {
        listOf("", "bantuan@contoh.invalid", "uji@localhost", "a@b.test", "bukan alamat").forEach {
            assertEquals(it, 1, periksaInfoRilis(info(it, "https://lynk.id/dapursebulan")).size)
        }
        listOf("", "https://lynk.id", "https://lynk.id/", "https://contoh.id/dapursebulan", "lynk.id/dapursebulan").forEach {
            assertEquals(it, 1, periksaInfoRilis(info("halo@dapursebulan.id", it)).size)
        }
    }

    @Test
    fun `isian yang tidak ditemukan ditolak supaya pemeriksaan tidak diam-diam lewat`() {
        val temuan = periksaInfoRilis("internal object InfoRilis { const val HARGA = \"Rp15.000\" }")
        assertEquals(temuan.toString(), 2, temuan.size)
        assertTrue(temuan.all { it.contains("tidak ditemukan") })
    }
}
