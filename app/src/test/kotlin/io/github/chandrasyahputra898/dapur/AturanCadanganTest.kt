package io.github.chandrasyahputra898.dapur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.xmlpull.v1.XmlPullParser
import java.io.File

/**
 * DT-4 dan DT-5: Auto Backup hanya mencadangkan pengguna.db (termasuk aktivasi dan masa gratis),
 * tanpa konten.db, jadwal WorkManager, atau berkas lain. Android 12 ke atas memakai
 * dataExtractionRules; versi di bawahnya fullBackupContent.
 */
@RunWith(RobolectricTestRunner::class)
class AturanCadanganTest {
    /** Isi pengguna.db; berkas -wal ikut supaya tulisan terakhir yang belum dipindah ke berkas utama tidak hilang. */
    private val penggunaDb = listOf("include database pengguna.db", "include database pengguna.db-wal")

    /** Setiap aturan sebagai "bagian: aksi domain jalur", berurutan seperti di berkasnya. */
    private fun aturan(idXml: Int): List<String> {
        val pembaca = konteks.resources.getXml(idXml)
        val hasil = mutableListOf<String>()
        var bagian = ""
        while (pembaca.next() != XmlPullParser.END_DOCUMENT) {
            if (pembaca.eventType != XmlPullParser.START_TAG) continue
            when (pembaca.name) {
                "cloud-backup", "device-transfer" -> bagian = pembaca.name
                "include", "exclude" -> hasil += "$bagian: ${pembaca.name} ${pembaca.getAttributeValue(null, "domain")} ${pembaca.getAttributeValue(null, "path")}"
            }
        }
        return hasil
    }

    @Test
    fun `DT-5 Android 12 ke atas mencadangkan dan memindahkan hanya pengguna_db`() {
        assertEquals(
            penggunaDb.map { "cloud-backup: $it" } + penggunaDb.map { "device-transfer: $it" },
            aturan(R.xml.aturan_cadangan),
        )
    }

    @Test
    fun `DT-5 Android 11 ke bawah mencadangkan hanya pengguna_db`() {
        assertEquals(penggunaDb.map { ": $it" }, aturan(R.xml.aturan_cadangan_lama))
    }

    @Test
    fun `DT-4 manifest menyalakan Auto Backup dengan kedua aturan cadangan`() {
        // Tes unit berjalan dari folder modul app.
        val aplikasi = File("src/main/AndroidManifest.xml").readText().substringAfter("<application").substringBefore(">")
        listOf(
            "android:allowBackup=\"true\"",
            "android:dataExtractionRules=\"@xml/aturan_cadangan\"",
            "android:fullBackupContent=\"@xml/aturan_cadangan_lama\"",
        ).forEach { atribut -> assertTrue(atribut, atribut in aplikasi) }
    }
}
