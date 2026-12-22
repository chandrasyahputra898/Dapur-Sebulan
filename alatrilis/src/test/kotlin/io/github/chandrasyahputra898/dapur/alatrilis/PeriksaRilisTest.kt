package io.github.chandrasyahputra898.dapur.alatrilis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PeriksaRilisTest {
    private val manifest = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="contoh">
            <uses-sdk android:minSdkVersion="24" />
            <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
            <uses-permission
                android:name="android.permission.WAKE_LOCK" />
            <uses-permission-sdk-23 android:name="android.permission.ACCESS_NETWORK_STATE" />
            <permission android:name="contoh.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" android:protectionLevel="signature" />
            <!-- <uses-permission android:name="android.permission.INTERNET" /> -->
            <application />
        </manifest>
    """.trimIndent()

    private val tertulis = mapOf(
        "android.permission.POST_NOTIFICATIONS" to "Pengingat sore (PG-1).",
        "android.permission.WAKE_LOCK" to "Bawaan WorkManager.",
        "android.permission.ACCESS_NETWORK_STATE" to "Bawaan WorkManager.",
    )

    @Test
    fun `izin dibaca dari uses-permission dan uses-permission-sdk-23, bukan dari komentar atau permission`() {
        assertEquals(
            listOf("android.permission.POST_NOTIFICATIONS", "android.permission.WAKE_LOCK", "android.permission.ACCESS_NETWORK_STATE"),
            izinDipakai(manifest),
        )
    }

    @Test
    fun `T-AT-1 izin yang semuanya dijelaskan tertulis lulus`() {
        assertEquals(emptyList<String>(), periksaIzin(izinDipakai(manifest), tertulis))
    }

    @Test
    fun `T-AT-1 izin yang belum dijelaskan tertulis gagal dan disebut namanya`() {
        val temuan = periksaIzin(listOf("android.permission.POST_NOTIFICATIONS", "android.permission.VIBRATE"), tertulis)
        assertEquals(1, temuan.size)
        assertTrue(temuan.single(), "android.permission.VIBRATE" in temuan.single())
    }

    @Test
    fun `T-AT-1 penjelasan kosong dianggap belum dijelaskan`() {
        val temuan = periksaIzin(listOf("android.permission.VIBRATE"), mapOf("android.permission.VIBRATE" to "  "))
        assertEquals(1, temuan.size)
    }

    @Test
    fun `T-AT-1 izin internet gagal walaupun dijelaskan tertulis`() {
        val izin = "android.permission.INTERNET"
        assertEquals(1, periksaIzin(listOf(izin), mapOf(izin to "alasan apa pun")).size)
    }

    @Test
    fun `AT-3 izin kontak, lokasi, kamera, telepon, dan penyimpanan gagal walaupun dijelaskan`() {
        val terlarang = listOf(
            "android.permission.READ_CONTACTS",
            "android.permission.GET_ACCOUNTS",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_BACKGROUND_LOCATION",
            "android.permission.CAMERA",
            "android.permission.READ_PHONE_STATE",
            "android.permission.READ_PHONE_NUMBERS",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.MANAGE_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
        )
        terlarang.forEach { izin ->
            assertEquals(izin, 1, periksaIzin(listOf(izin), mapOf(izin to "alasan apa pun")).size)
        }
    }

    @Test
    fun `AT-4 pustaka analitik, iklan, dan pelacak gagal dan disebut namanya`() {
        val pelacak = listOf(
            "com.google.firebase:firebase-analytics",
            "com.google.firebase:firebase-crashlytics",
            "com.google.android.gms:play-services-ads-lite",
            "com.google.android.gms:play-services-measurement-api",
            "com.google.android.gms:play-services-analytics",
            "com.facebook.android:facebook-core",
            "com.appsflyer:af-android-sdk",
            "com.adjust.sdk:adjust-android",
            "io.sentry:sentry-android",
            "com.onesignal:OneSignal",
            "com.mixpanel.android:mixpanel-android",
            "com.amplitude:analytics-android",
            "com.applovin:applovin-sdk",
            "com.unity3d.ads:unity-ads",
        )
        pelacak.forEach { modul ->
            val temuan = periksaPustaka(listOf("androidx.core:core", modul))
            assertEquals(modul, 1, temuan.size)
            assertTrue(temuan.single(), modul in temuan.single())
        }
    }

    @Test
    fun `AT-4 pustaka biasa lulus`() {
        val biasa = listOf(
            "androidx.work:work-runtime",
            "androidx.room:room-runtime",
            "androidx.compose.material3:material3",
            "org.jetbrains.kotlinx:kotlinx-coroutines-android",
            "com.google.guava:listenablefuture",
            "com.google.android.material:material",
        )
        assertEquals(emptyList<String>(), periksaPustaka(biasa))
    }
}
