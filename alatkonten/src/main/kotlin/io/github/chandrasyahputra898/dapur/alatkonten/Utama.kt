package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.alatkode.SidikBulan
import java.io.IOException
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlin.system.exitProcess

private const val PEMAKAIAN = """Pemakaian: alatkonten <lembar-kerja.xlsx> --foto <folder-foto> [pilihan]
  --db <konten.db>              tulis konten.db kalau semua pemeriksaan lulus
  --id-rilis <berkas>           T-KN-1: id rilis sebelumnya yang tidak boleh hilang
  --catat-id-rilis <berkas>     tulis id rilis ini kalau semua pemeriksaan lulus
  --tanggal-rilis <YYYY-MM-DD>  T-KN-10: harga tidak boleh lebih dari 30 hari sebelum tanggal ini
  --sidik <sidik-kode.csv>      BY-10: daftar sidik kode aktivasi untuk tabel kode_aktivasi"""

private val PILIHAN = setOf("--foto", "--db", "--id-rilis", "--catat-id-rilis", "--tanggal-rilis", "--sidik")

fun main(args: Array<String>) {
    exitProcess(jalankan(args.toList(), System.out, System.err))
}

/**
 * Membaca lembar kerja, memeriksanya (PRD 8), lalu menulis konten.db dan catatan id rilis kalau
 * semuanya lulus. Kode keluar: 0 lulus, 1 konten ditolak, 2 perintah salah.
 */
fun jalankan(args: List<String>, keluar: PrintStream, galat: PrintStream): Int {
    val pilihan = bacaPilihan(args)
    val lembar = pilihan?.get("")
    val foto = pilihan?.get("--foto")
    val tanggalRilis = try {
        pilihan?.get("--tanggal-rilis")?.let(LocalDate::parse)
    } catch (_: DateTimeParseException) {
        galat.println("--tanggal-rilis harus YYYY-MM-DD, tertulis \"${pilihan?.get("--tanggal-rilis")}\"")
        return 2
    }
    if (pilihan == null || lembar == null || foto == null) {
        galat.println(PEMAKAIAN)
        return 2
    }

    val kesalahan = try {
        when (val hasil = susunKonten(bacaXlsx(Path.of(lembar)))) {
            is HasilSusun.Gagal -> hasil.kesalahan
            is HasilSusun.Berhasil -> {
                val idRilis = pilihan["--id-rilis"]?.let { Files.readString(Path.of(it)) }
                val temuan = periksaKonten(hasil.konten, Path.of(foto), idRilis, tanggalRilis)
                if (temuan.isEmpty()) {
                    tulisHasil(hasil.konten.isi, pilihan, tanggalRilis, keluar)
                    return 0
                }
                temuan
            }
        }
    } catch (e: IOException) {
        galat.println("Lembar kerja tidak bisa dibaca: $e")
        return 1
    }
    galat.println("Konten ditolak, ${kesalahan.size} kesalahan di $lembar:")
    kesalahan.forEach { galat.println("- $it") }
    return 1
}

private fun tulisHasil(isi: IsiKontenDb, pilihan: Map<String, String>, tanggalRilis: LocalDate?, keluar: PrintStream) {
    val diperiksa = if (tanggalRilis == null) "T-KN-1 sampai T-KN-8" else "T-KN-1 sampai T-KN-8 dan T-KN-10"
    keluar.println(
        "Konten lulus $diperiksa: ${isi.masakan.size} masakan, ${isi.langkah.size} langkah, " +
            "${isi.bahan.size} bahan, ${isi.masakanBahan.size} bahan resep, ${isi.hargaAwal.size} harga.",
    )
    pilihan["--db"]?.let {
        tulisKontenDb(isi, Path.of(it))
        keluar.println("konten.db ditulis ke $it")
    }
    pilihan["--catat-id-rilis"]?.let {
        Files.writeString(Path.of(it), tulisIdRilis(isi))
        keluar.println("Id rilis ditulis ke $it")
    }
}

/** Satu lembar kerja (kunci "") dan pilihan bernilai. Null kalau ada yang tidak dikenal atau ganda. */
private fun bacaPilihan(args: List<String>): Map<String, String>? {
    val hasil = mutableMapOf<String, String>()
    var i = 0
    while (i < args.size) {
        val kunci = if (args[i] in PILIHAN) args[i] else ""
        if (kunci.isEmpty() && args[i].startsWith("--")) return null
        val nilai = if (kunci.isEmpty()) args[i] else args.getOrNull(i + 1) ?: return null
        if (hasil.put(kunci, nilai) != null) return null
        i += if (kunci.isEmpty()) 1 else 2
    }
    return hasil
}

/** BY-10: sidik 64 huruf heksadesimal dan masa berlaku sesuai bulannya; temuan tanpa memuat sidiknya. */
fun periksaDaftarSidik(daftar: List<SidikBulan>): List<String> = TODO()

/** BY-10: setiap rilis memuat kode untuk 36 bulan sejak bulan [tanggalRilis]. */
fun periksaSidikRilis(daftar: List<SidikBulan>, tanggalRilis: LocalDate): List<String> = TODO()
