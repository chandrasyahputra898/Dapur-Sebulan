package io.github.chandrasyahputra898.dapur.alatrilis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UtamaTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun manifest(vararg izin: String) = folder.newFile().apply {
        writeText(
            "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">" +
                izin.joinToString("") { "<uses-permission android:name=\"$it\" />" } + "</manifest>",
        )
    }

    private val berkasIzin by lazy {
        folder.newFile("izin-rilis.properties").apply {
            writeText("# penjelasan tertulis\nandroid.permission.POST_NOTIFICATIONS=Pengingat sore, diminta saat ibu menyalakannya.\n", Charsets.UTF_8)
        }
    }

    private fun jalankanDengan(manifest: java.io.File, pustaka: String) =
        jalankan(arrayOf("--manifest", manifest.path, "--izin", berkasIzin.path, "--pustaka", pustaka))

    @Test
    fun `rilis dengan izin tertulis dan pustaka biasa lulus`() {
        assertEquals(emptyList<String>(), jalankanDengan(manifest("android.permission.POST_NOTIFICATIONS"), "androidx.core:core,androidx.work:work-runtime"))
    }

    @Test
    fun `izin dan pustaka yang melanggar dilaporkan bersama`() {
        val temuan = jalankanDengan(manifest("android.permission.POST_NOTIFICATIONS", "android.permission.INTERNET"), "androidx.core:core,io.sentry:sentry-android")
        assertEquals(2, temuan.size)
        assertTrue(temuan[0], "android.permission.INTERNET" in temuan[0])
        assertTrue(temuan[1], "io.sentry:sentry-android" in temuan[1])
    }
}
