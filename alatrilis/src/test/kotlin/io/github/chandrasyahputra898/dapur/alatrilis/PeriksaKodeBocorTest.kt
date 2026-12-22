package io.github.chandrasyahputra898.dapur.alatrilis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** T-BY-14: kode asli tidak ditemukan di dalam APK maupun repositori. */
class PeriksaKodeBocorTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val kode = listOf(KodeAsli("2027-02", "KPRT-7MXQ-4WNE"), KodeAsli("2027-03", "HJKL-2345-MNPQ"))

    private fun git(dir: File, vararg perintah: String) {
        val proses = ProcessBuilder(
            listOf("git", "-c", "user.name=uji", "-c", "user.email=uji@example.invalid", "-c", "commit.gpgsign=false") + perintah,
        ).directory(dir).redirectErrorStream(true).start()
        val keluaran = proses.inputStream.readAllBytes().toString(Charsets.UTF_8)
        check(proses.waitFor() == 0) { keluaran }
    }

    private fun repo(): File = folder.newFolder().also {
        git(it, "init", "-q")
        File(it, "README.md").writeText("Dapur Sebulan\n")
        git(it, "add", ".")
        git(it, "commit", "-q", "-m", "awal")
    }

    private fun apk(vararg isi: Pair<String, String>): Path = folder.root.toPath().resolve("uji-${System.nanoTime()}.apk").also { berkas ->
        ZipOutputStream(Files.newOutputStream(berkas)).use { zip ->
            isi.forEach { (nama, teks) ->
                zip.putNextEntry(ZipEntry(nama))
                zip.write(teks.toByteArray())
                zip.closeEntry()
            }
        }
    }

    private fun tanpaKode(temuan: List<String>) = temuan.forEach { t -> kode.forEach { k -> assertFalse(t, t.contains(k.kode) || t.contains(k.kode.replace("-", ""))) } }

    @Test
    fun `daftar kode dibaca dari semua berkas pemilik, folder yang tidak ada berarti kosong`() {
        val f = folder.newFolder("kode")
        File(f, "kode-aktivasi-2027-02-2027-02.csv").writeText("bulan,kode,berlaku_dari,berlaku_sampai\n2027-02,KPRT-7MXQ-4WNE,2027-02-01,2027-03-31\n")
        File(f, "kode-aktivasi-2027-03-2027-03.csv").writeText("bulan,kode,berlaku_dari,berlaku_sampai\n2027-03,HJKL-2345-MNPQ,2027-03-01,2027-04-30\n")
        File(f, "catatan.txt").writeText("bukan daftar kode")
        assertEquals(listOf("2027-02" to "KPRT-7MXQ-4WNE", "2027-03" to "HJKL-2345-MNPQ"), bacaKodeAsli(f.toPath()).map { it.bulan to it.kode })
        assertEquals(emptyList<KodeAsli>(), bacaKodeAsli(folder.root.toPath().resolve("tidak-ada")))
    }

    @Test
    fun `kode di dalam APK ditemukan walau tanpa tanda hubung, temuan tidak memuat kodenya`() {
        assertEquals(emptyList<String>(), cariKodeDiApk(apk("assets/konten.db" to "sidik saja", "classes.dex" to "acak"), kode))
        val temuan = cariKodeDiApk(apk("assets/konten.db" to "isi KPRT7MXQ4WNE isi"), kode)
        assertEquals(1, temuan.size)
        assertTrue(temuan.single(), temuan.single().contains("assets/konten.db") && temuan.single().contains("2027-02"))
        tanpaKode(temuan)
    }

    @Test
    fun `kode di repositori ditemukan di pohon kerja dan di riwayat walau berkasnya sudah dihapus`() {
        val r = repo()
        assertEquals(emptyList<String>(), cariKodeDiRepo(r.toPath(), kode))

        File(r, "catatan.md").writeText("Kodenya HJKL-2345-MNPQ ya\n")
        git(r, "add", "catatan.md")
        git(r, "commit", "-q", "-m", "bocor")
        git(r, "rm", "-q", "catatan.md")
        git(r, "commit", "-q", "-m", "hapus")
        val riwayat = cariKodeDiRepo(r.toPath(), kode)
        assertTrue(riwayat.toString(), riwayat.any { it.contains("catatan.md") })
        tanpaKode(riwayat)

        File(r, "README.md").appendText("KPRT7MXQ4WNE\n")
        val pohonKerja = cariKodeDiRepo(r.toPath(), kode)
        assertTrue(pohonKerja.toString(), pohonKerja.any { it.contains("README.md") })
        tanpaKode(pohonKerja)
    }

    @Test
    fun `tanpa daftar kode, berkas daftar kode yang dilacak git atau ikut APK tetap ditemukan`() {
        val r = repo()
        val bersih = apk("assets/konten.db" to "sidik")
        assertEquals(emptyList<String>(), cariBerkasKode(r.toPath(), bersih))
        File(r, "data").mkdirs()
        File(r, "data/kode-aktivasi-2027.csv").writeText("bulan,kode\n")
        git(r, "add", "-f", "data/kode-aktivasi-2027.csv")
        val temuan = cariBerkasKode(r.toPath(), apk("assets/kode-aktivasi-2027.csv" to "bulan,kode"))
        assertEquals(2, temuan.size)
        assertTrue(temuan[0], temuan[0].contains("data/kode-aktivasi-2027.csv"))
        assertTrue(temuan[1], temuan[1].contains("assets/kode-aktivasi-2027.csv"))
    }
}

class KodeBocorUtamaTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `tanpa daftar kode hanya nama berkas yang diperiksa dan catatannya dicetak`() {
        val akar = folder.newFolder().also { r ->
            val proses = ProcessBuilder("git", "init", "-q").directory(r).start()
            check(proses.waitFor() == 0)
        }
        val folderApk = folder.newFolder("apk")
        ZipOutputStream(Files.newOutputStream(File(folderApk, "app-release.apk").toPath())).use { zip ->
            zip.putNextEntry(ZipEntry("assets/konten.db"))
            zip.write("sidik".toByteArray())
            zip.closeEntry()
        }
        val hasil = jalankanKodeBocor(
            listOf("--apk", folderApk.path, "--akar", akar.path, "--kode", File(folder.root, "tidak-ada").path),
        )
        assertEquals(emptyList<String>(), hasil.temuan)
        assertTrue(hasil.catatan, hasil.catatan.contains("hanya nama berkas"))
    }

    @Test
    fun `daftar kode dari beberapa folder dibaca semua dan kode yang bocor ke APK ditemukan`() {
        val akar = folder.newFolder().also { check(ProcessBuilder("git", "init", "-q").directory(it).start().waitFor() == 0) }
        val satu = folder.newFolder("satu").also {
            File(it, "kode-aktivasi-2027-02-2027-02.csv").writeText("bulan,kode,berlaku_dari,berlaku_sampai\n2027-02,KPRT-7MXQ-4WNE,2027-02-01,2027-03-31\n")
        }
        val dua = folder.newFolder("dua").also {
            File(it, "kode-aktivasi-2027-03-2027-03.csv").writeText("bulan,kode,berlaku_dari,berlaku_sampai\n2027-03,HJKL-2345-MNPQ,2027-03-01,2027-04-30\n")
        }
        val apk = File(folder.newFolder("apk"), "app-release.apk")
        ZipOutputStream(Files.newOutputStream(apk.toPath())).use { zip ->
            zip.putNextEntry(ZipEntry("assets/konten.db"))
            zip.write("HJKL2345MNPQ".toByteArray())
            zip.closeEntry()
        }
        val tidakAda = File(folder.root, "tidak-ada").path
        val hasil = jalankanKodeBocor(
            listOf("--apk", apk.path, "--akar", akar.path, "--kode", listOf(satu.path, tidakAda, dua.path).joinToString(File.pathSeparator)),
        )
        assertTrue(hasil.catatan, hasil.catatan.contains("2 kode asli"))
        assertEquals(listOf("[T-BY-14] kode asli bulan 2027-03 ada di APK: assets/konten.db"), hasil.temuan)
    }

    @Test
    fun `APK yang tidak ada ditolak`() {
        val hasil = runCatching { jalankanKodeBocor(listOf("--apk", folder.newFolder("kosong").path, "--akar", folder.root.path, "--kode", folder.root.path)) }
        assertTrue(hasil.exceptionOrNull() is IllegalArgumentException)
    }
}
