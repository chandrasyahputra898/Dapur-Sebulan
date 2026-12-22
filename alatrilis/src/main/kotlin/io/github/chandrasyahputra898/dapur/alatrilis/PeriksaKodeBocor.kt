package io.github.chandrasyahputra898.dapur.alatrilis

import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name

/** Satu kode asli dari daftar kode pemilik, hanya untuk dicari; tidak pernah dicetak. */
class KodeAsli(val bulan: String, val kode: String) {
    override fun toString() = "KodeAsli($bulan)"
}

/** Kode asli dari semua berkas kode-aktivasi*.csv di [folder] (BY-12). Kosong kalau foldernya tidak ada. */
fun bacaKodeAsli(folder: Path): List<KodeAsli> {
    if (!folder.isDirectory()) return emptyList()
    return folder.listDirectoryEntries().filter { POLA_NAMA_KODE.matches(it.name) }.sorted().flatMap { berkas ->
        Files.readAllLines(berkas).drop(1).filter { it.isNotBlank() }.map { baris ->
            val kolom = baris.split(',')
            KodeAsli(kolom[0].trim(), kolom[1].trim())
        }
    }
}

/** Nama berkas daftar kode dari :alatkode, dan juga pola .gitignore (kode-aktivasi*, kode_aktivasi*). */
private val POLA_NAMA_KODE = Regex("kode[-_]aktivasi.*", RegexOption.IGNORE_CASE)

/** Kode ditulis dengan atau tanpa tanda hubung. */
private fun KodeAsli.bentuk() = listOf(kode, kode.replace("-", ""))

/** T-BY-14: kode asli di isi setiap entri APK, dengan atau tanpa tanda hubung. Temuan tanpa kodenya. */
fun cariKodeDiApk(apk: Path, kode: List<KodeAsli>): List<String> = ZipFile(apk.toFile()).use { zip ->
    zip.entries().asSequence().filterNot { it.isDirectory }.flatMap { entri ->
        // ISO-8859-1 memetakan setiap bait ke satu karakter, jadi kode ASCII ditemukan di berkas biner pun.
        val isi = zip.getInputStream(entri).use { it.readAllBytes() }.toString(Charsets.ISO_8859_1)
        kode.filter { k -> k.bentuk().any { isi.contains(it) } }.map { "[T-BY-14] kode asli bulan ${it.bulan} ada di APK: ${entri.name}" }
    }.toList()
}

/** T-BY-14: kode asli di berkas yang dilacak git, di pohon kerja dan di seluruh riwayatnya. */
fun cariKodeDiRepo(akar: Path, kode: List<KodeAsli>): List<String> {
    if (kode.isEmpty()) return emptyList()
    val pola = kode.flatMap { it.bentuk() }.flatMap { listOf("-e", it) }
    // Pohon kerja (berkas yang dilacak), lalu semua revisi; hanya nama berkas yang dicetak, bukan isinya.
    val pohonKerja = git(akar, listOf("grep", "-l", "-I", "-F") + pola).map { "[T-BY-14] kode asli ada di repositori: $it" }
    val revisi = git(akar, listOf("rev-list", "--all"))
    val riwayat = revisi.chunked(REVISI_PER_PANGGILAN).flatMap { bagian ->
        git(akar, listOf("grep", "-l", "-I", "-F") + pola + bagian)
    }.map { it.substringAfter(':') }.distinct().map { "[T-BY-14] kode asli ada di riwayat git: $it" }
    return pohonKerja + riwayat
}

/** Batas panjang baris perintah Windows: revisi dikirim sebagian demi sebagian. */
private const val REVISI_PER_PANGGILAN = 200

/** Baris keluaran git; git grep keluar 1 kalau tidak ada yang cocok. */
private fun git(akar: Path, perintah: List<String>): List<String> {
    val proses = ProcessBuilder(listOf("git") + perintah).directory(akar.toFile()).start()
    val keluaran = proses.inputStream.readAllBytes().toString(Charsets.UTF_8)
    val galat = proses.errorStream.readAllBytes().toString(Charsets.UTF_8)
    val kode = proses.waitFor()
    check(kode == 0 || (kode == 1 && perintah.first() == "grep")) { "git ${perintah.first()} gagal ($kode): $galat" }
    return keluaran.lines().filter { it.isNotBlank() }
}

/** T-BY-14 tanpa daftar kode: tidak ada berkas daftar kode yang dilacak git atau ikut di APK. */
fun cariBerkasKode(akar: Path, apk: Path): List<String> {
    val dilacak = git(akar, listOf("ls-files")).filter { b -> b.split('/').any { POLA_NAMA_KODE.matches(it) || it == "rahasia" } }
        .map { "[T-BY-14] berkas daftar kode dilacak git: $it" }
    val diApk = ZipFile(apk.toFile()).use { zip ->
        zip.entries().asSequence().map { it.name }.filter { n -> n.split('/').any { POLA_NAMA_KODE.matches(it) } }.toList()
    }.map { "[T-BY-14] berkas daftar kode ada di APK: $it" }
    return dilacak + diApk
}
