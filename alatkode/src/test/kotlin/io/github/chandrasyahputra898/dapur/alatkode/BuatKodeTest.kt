package io.github.chandrasyahputra898.dapur.alatkode

import io.github.chandrasyahputra898.dapur.inti.HURUF_KODE
import io.github.chandrasyahputra898.dapur.inti.masaKode
import io.github.chandrasyahputra898.dapur.inti.sidikKode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import java.security.SecureRandom
import java.time.YearMonth

class BuatKodeTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val acak = SecureRandom()
    private val akarRepo: Path = Path.of("").toAbsolutePath().parent
    private val polaKode = Regex("[$HURUF_KODE]{4}-[$HURUF_KODE]{4}-[$HURUF_KODE]{4}")

    @Test
    fun `BY-7 kode 12 karakter dari huruf A-Z tanpa I dan O dan angka 2-9, semua huruf terpakai`() {
        val kode = List(5_000) { buatKode(acak) }
        kode.forEach { assertTrue(it, polaKode.matches(it)) }
        assertEquals(HURUF_KODE.toSet(), kode.joinToString("").replace("-", "").toSet())
        assertEquals(kode.size, kode.toSet().size)
    }

    @Test
    fun `36 bulan berurutan, kode berbeda, sidik dan masanya cocok`() {
        val hasil = susunKode(YearMonth.of(2027, 1), 36, emptyList(), acak)
        assertEquals((0L until 36).map { YearMonth.of(2027, 1).plusMonths(it) }, hasil.baru.map { it.bulan })
        assertEquals(36, hasil.baru.map { it.kode }.toSet().size)
        hasil.baru.zip(hasil.sidik).forEach { (k, s) ->
            assertEquals(k.bulan, s.bulan)
            assertEquals(masaKode(k.bulan, sidikKode(k.kode)), s.sidik)
        }
    }

    @Test
    fun `BY-10 bulan yang sudah punya kode tidak dibuat ulang`() {
        val lama = susunKode(YearMonth.of(2027, 1), 3, emptyList(), acak).sidik
        val hasil = susunKode(YearMonth.of(2027, 1), 36, lama, acak)
        assertEquals(YearMonth.of(2027, 4), hasil.baru.first().bulan)
        assertEquals(33, hasil.baru.size)
        assertEquals(lama, hasil.sidik.take(3))
        assertEquals(36, hasil.sidik.size)
    }

    @Test
    fun `BY-12 daftar sidik ditulis dan dibaca lagi tanpa memuat kode aslinya`() {
        val hasil = susunKode(YearMonth.of(2027, 1), 12, emptyList(), acak)
        val berkas = folder.root.toPath().resolve("sidik-kode.csv")
        tulisSidik(berkas, hasil.sidik)
        assertEquals(hasil.sidik, bacaSidik(berkas))
        val isi = Files.readString(berkas)
        hasil.baru.forEach { assertFalse(isi.contains(it.kode)) }
        assertEquals(emptyList<SidikBulan>(), bacaSidik(folder.root.toPath().resolve("belum-ada.csv")))
    }

    @Test
    fun `BY-12 daftar kode untuk pemilik berisi bulan, kode, dan masa berlakunya`() {
        val hasil = susunKode(YearMonth.of(2027, 1), 2, emptyList(), acak)
        val berkas = tulisKode(folder.root.toPath().resolve("kode"), hasil.baru)
        val baris = Files.readAllLines(berkas)
        assertEquals("bulan,kode,berlaku_dari,berlaku_sampai", baris.first())
        assertEquals("2027-01,${hasil.baru[0].kode},2027-01-01,2027-02-28", baris[1])
        assertEquals(3, baris.size)
    }

    @Test
    fun `BY-12 folder daftar kode di repositori diabaikan git, daftar sidik tidak`() {
        pastikanDiabaikanGit(akarRepo.resolve("rahasia/kode-aktivasi/kode-aktivasi-2027-01-2029-12.csv"))
        val gagal = runCatching { pastikanDiabaikanGit(akarRepo.resolve("konten/kode-bocor.csv")) }
        assertTrue(gagal.isFailure)
        // Di luar repositori selalu boleh.
        pastikanDiabaikanGit(folder.root.toPath().resolve("kode.csv"))
    }

    @Test
    fun `BY-12 daftar kode tidak ditulis ke tempat yang bisa ikut ter-commit`() {
        val hasil = susunKode(YearMonth.of(2027, 1), 1, emptyList(), acak)
        val gagal = runCatching { tulisKode(akarRepo.resolve("konten/uji-kode-bocor"), hasil.baru) }
        assertTrue(gagal.isFailure)
        assertFalse(Files.exists(akarRepo.resolve("konten/uji-kode-bocor")))
    }
}
