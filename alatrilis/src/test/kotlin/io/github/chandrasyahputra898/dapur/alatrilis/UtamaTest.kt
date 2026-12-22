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

    @Test
    fun `PS-4 izin SMS, layanan aksesibilitas, dan pembaca notifikasi ditolak`() {
        val berkas = folder.newFile().apply {
            writeText(
                "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">" +
                    "<uses-permission android:name=\"android.permission.RECEIVE_SMS\" /><application>" +
                    "<service android:name=\".Bantu\" android:permission=\"android.permission.BIND_ACCESSIBILITY_SERVICE\" />" +
                    "<service android:name=\".Dengar\" android:permission=\"android.permission.BIND_NOTIFICATION_LISTENER_SERVICE\" />" +
                    "<service android:name=\".Biasa\" android:permission=\"android.permission.BIND_JOB_SERVICE\" />" +
                    "</application></manifest>",
            )
        }
        val temuan = jalankanDengan(berkas, "androidx.core:core")
        assertEquals(temuan.toString(), 3, temuan.size)
        assertTrue(temuan[0], "android.permission.RECEIVE_SMS" in temuan[0])
        assertTrue(temuan[1], ".Bantu" in temuan[1] && "PS-4" in temuan[1])
        assertTrue(temuan[2], ".Dengar" in temuan[2] && "PS-4" in temuan[2])
    }
}
