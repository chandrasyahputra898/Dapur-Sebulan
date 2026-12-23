package io.github.chandrasyahputra898.dapur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Ejaan (EYD) teks yang tampil ke ibu. Hanya aturan yang bisa diperiksa mesin tanpa salah tangkap;
 * aturan lain diperiksa saat menulis teksnya.
 */
class EjaanTeksTest {
    private class Aturan(val pola: Regex, val alasan: String)

    private val aturan = listOf(
        Aturan(Regex("""\bya Bu\b"""), "kata seru ya dipisah koma dari sapaan: \"ya, Bu\""),
        Aturan(Regex(""", (supaya|agar|sehingga)\b"""), "tanpa koma sebelum supaya, agar, atau sehingga di tengah kalimat"),
        Aturan(Regex("""\bjam (%|\d)"""), "keterangan waktu memakai \"pukul\", bukan \"jam\""),
        Aturan(Regex("""\btapi\b"""), "kata baku \"tetapi\""),
        Aturan(Regex("""(?<!ber)\bbeda\b"""), "kata baku \"berbeda\""),
        Aturan(Regex("""\b(di|ke)(sini|sana|situ|mana|rumah|atas|bawah|dalam|luar)\b"""), "kata depan di dan ke ditulis terpisah"),
        Aturan(Regex("""\s[,.!?:]"""), "tanpa spasi sebelum tanda baca"),
        Aturan(Regex(""" {2}"""), "tanpa spasi ganda"),
    )

    private val berkas = listOf(File("src/main/res/values/strings.xml"), File("../data/src/main/res/values/strings.xml"))

    /** Isi setiap `<string>` dan `<item>`, dengan nama sumber dayanya. */
    private fun teks(): List<Pair<String, String>> = berkas.flatMap { f ->
        assertTrue("$f tidak ditemukan", f.isFile)
        Regex("""<(string|plurals|string-array) name="([^"]+)"[^>]*>(.*?)</\1>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(f.readText())
            .flatMap { m ->
                val nama = m.groupValues[2]
                val isi = m.groupValues[3]
                if (m.groupValues[1] == "string") sequenceOf(nama to isi)
                else Regex("""<item[^>]*>(.*?)</item>""").findAll(isi).map { nama to it.groupValues[1] }
            }
            .toList()
    }

    @Test
    fun `teks aplikasi mengikuti EYD`() {
        val semua = teks()
        assertTrue("teks tidak terbaca", semua.size > 100)
        val temuan = semua.flatMap { (nama, isi) ->
            aturan.filter { it.pola.containsMatchIn(isi) }.map { "$nama: ${it.alasan} — \"$isi\"" }
        }
        assertEquals(emptyList<String>(), temuan)
    }
}
