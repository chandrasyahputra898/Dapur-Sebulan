package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.alatkode.SidikBulan
import io.github.chandrasyahputra898.dapur.alatkode.susunKode
import io.github.chandrasyahputra898.dapur.alatkode.tulisSidik
import io.github.chandrasyahputra898.dapur.inti.SidikKode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.security.SecureRandom
import java.sql.DriverManager
import java.time.LocalDate
import java.time.YearMonth

/** BY-10: daftar sidik kode aktivasi masuk ke konten.db, dan setiap rilis memuat kode 36 bulan. */
class SidikKontenTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val lembarUji = checkNotNull(System.getProperty("lembar.uji"))
    private val fotoUji = checkNotNull(System.getProperty("foto.uji"))
    private val acak = SecureRandom()

    private fun sidik(mulai: YearMonth, bulan: Int) = susunKode(mulai, bulan, emptyList(), acak).sidik

    @Test
    fun `BY-10 daftar sidik masuk ke tabel kode_aktivasi konten db`() {
        val daftar = sidik(YearMonth.of(2027, 1), 12)
        val berkasSidik = folder.root.toPath().resolve("sidik-kode.csv")
        tulisSidik(berkasSidik, daftar)
        val db = folder.root.toPath().resolve("konten.db")
        val galat = ByteArrayOutputStream()
        val kode = jalankan(
            listOf(lembarUji, "--foto", fotoUji, "--sidik", berkasSidik.toString(), "--db", db.toString()),
            PrintStream(ByteArrayOutputStream(), true, "UTF-8"),
            PrintStream(galat, true, "UTF-8"),
        )
        assertEquals(galat.toString("UTF-8"), 0, kode)
        val baris = DriverManager.getConnection("jdbc:sqlite:$db").use { c ->
            c.createStatement().use { s ->
                s.executeQuery("SELECT sidik, berlaku_dari, berlaku_sampai FROM kode_aktivasi ORDER BY berlaku_dari").use { rs ->
                    buildList { while (rs.next()) add(SidikKode(rs.getString(1), LocalDate.parse(rs.getString(2)), LocalDate.parse(rs.getString(3)))) }
                }
            }
        }
        assertEquals(daftar.map { it.sidik }, baris)
    }

    @Test
    fun `BY-10 rilis memuat kode 36 bulan sejak bulan rilis`() {
        val daftar = sidik(YearMonth.of(2027, 3), 36)
        assertEquals(emptyList<String>(), periksaSidikRilis(daftar, LocalDate.of(2027, 3, 10)))
        val kurang = periksaSidikRilis(daftar.dropLast(1), LocalDate.of(2027, 3, 10))
        assertEquals(1, kurang.size)
        assertTrue(kurang.single(), kurang.single().contains("[BY-10] kode bulan 2030-02 belum ada"))
        assertTrue(periksaSidikRilis(daftar, LocalDate.of(2027, 4, 1)).single().contains("2030-03"))
        assertTrue(periksaSidikRilis(emptyList(), LocalDate.of(2027, 4, 1)).size == 36)
    }

    @Test
    fun `BY-10 sidik yang rusak atau masanya tidak cocok ditolak`() {
        val baik = sidik(YearMonth.of(2027, 1), 2)
        assertEquals(emptyList<String>(), periksaDaftarSidik(baik))
        val rusak = listOf(
            SidikBulan(YearMonth.of(2027, 1), baik[0].sidik.copy(sidik = "KPRT-7MXQ-4WNE")),
            SidikBulan(YearMonth.of(2027, 2), baik[1].sidik.copy(berlakuSampai = LocalDate.of(2027, 2, 28))),
        )
        val temuan = periksaDaftarSidik(rusak)
        assertEquals(2, temuan.size)
        assertTrue(temuan[0], temuan[0].contains("2027-01") && !temuan[0].contains("KPRT"))
        assertTrue(temuan[1], temuan[1].contains("2027-02"))
    }
}
