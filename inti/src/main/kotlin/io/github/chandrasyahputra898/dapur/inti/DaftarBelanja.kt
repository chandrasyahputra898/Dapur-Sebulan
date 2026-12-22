package io.github.chandrasyahputra898.dapur.inti

/** Satu baris yang dibeli: nama bahan, kelompoknya (DB-1), takaran satuan pasar (DB-2), dan biayanya. */
data class BarisBelanja(
    val bahan: BahanId,
    val nama: String,
    val kelompok: KelompokBahan,
    val takaran: String,
    val biaya: Biaya,
)

/**
 * Isi layar dan teks Daftar Belanja untuk satu menu (PRD 5.5).
 *
 * [barang] sudah urut menurut DB-1. [sudahAda] berisi bahan menu yang ada di rumah dan
 * [cekDiRumah] berisi bumbu dapurnya (DB-3), keduanya dengan huruf awal kecil.
 */
data class DaftarBelanja(
    val anggota: Int,
    val menu: List<String>,
    val barang: List<BarisBelanja>,
    val sudahAda: List<String>,
    val cekDiRumah: List<String>,
    val biaya: Biaya,
) {
    /** T-DB-3: tidak ada yang perlu dibeli, jadi perkiraan dan tombol Kirim tidak ditampilkan. */
    val semuaSudahAda: Boolean get() = barang.isEmpty()
}

/** Menyusun daftar belanja [masakan] untuk [anggota] orang dari hasil [hitungBelanja]. */
fun susunDaftarBelanja(
    masakan: List<MasakanId>,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
): DaftarBelanja {
    val belanja = hitungBelanja(masakan, anggota, konten, harga, diRumah)
    val bahan = konten.bahan.associateBy { it.id }
    val dipakai = masakan.flatMap { id -> konten.masakan.first { it.id == id }.bahan.map { r -> bahan.getValue(r.bahan) } }
        .distinctBy { it.id }
        .sortedWith(URUTAN_DAFTAR)
    val biayaBarang = belanja.barang.associateBy { it.bahan }
    return DaftarBelanja(
        anggota = anggota,
        menu = masakan.map { id -> konten.masakan.first { it.id == id }.nama },
        barang = dipakai.mapNotNull { b ->
            biayaBarang[b.id]?.let { BarisBelanja(b.id, b.nama, b.kelompok, tulisTakaran(it.jumlahBeli, b.satuanPasar), it.biaya) }
        },
        sudahAda = dipakai.filter { !it.bumbuDapur && it.id in diRumah }.map { it.nama.hurufAwalKecil() },
        cekDiRumah = dipakai.filter { it.bumbuDapur }.map { it.nama.hurufAwalKecil() },
        biaya = belanja.biaya,
    )
}

/** DB-1: sayur, bumbu segar, lauk, lainnya, lalu menurut nama. */
private val URUTAN_DAFTAR: Comparator<Bahan> = compareBy<Bahan> { it.kelompok }.thenBy { it.nama.lowercase() }

private fun String.hurufAwalKecil(): String = replaceFirstChar { it.lowercaseChar() }

/** Satuan pasar yang ditulis sebagai jumlah kilonya (DB-2). */
private const val SATUAN_SEPEREMPAT_KILO = "1/4 kg"

private const val PEREMPAT_PER_KILO = 4

/** DB-2: "2 ikat", atau untuk satuan "1/4 kg": 1/4 kg, 1/2 kg, 3/4 kg, 1 kg, 1 1/4 kg, dan seterusnya. */
fun tulisTakaran(jumlahBeli: Int, satuanPasar: String): String {
    if (satuanPasar != SATUAN_SEPEREMPAT_KILO) return "$jumlahBeli $satuanPasar"
    val kilo = jumlahBeli / PEREMPAT_PER_KILO
    val pecahan = when (jumlahBeli % PEREMPAT_PER_KILO) {
        1 -> "1/4"
        2 -> "1/2"
        3 -> "3/4"
        else -> null
    }
    val angka = listOfNotNull(kilo.takeIf { it > 0 || pecahan == null }?.toString(), pecahan).joinToString(" ")
    return "$angka kg"
}

/** DB-6: teks biasa untuk menu bagikan Android, persis format T-DB-1. */
fun DaftarBelanja.teksKirim(): String {
    val bagian = mutableListOf<String>()
    bagian += "Belanja hari ini ($anggota orang)\nMenu: ${menu.joinToString(" + ")}"
    if (barang.isNotEmpty()) bagian += barang.joinToString("\n") { "- ${it.nama} ${it.takaran}" }
    val diRumah = listOfNotNull(
        sudahAda.takeIf { it.isNotEmpty() }?.let { "Sudah ada: ${it.joinToString(", ")}" },
        cekDiRumah.takeIf { it.isNotEmpty() }?.let { "Cek di rumah: ${it.joinToString(", ")}" },
    )
    if (diRumah.isNotEmpty()) bagian += diRumah.joinToString("\n")
    if (!semuaSudahAda) bagian += "Perkiraan: ${tampilkanBiaya(biaya)}"
    return bagian.joinToString("\n\n")
}
