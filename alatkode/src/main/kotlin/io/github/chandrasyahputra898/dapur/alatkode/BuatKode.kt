package io.github.chandrasyahputra898.dapur.alatkode

import io.github.chandrasyahputra898.dapur.inti.HURUF_KODE
import io.github.chandrasyahputra898.dapur.inti.PANJANG_KODE
import io.github.chandrasyahputra898.dapur.inti.SidikKode
import io.github.chandrasyahputra898.dapur.inti.masaKode
import io.github.chandrasyahputra898.dapur.inti.sidikKode
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.security.SecureRandom
import java.time.LocalDate
import java.time.YearMonth

/** Kode satu bulan, hanya untuk pemilik (BY-12). */
data class KodeBulan(val bulan: YearMonth, val kode: String)

/** Sidik satu bulan beserta masa berlakunya, untuk konten.db (BY-10). */
data class SidikBulan(val bulan: YearMonth, val sidik: SidikKode)

/** Hasil satu kali menjalankan alat: kode bulan baru dan seluruh daftar sidik (lama ditambah baru). */
data class HasilKode(val baru: List<KodeBulan>, val sidik: List<SidikBulan>)

/** BY-7: satu kode XXXX-XXXX-XXXX dari [HURUF_KODE] dengan pengacak kriptografis. */
fun buatKode(acak: SecureRandom): String =
    String(CharArray(PANJANG_KODE) { HURUF_KODE[acak.nextInt(HURUF_KODE.length)] }).chunked(PANJANG_KODE / 3).joinToString("-")

/**
 * BY-8 dan BY-10: kode untuk [jumlahBulan] bulan sejak [mulai]. Bulan yang sudah ada di [lama] tidak
 * dibuat ulang, supaya kode yang pernah dibagikan tetap berlaku; semua kode berbeda.
 */
fun susunKode(mulai: YearMonth, jumlahBulan: Int, lama: List<SidikBulan>, acak: SecureRandom): HasilKode {
    val sudahAda = lama.map { it.bulan }.toSet()
    val sidikTerpakai = lama.map { it.sidik.sidik }.toMutableSet()
    val baru = (0L until jumlahBulan).map { mulai.plusMonths(it) }.filter { it !in sudahAda }.map { bulan ->
        var kode = buatKode(acak)
        while (!sidikTerpakai.add(sidikKode(kode))) kode = buatKode(acak)
        KodeBulan(bulan, kode)
    }
    val sidik = (lama + baru.map { SidikBulan(it.bulan, masaKode(it.bulan, sidikKode(it.kode))) }).sortedBy { it.bulan }
    return HasilKode(baru, sidik)
}

private const val KEPALA_SIDIK = "bulan,sidik,berlaku_dari,berlaku_sampai"
private const val KEPALA_KODE = "bulan,kode,berlaku_dari,berlaku_sampai"

/** Daftar sidik CSV: bulan,sidik,berlaku_dari,berlaku_sampai. Kosong kalau berkasnya belum ada. */
fun bacaSidik(berkas: Path): List<SidikBulan> {
    if (!Files.exists(berkas)) return emptyList()
    val baris = Files.readAllLines(berkas).filter { it.isNotBlank() }
    check(baris.firstOrNull() == KEPALA_SIDIK) { "Kepala $berkas harus $KEPALA_SIDIK" }
    return baris.drop(1).map { b ->
        val (bulan, sidik, dari, sampai) = b.split(',').map(String::trim)
        SidikBulan(YearMonth.parse(bulan), SidikKode(sidik, LocalDate.parse(dari), LocalDate.parse(sampai)))
    }
}

/** Ditulis ke berkas sementara dulu, lalu diganti utuh, supaya tidak pernah ada daftar setengah jadi. */
fun tulisSidik(berkas: Path, daftar: List<SidikBulan>) {
    val tujuan = berkas.toAbsolutePath()
    Files.createDirectories(tujuan.parent)
    val sementara = Files.createTempFile(tujuan.parent, "sidik", ".sementara")
    try {
        val isi = daftar.map { "${it.bulan},${it.sidik.sidik},${it.sidik.berlakuDari},${it.sidik.berlakuSampai}" }
        Files.write(sementara, listOf(KEPALA_SIDIK) + isi)
        Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING)
    } finally {
        Files.deleteIfExists(sementara)
    }
}

/**
 * Daftar kode untuk pemilik di [folder], satu berkas per kali menjalankan alat. Ditolak kalau
 * berkasnya bisa ikut ter-commit (BY-12).
 */
fun tulisKode(folder: Path, baru: List<KodeBulan>): Path {
    require(baru.isNotEmpty()) { "Tidak ada kode baru untuk ditulis." }
    val berkas = folder.toAbsolutePath().resolve("kode-aktivasi-${baru.first().bulan}-${baru.last().bulan}.csv")
    pastikanDiabaikanGit(berkas)
    Files.createDirectories(berkas.parent)
    val isi = baru.map { k ->
        val masa = masaKode(k.bulan, "")
        "${k.bulan},${k.kode},${masa.berlakuDari},${masa.berlakuSampai}"
    }
    // Tidak pernah menimpa daftar kode yang sudah ada.
    Files.write(berkas, listOf(KEPALA_KODE) + isi, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
    return berkas
}

/**
 * BY-12: gagal kalau [berkas] ada di dalam repositori git dan tidak diabaikan .gitignore. Kalau git
 * tidak bisa ditanya, dianggap tidak diabaikan.
 */
fun pastikanDiabaikanGit(berkas: Path) {
    val mutlak = berkas.toAbsolutePath().normalize()
    val akar = generateSequence(mutlak.parent) { it.parent }.firstOrNull { Files.exists(it.resolve(".git")) } ?: return
    val relatif = akar.relativize(mutlak).toString().replace('\\', '/')
    val keluar = runCatching {
        val proses = ProcessBuilder("git", "check-ignore", "-q", "--no-index", relatif)
            .directory(akar.toFile())
            .redirectErrorStream(true)
            .start()
        proses.inputStream.readAllBytes()
        proses.waitFor()
    }.getOrDefault(-1)
    check(keluar == 0) {
        "Daftar kode tidak boleh ditulis ke $mutlak karena bisa ikut ter-commit. Pakai folder $KODE_BAWAAN atau folder di luar repositori."
    }
}
