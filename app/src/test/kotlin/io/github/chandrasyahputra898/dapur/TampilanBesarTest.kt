package io.github.chandrasyahputra898.dapur

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** MT-6: huruf 200% di layar selebar 320dp, tidak ada tulisan terpotong di semua layar. */
// Grafik asli Robolectric: lebar huruf diukur dengan font sungguhan, jadi teks yang terpotong terdeteksi.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h640dp", fontScale = 2.0f)
class TampilanBesarTest : JelajahSemuaLayar() {
    override fun periksa(tempat: String) = aturan.periksaTidakTerpotong(tempat)
}
