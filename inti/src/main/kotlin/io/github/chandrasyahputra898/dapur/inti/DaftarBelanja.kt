package io.github.chandrasyahputra898.dapur.inti

/** Satu baris yang dibeli: nama bahan, takaran satuan pasar (DB-2), dan biayanya. */
data class BarisBelanja(
    val bahan: BahanId,
    val nama: String,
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
): DaftarBelanja = TODO()

/** DB-2: "2 ikat", atau untuk satuan "1/4 kg": 1/4 kg, 1/2 kg, 3/4 kg, 1 kg, 1 1/4 kg, dan seterusnya. */
fun tulisTakaran(jumlahBeli: Int, satuanPasar: String): String = TODO()

/** DB-6: teks biasa untuk menu bagikan Android, persis format T-DB-1. */
fun DaftarBelanja.teksKirim(): String = TODO()
