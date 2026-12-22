package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files

class UtamaTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val lembarUji = checkNotNull(System.getProperty("lembar.uji"))
    private val fotoUji = checkNotNull(System.getProperty("foto.uji"))

    private class Hasil(val kode: Int, val keluar: String, val galat: String)

    private fun jalankanAlat(vararg args: String): Hasil {
        val keluar = ByteArrayOutputStream()
        val galat = ByteArrayOutputStream()
        val kode = jalankan(args.toList(), PrintStream(keluar, true, "UTF-8"), PrintStream(galat, true, "UTF-8"))
        return Hasil(kode, keluar.toString("UTF-8"), galat.toString("UTF-8"))
    }

    @Test
    fun `lembar data uji diperiksa lalu ditulis ke konten db dan catatan id rilis`() {
        val db = folder.root.toPath().resolve("konten.db")
        val idRilis = folder.root.toPath().resolve("id-rilis.txt")
        val hasil = jalankanAlat(lembarUji, "--foto", fotoUji, "--db", db.toString(), "--catat-id-rilis", idRilis.toString())
        assertEquals(hasil.galat, 0, hasil.kode)
        assertTrue(Files.size(db) > 0)
        assertTrue(Files.readString(idRilis).startsWith("masakan L1\n"))
        assertTrue(hasil.keluar, hasil.keluar.contains("lulus T-KN-1 sampai T-KN-8"))
    }

    @Test
    fun `pelanggaran membuat kode keluar 1 dan konten db tidak ditulis`() {
        val db = folder.root.toPath().resolve("konten.db")
        val fotoKosong = folder.newFolder().toString()
        val hasil = jalankanAlat(lembarUji, "--foto", fotoKosong, "--db", db.toString())
        assertEquals(1, hasil.kode)
        assertTrue(hasil.galat, hasil.galat.contains("masakan baris 2: [T-KN-2] foto L1.webp tidak ada di folder foto"))
        assertTrue(Files.notExists(db))
    }

    @Test
    fun `T-KN-10 diperiksa kalau tanggal rilis diberikan`() {
        val hasil = jalankanAlat(lembarUji, "--foto", fotoUji, "--tanggal-rilis", "2027-03-01")
        assertEquals(1, hasil.kode)
        assertTrue(hasil.galat, hasil.galat.contains("[T-KN-10] harga tongkol bertanggal 2026-12-22, lebih dari 30 hari sebelum rilis 2027-03-01"))
    }

    @Test
    fun `lembar yang tidak ada atau perintah yang kurang dijelaskan`() {
        val tidakAda = jalankanAlat(folder.root.toPath().resolve("tidak-ada.xlsx").toString(), "--foto", fotoUji)
        assertEquals(1, tidakAda.kode)
        assertTrue(tidakAda.galat, tidakAda.galat.startsWith("Lembar kerja tidak bisa dibaca:"))
        val kurang = jalankanAlat(lembarUji)
        assertEquals(2, kurang.kode)
        assertTrue(kurang.galat, kurang.galat.contains("Pemakaian:"))
    }
}
