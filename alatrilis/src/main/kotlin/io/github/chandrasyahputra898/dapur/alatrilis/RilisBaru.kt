package io.github.chandrasyahputra898.dapur.alatrilis

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.system.exitProcess

/** Hasil penyusunan APK rilis: temuan menggagalkan build; catatan dicetak. */
class HasilRilisBaru(val temuan: List<String>, val catatan: String)

/**
 * `--apk <folder atau berkas APK rilis> --versi-kode N --versi NAMA --sebelumnya <rilis-sebelumnya.properties>
 * --keluar <folder> --info-rilis <InfoRilis.kt>`: memeriksa BY-6 (isian rilis bukan contoh) dan T-PS-3,
 * lalu menyalin APK menjadi dapur-sebulan-<versi>.apk dan menulis rilis.properties untuk rilis berikutnya.
 */
fun jalankanRilisBaru(argumen: List<String>): HasilRilisBaru {
    val nilai = argumen.chunked(2).associate { it[0] to it.getOrElse(1) { "" } }
    fun wajib(kunci: String) = requireNotNull(nilai[kunci]?.takeIf { it.isNotBlank() }) { "$kunci wajib" }
    val sumber = Path.of(wajib("--apk"))
    val apk = if (sumber.isDirectory()) sumber.listDirectoryEntries().filter { it.extension == "apk" } else listOf(sumber)
    require(apk.size == 1 && Files.isRegularFile(apk.single())) { "Harus ada tepat satu APK rilis di $sumber, ditemukan ${apk.size}." }
    val versi = wajib("--versi")
    require(Regex("[0-9A-Za-z._-]+").matches(versi)) { "Nama versi \"$versi\" tidak bisa dipakai untuk nama berkas." }
    val baru = CatatanRilis(sidikSertifikatApk(apk.single()), wajib("--versi-kode").toLong(), versi)
    val sebelumnya = bacaCatatanRilis(Path.of(wajib("--sebelumnya")))
    val temuan = periksaInfoRilis(Files.readString(Path.of(wajib("--info-rilis")))) + periksaPembaruan(baru, sebelumnya)
    if (temuan.isNotEmpty()) return HasilRilisBaru(temuan, "APK rilis $versi tidak disusun.")

    val keluar = Path.of(wajib("--keluar"))
    Files.createDirectories(keluar)
    val tujuan = keluar.resolve("dapur-sebulan-$versi.apk")
    Files.copy(apk.single(), tujuan, StandardCopyOption.REPLACE_EXISTING)
    tulisCatatanRilis(keluar.resolve("rilis.properties"), baru)
    val dasar = if (sebelumnya == null) "rilis pertama, belum ada rilis sebelumnya untuk dibandingkan" else "kunci sama dengan rilis ${sebelumnya.versionName}, nomor versi naik"
    return HasilRilisBaru(
        emptyList(),
        "T-PS-3 lulus ($dasar). APK: $tujuan\nSidik sertifikat SHA-256: ${baru.sidikSertifikat}\n" +
            "Setelah APK ini dibagikan, salin ${keluar.resolve("rilis.properties")} ke konten/rilis-sebelumnya.properties dan commit.",
    )
}

fun main(args: Array<String>) {
    val hasil = jalankanRilisBaru(args.toList())
    println(hasil.catatan)
    if (hasil.temuan.isNotEmpty()) {
        System.err.println(hasil.temuan.joinToString("\n"))
        exitProcess(1)
    }
}
