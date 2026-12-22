package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate
import kotlin.random.Random

/**
 * Konten buatan seukuran rilis untuk uji kecepatan MT-3: 45 lauk, 25 sayur, dan 20 pelengkap dari
 * 40 bahan, dengan harga dan takaran acak yang tetap (seed tetap). Nama dan harganya hanya untuk
 * tes, bukan resep atau harga pasar.
 */
object KontenBesar {
    /** Batas MT-3: menyusun pilihan paling lama 500 milidetik. */
    const val BATAS_MS: Double = 500.0

    /** Jumlah skenario masukan yang diukur. */
    const val JUMLAH_SKENARIO: Int = 30

    val TANGGAL: LocalDate = LocalDate.of(2027, 2, 1)

    private const val SEED = 20_270_201
    private val acak = Random(SEED)

    private fun bahanBerbayar(awalan: String, jumlah: Int, kelompok: KelompokBahan, isi: Int, satuan: String) =
        (1..jumlah).map { Bahan(BahanId("${awalan}_$it"), "${awalan.replaceFirstChar(Char::uppercase)} $it", isi, false, kelompok, satuan) }

    private val lauk = bahanBerbayar("lauk", 12, KelompokBahan.LAUK, 250, "1/4 kg")
    private val sayur = bahanBerbayar("sayur", 14, KelompokBahan.SAYUR, 200, "ikat")
    private val segar = bahanBerbayar("segar", 4, KelompokBahan.BUMBU_SEGAR, 100, "ons")
    private val dapur = (1..10).map { Bahan(BahanId("dapur_$it"), "Bumbu dapur $it", 250, true, KelompokBahan.LAINNYA, "bungkus") }

    private fun pilih(daftar: List<Bahan>, dari: Int, sampai: Int): List<Bahan> = daftar.shuffled(acak).take(acak.nextInt(dari, sampai + 1))

    private fun resep(utama: List<Bahan>, utamaMin: Int, utamaMaks: Int): List<BahanResep> =
        pilih(utama, utamaMin, utamaMaks).map { BahanResep(it.id, it.isiPerSatuan * acak.nextInt(1, 4)) } +
            pilih(segar, 0, 2).map { BahanResep(it.id, 50) } +
            pilih(dapur, 2, 4).map { BahanResep(it.id, 10) }

    private fun masakan(awalan: String, jenis: JenisMasakan, jumlah: Int, bahan: () -> List<BahanResep>) =
        (1..jumlah).map { Masakan(MasakanId("$awalan$it"), "Masakan $awalan$it", jenis, bahan()) }

    val konten: Konten = Konten(
        masakan = masakan("L", JenisMasakan.LAUK, 45) { resep(lauk, 1, 2) } +
            masakan("S", JenisMasakan.SAYUR, 25) { resep(sayur, 1, 2) } +
            masakan("P", JenisMasakan.PELENGKAP, 20) { resep(lauk.take(4) + sayur.take(4), 1, 1) },
        bahan = lauk + sayur + segar + dapur,
    )

    val harga: DaftarHarga = DaftarHarga(
        (lauk + sayur + segar).associate { b ->
            val bawah = acak.nextInt(10, 120) * 100
            b.id to Harga(bawah, bawah + acak.nextInt(2, 20) * 100)
        },
    )

    private val berbayar = (lauk + sayur + segar).map { it.id }
    private val idLauk = konten.masakan.filter { it.jenis == JenisMasakan.LAUK }.map { it.id }

    /** Skenario ke-[i]: uang, anggota, centang, tidak doyan, dan riwayat seminggu yang berbeda-beda. */
    fun susun(i: Int): HasilPilihan {
        val r = Random(SEED + i)
        val riwayat = (1..7).map { hari ->
            val m = konten.masakan
            MenuDimasak(
                TANGGAL.minusDays(hari.toLong()),
                idLauk[r.nextInt(idLauk.size)],
                m.filter { it.jenis == JenisMasakan.SAYUR }[r.nextInt(25)].id,
                m.filter { it.jenis == JenisMasakan.PELENGKAP }.getOrNull(r.nextInt(25))?.id,
            )
        }
        return susunPilihan(
            tanggal = TANGGAL,
            uangBelanja = 25_000 + r.nextInt(0, 76) * 1_000,
            anggota = r.nextInt(2, 9),
            konten = konten,
            harga = harga,
            tersedia = BahanTersedia(diRumah = berbayar.shuffled(r).take(r.nextInt(0, 6)).toSet(), dijual = emptySet()),
            tidakDoyan = TidakDoyan(masakan = emptySet(), bahan = berbayar.shuffled(r).take(r.nextInt(0, 3)).toSet()),
            riwayat = riwayat,
            laukSudahTampil = idLauk.shuffled(r).take(r.nextInt(0, 6)).toSet(),
            urutan = urutanSeri(TANGGAL, i, konten),
        )
    }
}
