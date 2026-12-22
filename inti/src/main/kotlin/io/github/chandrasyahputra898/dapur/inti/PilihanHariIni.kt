package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate
import java.util.Collections
import java.util.Random

/** Satu menu yang disimpan untuk hari ini (HI-19): lauk + sayur, boleh ditambah pelengkap. */
data class Menu(
    val lauk: MasakanId,
    val sayur: MasakanId,
    val pelengkap: MasakanId? = null,
)

/**
 * Urutan pemutus seri di produksi (HI-16): urutan acak semua masakan yang ditentukan dari
 * [tanggal] dan [putaran] (berapa kali Ganti ditekan hari itu). Masukan yang sama selalu memberi
 * urutan yang sama, apa pun urutan masakan di konten.
 */
fun urutanSeri(tanggal: LocalDate, putaran: Int, konten: Konten): PengurutSeri {
    val urutan = konten.masakan.map { it.id }.sortedBy { it.nilai }.toMutableList()
    // java.util.Random dan Collections.shuffle punya algoritma baku, jadi hasilnya sama di JVM dan di HP.
    Collections.shuffle(urutan, Random(tanggal.toEpochDay() * PENGALI_TANGGAL + putaran))
    return PengurutSeri(urutan)
}

/** Bilangan prima di atas jumlah Ganti yang masuk akal sehari, supaya tanggal dan putaran tidak bertabrakan. */
private const val PENGALI_TANGGAL = 1_000_003L

/**
 * Kartu Hari Ini dari menu yang sudah tersimpan untuk hari ini (HI-19): menunya tidak disusun
 * ulang, hanya biayanya dihitung dengan harga dan centang saat ini, lalu label "Paling hemat"
 * diberikan lagi (HI-18). Tiga menu berarti LENGKAP, kurang dari itu SEBAGIAN.
 */
fun pilihanDariSimpanan(
    menu: List<Menu>,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
): HasilPilihan {
    require(menu.isNotEmpty()) { "pilihan tersimpan kosong" }
    val pilihan = menu.map {
        val biaya = hitungBelanja(listOfNotNull(it.lauk, it.sayur, it.pelengkap), anggota, konten, harga, diRumah).biaya
        Pilihan(it.lauk, it.sayur, it.pelengkap, biaya, palingHemat = false)
    }
    val berlabel = beriLabelPalingHemat(pilihan)
    return if (berlabel.size == AngkaTetap.JUMLAH_PILIHAN) HasilPilihan.Lengkap(berlabel) else HasilPilihan.Sebagian(berlabel)
}
