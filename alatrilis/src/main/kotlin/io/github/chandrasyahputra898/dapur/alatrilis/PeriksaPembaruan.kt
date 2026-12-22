package io.github.chandrasyahputra898.dapur.alatrilis

import com.android.apksig.ApkVerifier
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Properties

/** Catatan satu rilis: sidik SHA-256 sertifikat penanda tangan, nomor versi, dan nama versi. */
data class CatatanRilis(val sidikSertifikat: String, val versionCode: Long, val versionName: String)

/** Sidik SHA-256 (heksadesimal kecil) sertifikat penanda tangan APK; gagal kalau APK tidak bertanda tangan sah. */
fun sidikSertifikatApk(apk: Path): String {
    // minSdk dibaca dari manifest APK, jadi skema tanda tangan diperiksa untuk semua versi Android yang didukung.
    val hasil = ApkVerifier.Builder(apk.toFile()).build().verify()
    check(hasil.isVerified) { "APK $apk tidak bertanda tangan sah: ${hasil.errors.joinToString("; ")}" }
    val sertifikat = hasil.signerCertificates.distinct()
    check(sertifikat.size == 1) { "APK $apk harus ditandatangani satu kunci, ditemukan ${sertifikat.size}" }
    return MessageDigest.getInstance("SHA-256").digest(sertifikat.single().encoded).joinToString("") { "%02x".format(it) }
}

/** T-PS-3: sertifikat sama dengan rilis sebelumnya dan nomor versi lebih tinggi. Tanpa rilis sebelumnya, lulus. */
fun periksaPembaruan(baru: CatatanRilis, sebelumnya: CatatanRilis?): List<String> {
    if (sebelumnya == null) return emptyList()
    return listOfNotNull(
        "[T-PS-3] APK ditandatangani kunci lain (sidik ${baru.sidikSertifikat.take(16)}…), bukan kunci rilis ${sebelumnya.versionName} (${sebelumnya.sidikSertifikat.take(16)}…). HP ibu akan menolak pembaruannya."
            .takeIf { !baru.sidikSertifikat.equals(sebelumnya.sidikSertifikat, ignoreCase = true) },
        "[T-PS-3] nomor versi ${baru.versionCode} harus lebih tinggi dari ${sebelumnya.versionCode} (rilis ${sebelumnya.versionName})."
            .takeIf { baru.versionCode <= sebelumnya.versionCode },
    )
}

fun bacaCatatanRilis(berkas: Path): CatatanRilis? {
    if (!Files.exists(berkas)) return null
    val p = Properties().apply { Files.newBufferedReader(berkas).use { load(it) } }
    fun ambil(kunci: String) = requireNotNull(p.getProperty(kunci)?.trim()?.takeIf { it.isNotEmpty() }) { "$berkas tidak memuat $kunci" }
    return CatatanRilis(ambil("sidikSertifikat"), ambil("versionCode").toLong(), ambil("versionName"))
}

fun tulisCatatanRilis(berkas: Path, catatan: CatatanRilis) {
    berkas.toAbsolutePath().parent?.let { Files.createDirectories(it) }
    val isi = listOf(
        "# Rilis terakhir yang dibagikan (T-PS-3). Perbarui hanya setelah APK ini benar-benar dibagikan.",
        "sidikSertifikat=${catatan.sidikSertifikat}",
        "versionCode=${catatan.versionCode}",
        "versionName=${catatan.versionName}",
    )
    Files.writeString(berkas, isi.joinToString("\n", postfix = "\n"))
}
