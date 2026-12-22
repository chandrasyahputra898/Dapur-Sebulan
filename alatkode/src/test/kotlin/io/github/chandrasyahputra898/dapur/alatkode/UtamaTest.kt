package io.github.chandrasyahputra898.dapur.alatkode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.security.SecureRandom
import kotlin.io.path.listDirectoryEntries

class UtamaTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val akar get() = folder.root.toPath()
    private fun jalankan(vararg argumen: String) = jalankan(argumen.toList(), akar, SecureRandom())

    @Test
    fun `menulis daftar sidik dan daftar kode, lalu menambah bulan berikutnya saja`() {
        jalankan("--mulai", "2027-01", "--bulan", "2", "--sidik", "sidik.csv", "--kode", "kode")
        assertEquals(2, bacaSidik(akar.resolve("sidik.csv")).size)
        val ringkasan = jalankan("--mulai", "2027-01", "--bulan", "3", "--sidik", "sidik.csv", "--kode", "kode")
        assertEquals(3, bacaSidik(akar.resolve("sidik.csv")).size)
        assertTrue(ringkasan, ringkasan.contains("1 kode baru"))
        val berkasKode = akar.resolve("kode").listDirectoryEntries()
        assertEquals(2, berkasKode.size)
        // Dua kepala ditambah tiga kode.
        assertEquals(5, berkasKode.sumOf { Files.readAllLines(it).size })
    }

    @Test
    fun `argumen yang salah ditolak dengan pesan`() {
        listOf(
            listOf("--bulan", "3"),
            listOf("--mulai", "2027-13", "--bulan", "3"),
            listOf("--mulai", "2027-01", "--bulan", "0"),
            listOf("--mulai", "2027-01", "--bulan", "tiga"),
        ).forEach { argumen ->
            val gagal = runCatching { jalankan(argumen, akar, SecureRandom()) }.exceptionOrNull()
            assertTrue("$argumen", gagal is IllegalArgumentException)
        }
    }
}
