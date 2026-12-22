package io.github.chandrasyahputra898.dapur

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import io.github.chandrasyahputra898.dapur.tema.TemaDapur
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LayarPembukaTest {
    @get:Rule
    val aturan = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `00-Pembuka menampilkan logo, nama aplikasi, dan kalimat pembuka`() {
        aturan.setContent { TemaDapur { LayarPembuka() } }
        aturan.onNodeWithContentDescription(aturan.activity.getString(R.string.nama_aplikasi)).assertIsDisplayed()
        aturan.onNodeWithText(aturan.activity.getString(R.string.kalimat_pembuka)).assertIsDisplayed()
    }
}
