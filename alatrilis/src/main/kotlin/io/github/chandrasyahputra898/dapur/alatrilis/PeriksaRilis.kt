package io.github.chandrasyahputra898.dapur.alatrilis

import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

private const val NS_ANDROID = "http://schemas.android.com/apk/res/android"

/** Nama izin di `uses-permission` dan `uses-permission-sdk-23` pada manifest gabungan. */
fun izinDipakai(manifestXml: String): List<String> {
    val akar = bacaManifest(manifestXml)
    return listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
        val simpul = akar.getElementsByTagName(tag)
        (0 until simpul.length).map { (simpul.item(it) as Element).getAttributeNS(NS_ANDROID, "name") }
    }
}

/** Izin pengikat layanan yang membuat Play Protect memblokir aplikasi (PS-4). */
private val LAYANAN_TERLARANG = mapOf(
    "android.permission.BIND_ACCESSIBILITY_SERVICE" to "layanan aksesibilitas",
    "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE" to "pembaca notifikasi",
)

/** PS-4: layanan aksesibilitas atau pembaca notifikasi di manifest gabungan. */
fun periksaLayanan(manifestXml: String): List<String> {
    val simpul = bacaManifest(manifestXml).getElementsByTagName("service")
    return (0 until simpul.length).map { simpul.item(it) as Element }.mapNotNull { layanan ->
        LAYANAN_TERLARANG[layanan.getAttributeNS(NS_ANDROID, "permission")]?.let { jenis ->
            "Layanan ${layanan.getAttributeNS(NS_ANDROID, "name")} adalah $jenis; Play Protect memblokir aplikasi seperti ini (PS-4)."
        }
    }
}

private fun bacaManifest(manifestXml: String): Element {
    val pabrik = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
        // Manifest dibaca sebagai data saja: tanpa DTD dan entitas luar.
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        isExpandEntityReferences = false
    }
    return pabrik.newDocumentBuilder().parse(InputSource(StringReader(manifestXml))).documentElement
}

/** Izin yang tidak boleh ada di APK rilis apa pun alasannya: internet (T-AT-1) dan data pribadi (AT-3). */
private val IZIN_TERLARANG = setOf(
    "android.permission.INTERNET",
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CONTACTS",
    "android.permission.GET_ACCOUNTS",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
    "android.permission.CAMERA",
    "android.permission.RECORD_AUDIO",
    "android.permission.READ_PHONE_STATE",
    "android.permission.READ_PHONE_NUMBERS",
    "android.permission.READ_SMS",
    // PS-4: Play Protect memblokir otomatis aplikasi dari browser atau WhatsApp yang memakai SMS.
    "android.permission.RECEIVE_SMS",
    "android.permission.SEND_SMS",
    "android.permission.RECEIVE_MMS",
    "android.permission.RECEIVE_WAP_PUSH",
    "android.permission.READ_CALL_LOG",
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.MANAGE_EXTERNAL_STORAGE",
    "android.permission.READ_MEDIA_IMAGES",
    "android.permission.READ_MEDIA_VIDEO",
    "android.permission.READ_MEDIA_AUDIO",
    "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
    "com.google.android.gms.permission.AD_ID",
)

/**
 * T-AT-1 dan AT-3: setiap izin wajib dijelaskan tertulis di [tertulis], dan izin terlarang (internet,
 * kontak, lokasi, kamera, nomor telepon, penyimpanan) tetap gagal walaupun dijelaskan.
 */
fun periksaIzin(izin: List<String>, tertulis: Map<String, String>): List<String> = izin.distinct().mapNotNull { nama ->
    when {
        nama in IZIN_TERLARANG -> "Izin $nama tidak boleh ada di APK rilis (T-AT-1, AT-3, PS-4)."
        tertulis[nama].isNullOrBlank() -> "Izin $nama belum dijelaskan tertulis di izin-rilis.properties (T-AT-1)."
        else -> null
    }
}

/** Grup pustaka analitik, iklan, atau pelacak (AT-4); subgrupnya ikut terlarang. */
private val GRUP_PELACAK = listOf(
    "com.google.firebase", "com.google.android.datatransport", "com.google.android.ump", "com.crashlytics", "io.fabric",
    "com.facebook.android", "com.appsflyer", "com.adjust", "io.sentry", "com.onesignal", "com.mixpanel", "com.amplitude",
    "com.flurry", "com.segment", "com.bugsnag", "com.newrelic", "io.branch", "com.applovin", "com.unity3d.ads",
    "com.ironsource", "com.chartboost", "com.inmobi", "com.vungle", "com.startapp", "com.mopub", "com.microsoft.appcenter",
    "com.datadoghq", "com.instabug", "com.heapanalytics", "com.clevertap", "com.braze", "com.appboy", "com.kochava",
    "com.singular", "io.embrace", "com.posthog", "com.yandex.android", "com.my.target", "com.bytedance", "com.pangle",
)

/** Modul Google Play services yang berisi iklan atau pengukuran. */
private val AWALAN_MODUL_PELACAK = listOf(
    "com.google.android.gms:play-services-ads",
    "com.google.android.gms:play-services-analytics",
    "com.google.android.gms:play-services-measurement",
    "com.google.android.gms:play-services-tagmanager",
    "com.google.android.gms:play-services-appset",
)

/** AT-4: daftar pustaka (grup:nama) tidak boleh memuat SDK analitik, iklan, atau pelacak. */
fun periksaPustaka(modul: List<String>): List<String> = modul.distinct().filter { koordinat ->
    val grup = koordinat.substringBefore(':')
    GRUP_PELACAK.any { grup == it || grup.startsWith("$it.") } || AWALAN_MODUL_PELACAK.any { koordinat.startsWith(it) }
}.map { "Pustaka $it termasuk SDK analitik, iklan, atau pelacak (AT-4)." }
