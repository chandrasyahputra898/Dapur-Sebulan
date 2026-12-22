package io.github.chandrasyahputra898.dapur

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.pasanganKontras
import io.github.chandrasyahputra898.dapur.tema.tipografiDapur
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemaDapurTest {
    @Test
    fun `MT-7 semua gaya teks minimal 16sp dan langkah resep minimal 20sp`() {
        val t = tipografiDapur()
        val gaya = listOf(
            t.displayLarge, t.displayMedium, t.displaySmall, t.headlineLarge, t.headlineMedium, t.headlineSmall,
            t.titleLarge, t.titleMedium, t.titleSmall, t.bodyLarge, t.bodyMedium, t.bodySmall,
            t.labelLarge, t.labelMedium, t.labelSmall,
            HurufDapur.judulLayar, HurufDapur.namaMasakan, HurufDapur.isi, HurufDapur.keterangan, HurufDapur.tombol, HurufDapur.labelTab,
        )
        gaya.forEach { assertTrue("$it", it.fontSize.value >= 16f) }
        assertTrue(HurufDapur.langkahResep.fontSize.value >= 20f)
    }

    @Test
    fun `Panduan Gaya ukuran teks judul 24, langkah 22, nama masakan 19, isi 17, keterangan 16`() {
        assertEquals(listOf(24f, 22f, 19f, 17f, 16f), listOf(HurufDapur.judulLayar, HurufDapur.langkahResep, HurufDapur.namaMasakan, HurufDapur.isi, HurufDapur.keterangan).map(TextStyle::fontSize).map { it.value })
    }

    @Test
    fun `MT-7 kontras setiap pasangan warna teks dan latar`() {
        val pasangan = pasanganKontras()
        assertTrue(pasangan.isNotEmpty())
        pasangan.forEach {
            val rasio = kontras(it.teks, it.latar)
            val batas = if (it.teksBesar) 3.0 else 4.5
            assertTrue("${it.nama}: ${"%.2f".format(rasio)} di bawah $batas", rasio >= batas)
        }
        // Tombol utama tetap merah logo (Panduan Gaya).
        assertEquals(Color(0xFFD94A1E), pasangan.single { it.nama == "tombol utama" }.latar)
    }

    /** Rasio kontras WCAG 2. */
    private fun kontras(a: Color, b: Color): Double {
        val (terang, gelap) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (terang + 0.05) / (gelap + 0.05)
    }

    @Test
    fun `Panduan Gaya semua gaya teks memakai huruf Barlow 500, 600, dan 700`() {
        val gaya = listOf(HurufDapur.judulLayar, HurufDapur.langkahResep, HurufDapur.namaMasakan, HurufDapur.isi, HurufDapur.keterangan, HurufDapur.tombol, HurufDapur.labelTab)
        val keluarga = gaya.map { it.fontFamily }.distinct().single() as FontListFontFamily
        assertEquals(
            listOf(R.font.barlow_medium to FontWeight.Medium, R.font.barlow_semibold to FontWeight.SemiBold, R.font.barlow_bold to FontWeight.Bold),
            keluarga.fonts.map { (it as ResourceFont).resId to it.weight },
        )
    }
}
