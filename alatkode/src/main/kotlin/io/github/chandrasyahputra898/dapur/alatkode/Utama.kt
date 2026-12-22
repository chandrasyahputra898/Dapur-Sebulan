package io.github.chandrasyahputra898.dapur.alatkode

import java.nio.file.Path
import java.security.SecureRandom
import kotlin.system.exitProcess

/** Letak bawaan, dari akar repositori: daftar sidik ikut repositori, daftar kode diabaikan git. */
const val SIDIK_BAWAAN = "konten/sidik-kode.csv"
const val KODE_BAWAAN = "rahasia/kode-aktivasi"

/**
 * Menjalankan alat dengan [argumen] `--mulai YYYY-MM --bulan N [--sidik berkas] [--kode folder]`,
 * letak relatif dihitung dari [akar]. Memberi ringkasan untuk pemilik; gagal dengan pesan yang jelas.
 */
fun jalankan(argumen: List<String>, akar: Path, acak: SecureRandom): String = TODO()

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
