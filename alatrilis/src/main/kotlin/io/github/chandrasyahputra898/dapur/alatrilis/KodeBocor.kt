package io.github.chandrasyahputra898.dapur.alatrilis

import java.io.File
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.system.exitProcess

/** Hasil T-BY-14: temuan menggagalkan build; catatan menjelaskan apa yang diperiksa. */
class HasilKodeBocor(val temuan: List<String>, val catatan: String)

/**
 * `--apk <folder APK rilis> --akar <akar repositori> --kode <folder daftar kode pemilik>`. --kode boleh
 * berisi beberapa folder yang dipisah pemisah jalur sistem (`;` di Windows, `:` di Linux).
 */
fun jalankanKodeBocor(argumen: List<String>): HasilKodeBocor {
    val nilai = argumen.chunked(2).associate { it[0] to it.getOrElse(1) { "" } }
    val folderApk = Path.of(requireNotNull(nilai["--apk"]) { "--apk wajib" })
    val akar = Path.of(requireNotNull(nilai["--akar"]) { "--akar wajib" })
    val folderKode = requireNotNull(nilai["--kode"]) { "--kode wajib" }.split(File.pathSeparator).filter { it.isNotBlank() }.map { Path.of(it) }
    val apk = if (folderApk.isDirectory()) folderApk.listDirectoryEntries().filter { it.extension == "apk" } else listOf(folderApk)
    require(apk.isNotEmpty() && apk.all { it.toFile().isFile }) { "APK rilis tidak ditemukan di $folderApk" }
    val kode = folderKode.flatMap { bacaKodeAsli(it) }.distinctBy { it.kode }
    val temuan = apk.flatMap { cariBerkasKode(akar, it) + cariKodeDiApk(it, kode) }.distinct() + cariKodeDiRepo(akar, kode)
    val catatan = if (kode.isEmpty()) {
        "T-BY-14: daftar kode tidak ditemukan di ${folderKode.joinToString(" atau ")}; hanya nama berkas daftar kode yang diperiksa."
    } else {
        "T-BY-14: ${kode.size} kode asli dicari di APK, berkas repositori, dan seluruh riwayat git."
    }
    return HasilKodeBocor(temuan, if (temuan.isEmpty()) "$catatan Lulus." else catatan)
}

fun main(args: Array<String>) {
    val hasil = jalankanKodeBocor(args.toList())
    println(hasil.catatan)
    if (hasil.temuan.isNotEmpty()) {
        System.err.println(hasil.temuan.joinToString("\n"))
        exitProcess(1)
    }
}
