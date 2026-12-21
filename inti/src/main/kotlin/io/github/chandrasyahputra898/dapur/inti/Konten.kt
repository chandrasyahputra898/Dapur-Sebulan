package io.github.chandrasyahputra898.dapur.inti

/** id masakan tetap dari konten.db, misalnya "L001" (DT-1). */
@JvmInline
value class MasakanId(val nilai: String)

/** id bahan tetap dari konten.db, misalnya "tempe" (DT-1). */
@JvmInline
value class BahanId(val nilai: String)

enum class JenisMasakan { LAUK, SAYUR, PELENGKAP }

/**
 * Bahan seperti dijual di pasar. [isiPerSatuan] dalam satuan dasar (gram, ml, atau butir)
 * per satu satuan pasar, misalnya cabai 100 gram per ons.
 */
data class Bahan(
    val id: BahanId,
    val nama: String,
    val isiPerSatuan: Int,
    val bumbuDapur: Boolean,
)

/** Kebutuhan satu bahan untuk [AngkaTetap.PORSI_RESEP] porsi, dalam satuan dasar. */
data class BahanResep(
    val bahan: BahanId,
    val jumlah: Int,
)

data class Masakan(
    val id: MasakanId,
    val nama: String,
    val jenis: JenisMasakan,
    val bahan: List<BahanResep>,
)

/**
 * Isi konten.db yang dibutuhkan aturan inti. Kebenaran isinya (id unik, jumlah lebih dari nol,
 * bahan terdaftar) diperiksa alat konten saat build (T-KN-1 sampai T-KN-10), bukan di sini.
 */
data class Konten(
    val masakan: List<Masakan>,
    val bahan: List<Bahan>,
)
