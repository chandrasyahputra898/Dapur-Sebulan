package io.github.chandrasyahputra898.dapur.alatrilis

import java.nio.file.Path

/** Satu kode asli dari daftar kode pemilik, hanya untuk dicari; tidak pernah dicetak. */
class KodeAsli(val bulan: String, val kode: String) {
    override fun toString() = "KodeAsli($bulan)"
}

/** Kode asli dari semua berkas kode-aktivasi*.csv di [folder] (BY-12). Kosong kalau foldernya tidak ada. */
fun bacaKodeAsli(folder: Path): List<KodeAsli> = TODO()

/** T-BY-14: kode asli di isi setiap entri APK, dengan atau tanpa tanda hubung. Temuan tanpa kodenya. */
fun cariKodeDiApk(apk: Path, kode: List<KodeAsli>): List<String> = TODO()

/** T-BY-14: kode asli di berkas yang dilacak git, di pohon kerja dan di seluruh riwayatnya. */
fun cariKodeDiRepo(akar: Path, kode: List<KodeAsli>): List<String> = TODO()

/** T-BY-14 tanpa daftar kode: tidak ada berkas daftar kode yang dilacak git atau ikut di APK. */
fun cariBerkasKode(akar: Path, apk: Path): List<String> = TODO()
