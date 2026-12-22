package io.github.chandrasyahputra898.dapur

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import androidx.test.core.app.ActivityScenario
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** GL: aplikasi mengikuti mode gelap HP (63-Gelap-Hari-Ini); mode terang tidak berubah. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ModeGelapTest {
    @get:Rule
    val aturan = createEmptyComposeRule()

    @get:Rule
    val tutup = TutupAplikasi()

    private val hari = LocalDate.of(2027, 2, 10)

    @Before
    fun siapkan() {
        sudahDijawab()
        pakaiPengguna { it.simpanMasaGratis(MasaGratis(hari.minusDays(3), hari)) }
        aturJam(hari.atTime(9, 0))
    }

    @After
    fun pulihkan() = jamAsli()

    /** Warna latar layar dan kartu menu pertama Hari Ini, dari jendela yang digambar ke bitmap. */
    private fun warnaHariIni(layar: ActivityScenario<MainActivity>): Pair<Color, Color> {
        aturan.tungguTampil(hasTestTag(TAG_KARTU_MENU))
        aturan.waitForIdle()
        val kotak = aturan.onAllNodes(hasTestTag(TAG_KARTU_MENU))[0].fetchSemanticsNode().boundsInWindow
        var gambar: Bitmap? = null
        layar.onActivity { a ->
            val v = a.window.decorView
            gambar = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) }
        }
        val g = requireNotNull(gambar)
        // Tepi kiri layar di samping kartu, dan bagian kosong di kanan atas kartu.
        val latar = g.getPixel(2, kotak.top.toInt() + 40)
        val kartu = g.getPixel(kotak.right.toInt() - 24, kotak.top.toInt() + 24)
        return Color(latar) to Color(kartu)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night")
    fun `GL mode gelap HP membuat latar dan kartu Hari Ini gelap`() {
        assertEquals(Color(0xFF1C1916), Color(konteks.getColor(R.color.latar_layar)))
        bukaAplikasi().use { layar ->
            assertEquals(Color(0xFF1C1916) to Color(0xFF2A2520), warnaHariIni(layar))
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-night")
    fun `GL tulisan Dapur Sebulan terbaca di latar gelap`() {
        val gambar = BitmapFactory.decodeResource(konteks.resources, R.drawable.nama_aplikasi)
        val latar = Color(0xFF1C1916)
        var terburuk = Double.MAX_VALUE
        for (y in 0 until gambar.height) for (x in 0 until gambar.width) {
            val p = gambar.getPixel(x, y)
            // Hanya badan huruf; tepi yang setengah tembus pandang tidak dihitung.
            if (android.graphics.Color.alpha(p) < 250) continue
            val w = Color(p)
            val (terang, gelap) = listOf(w.luminance(), latar.luminance()).sortedDescending()
            terburuk = minOf(terburuk, (terang + 0.05) / (gelap + 0.05))
        }
        // Tulisan besar dan tebal: minimal 3:1 (MT-7).
        assertTrue("kontras terendah ${"%.2f".format(terburuk)}", terburuk >= 3.0)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-notnight")
    fun `GL mode terang tetap seperti Panduan Gaya`() {
        assertEquals(Color(0xFFFAF9F5), Color(konteks.getColor(R.color.latar_layar)))
        bukaAplikasi().use { layar ->
            assertEquals(Color(0xFFFAF9F5) to Color(0xFFFFFFFF), warnaHariIni(layar))
        }
    }
}
