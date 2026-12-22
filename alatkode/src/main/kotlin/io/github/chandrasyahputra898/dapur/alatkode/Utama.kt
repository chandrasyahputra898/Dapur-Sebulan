package io.github.chandrasyahputra898.dapur.alatkode

import java.nio.file.Path
import java.security.SecureRandom
import java.time.YearMonth
import kotlin.system.exitProcess

/** Letak bawaan, dari akar repositori: daftar sidik ikut repositori, daftar kode diabaikan git. */
const val SIDIK_BAWAAN = "konten/sidik-kode.csv"
const val KODE_BAWAAN = "rahasia/kode-aktivasi"

/**
 * Menjalankan alat dengan [argumen] `--mulai YYYY-MM --bulan N [--sidik berkas] [--kode folder]`,
 * letak relatif dihitung dari [akar]. Memberi ringkasan untuk pemilik; gagal dengan pesan yang jelas.
 */
fun jalankan(argumen: List<String>, akar: Path, acak: SecureRandom): String {
    require(argumen.size % 2 == 0 && argumen.chunked(2).all { it[0].startsWith("--") }) { CARA_PAKAI }
    val nilai = argumen.chunked(2).associate { it[0] to it[1] }
    require(nilai.keys.all { it in SAKLAR }) { CARA_PAKAI }
    val mulai = nilai["--mulai"]?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
        ?: throw IllegalArgumentException("--mulai harus berbentuk YYYY-MM.\n$CARA_PAKAI")
    val jumlahBulan = nilai["--bulan"]?.toIntOrNull()?.takeIf { it in 1..BULAN_PALING_BANYAK }
        ?: throw IllegalArgumentException("--bulan harus angka 1 sampai $BULAN_PALING_BANYAK.\n$CARA_PAKAI")
    val berkasSidik = akar.resolve(nilai["--sidik"] ?: SIDIK_BAWAAN)
    val folderKode = akar.resolve(nilai["--kode"] ?: KODE_BAWAAN)
    val hasil = susunKode(mulai, jumlahBulan, bacaSidik(berkasSidik), acak)
    // Daftar kode ditulis lebih dulu: kalau ditolak, daftar sidik tidak berubah.
    val berkasKode = if (hasil.baru.isEmpty()) null else tulisKode(folderKode, hasil.baru)
    tulisSidik(berkasSidik, hasil.sidik)
    return buildString {
        appendLine("${hasil.baru.size} kode baru; daftar sidik berisi ${hasil.sidik.size} bulan: $berkasSidik")
        if (berkasKode != null) {
            appendLine("Daftar kode untuk pemilik: $berkasKode")
            append("Simpan salinannya di luar repositori dan jangan dibagikan selain ke pembeli bulan itu.")
        }
    }
}

private val SAKLAR = setOf("--mulai", "--bulan", "--sidik", "--kode")
private const val BULAN_PALING_BANYAK = 120
private const val CARA_PAKAI =
    "Cara pakai: --mulai YYYY-MM --bulan N [--sidik $SIDIK_BAWAAN] [--kode $KODE_BAWAAN]"

fun main(args: Array<String>) {
    try {
        println(jalankan(args.toList(), Path.of("").toAbsolutePath(), SecureRandom()))
    } catch (e: IllegalArgumentException) {
        System.err.println(e.message)
        exitProcess(1)
    } catch (e: IllegalStateException) {
        System.err.println(e.message)
        exitProcess(1)
    }
}
