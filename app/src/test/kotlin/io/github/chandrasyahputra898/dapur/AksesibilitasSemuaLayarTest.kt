package io.github.chandrasyahputra898.dapur

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * MT-7 dan MT-8 di semua layar, bukan hanya empat tab: teks minimal 16sp, area sentuh minimal 48dp,
 * dan setiap yang bisa diketuk punya nama yang dibacakan TalkBack.
 */
// Grafik asli: lebar teks (dan lebar tombol yang mengikutinya) diukur dengan huruf sungguhan.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AksesibilitasSemuaLayarTest : JelajahSemuaLayar() {
    override fun periksa(tempat: String) {
        aturan.periksaMt7(tempat)
        aturan.periksaLabelTalkBack(tempat)
    }
}
