package io.github.chandrasyahputra898.dapur.alatkonten

import java.nio.file.Path
import kotlin.system.exitProcess

/** Pemakaian: alatkonten <lembar-kerja.xlsx> <konten.db> */
fun main(args: Array<String>) {
    if (args.size != 2) {
        System.err.println("Pemakaian: alatkonten <lembar-kerja.xlsx> <konten.db>")
        exitProcess(2)
    }
    when (val hasil = susunKonten(bacaXlsx(Path.of(args[0])))) {
        is HasilSusun.Gagal -> {
            System.err.println("Lembar kerja ditolak, ${hasil.kesalahan.size} kesalahan:")
            hasil.kesalahan.forEach { System.err.println("- $it") }
            exitProcess(1)
        }
        is HasilSusun.Berhasil -> {
            val isi = hasil.konten.isi
            tulisKontenDb(isi, Path.of(args[1]))
            println(
                "konten.db dibuat: ${isi.masakan.size} masakan, ${isi.langkah.size} langkah, " +
                    "${isi.bahan.size} bahan, ${isi.masakanBahan.size} bahan resep, ${isi.hargaAwal.size} harga.",
            )
        }
    }
}
