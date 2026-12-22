package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanResep
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.KelompokBahan
import io.github.chandrasyahputra898.dapur.inti.Konten
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

/** Centang Ada Bahan Apa di pengguna.db sungguhan, dengan tanggal yang diatur tes (BA-3, BA-4). */
@RunWith(RobolectricTestRunner::class)
class BahanTersediaTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val hari = LocalDate.of(2027, 2, 2)
    private val kemarin = hari.minusDays(1)

    private val kangkung = BahanId("kangkung")
    private val telur = BahanId("telur")
    private val bayam = BahanId("bayam")
    private val tempe = BahanId("tempe")

    private val konten = Konten(
        masakan = listOf(
            Masakan(MasakanId("L2"), "Tempe orek", JenisMasakan.LAUK, listOf(BahanResep(tempe, 300))),
            Masakan(MasakanId("L3"), "Telur dadar", JenisMasakan.LAUK, listOf(BahanResep(telur, 4))),
            Masakan(MasakanId("S1"), "Tumis kangkung", JenisMasakan.SAYUR, listOf(BahanResep(kangkung, 400))),
            Masakan(MasakanId("S2"), "Bening bayam", JenisMasakan.SAYUR, listOf(BahanResep(bayam, 400))),
        ),
        bahan = listOf(
            Bahan(kangkung, "Kangkung", 200, false, KelompokBahan.SAYUR, "ikat"),
            Bahan(bayam, "Bayam", 200, false, KelompokBahan.SAYUR, "ikat"),
            Bahan(telur, "Telur", 1, false, KelompokBahan.LAUK, "butir"),
            Bahan(tempe, "Tempe", 300, false, KelompokBahan.LAUK, "papan"),
        ),
    )

    private fun <T> pakai(blok: suspend SumberPengguna.() -> T): T = SumberPengguna.buka(context).use { runBlocking { it.blok() } }

    @Test
    fun `T-BA-2 bayam dicentang dijual kemarin, hari ini tidak tercentang`() {
        pakai { ubahDijual(kemarin, bayam, true) }

        assertEquals(setOf(bayam), pakai { bahanTersedia(kemarin, konten) }.dijual)
        assertEquals(BahanTersedia(), pakai { bahanTersedia(hari, konten) })
    }

    @Test
    fun `T-BA-3 kangkung dan telur di rumah, kemarin memasak kangkung, hari ini hanya telur`() {
        pakai {
            ubahDiRumah(kemarin, kangkung, true)
            ubahDiRumah(kemarin, telur, true)
            catatMasak(MenuDimasak(kemarin, MasakanId("L2"), MasakanId("S1")))
        }

        assertEquals(setOf(kangkung, telur), pakai { bahanTersedia(kemarin, konten) }.diRumah)
        assertEquals(BahanTersedia(diRumah = setOf(telur)), pakai { bahanTersedia(hari, konten) })
    }

    @Test
    fun `BA-4 bahan di rumah tetap tersimpan berhari-hari selama tidak dimasak`() {
        val mingguLalu = hari.minusDays(7)
        pakai {
            ubahDiRumah(mingguLalu, telur, true)
            // Dimasak di hari-hari itu, tetapi tanpa telur.
            catatMasak(MenuDimasak(mingguLalu.plusDays(2), MasakanId("L2"), MasakanId("S2")))
        }

        assertEquals(setOf(telur), pakai { bahanTersedia(hari, konten) }.diRumah)
    }

    @Test
    fun `BA-4 terlewat beberapa hari, bahan yang dimasak di sela itu tetap dilepas`() {
        pakai {
            ubahDiRumah(hari.minusDays(5), kangkung, true)
            catatMasak(MenuDimasak(hari.minusDays(3), MasakanId("L2"), MasakanId("S1")))
        }

        assertEquals(BahanTersedia(), pakai { bahanTersedia(hari, konten) })
    }

    @Test
    fun `BA-4 dicentang lagi setelah dilepas, centangnya berlaku lagi`() {
        pakai {
            ubahDiRumah(kemarin, kangkung, true)
            catatMasak(MenuDimasak(kemarin, MasakanId("L2"), MasakanId("S1")))
            ubahDiRumah(hari, kangkung, true)
        }

        assertEquals(setOf(kangkung), pakai { bahanTersedia(hari, konten) }.diRumah)
        assertEquals(setOf(kangkung), pakai { bahanTersedia(hari.plusDays(1), konten) }.diRumah)
    }

    @Test
    fun `BA-1 centang dilepas dari setiap bagian, dan masakan hari ini belum melepas centang`() {
        pakai {
            ubahDiRumah(kemarin, kangkung, true)
            ubahDiRumah(kemarin, telur, true)
            ubahDijual(hari, bayam, true)
            ubahDijual(hari, tempe, true)
            catatMasak(MenuDimasak(hari, MasakanId("L3"), MasakanId("S1")))
            ubahDiRumah(hari, telur, false)
            ubahDijual(hari, tempe, false)
        }

        assertEquals(BahanTersedia(diRumah = setOf(kangkung), dijual = setOf(bayam)), pakai { bahanTersedia(hari, konten) })
    }
}
