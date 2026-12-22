package io.github.chandrasyahputra898.dapur.alatrilis

import java.io.File
import java.util.Properties
import kotlin.system.exitProcess

/**
 * `--manifest <manifest gabungan rilis> --izin <izin-rilis.properties> --pustaka <grup:nama,...>`.
 * Mencetak setiap temuan dan keluar dengan kode 1 kalau ada.
 */
fun main(args: Array<String>) {
    val temuan = jalankan(args)
    if (temuan.isNotEmpty()) {
        System.err.println(temuan.joinToString("\n"))
        exitProcess(1)
    }
    println("APK rilis lulus T-AT-1, AT-3, AT-4, dan PS-4.")
}

internal fun jalankan(args: Array<String>): List<String> {
    val nilai = args.toList().chunked(2).associate { (kunci, isi) -> kunci to isi }
    val manifest = File(requireNotNull(nilai["--manifest"]) { "--manifest wajib" })
    val berkasIzin = File(requireNotNull(nilai["--izin"]) { "--izin wajib" })
    val pustaka = nilai["--pustaka"].orEmpty().split(',').filter { it.isNotBlank() }
    val properti = Properties().apply { berkasIzin.reader(Charsets.UTF_8).use { load(it) } }
    val tertulis = properti.stringPropertyNames().associateWith { properti.getProperty(it) }
    val isiManifest = manifest.readText()
    return periksaIzin(izinDipakai(isiManifest), tertulis) + periksaLayanan(isiManifest) + periksaPustaka(pustaka)
}
