package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** Harga satu satuan pasar dalam rupiah bulat (HG-1, HI-5). */
data class Harga(
    val bawah: Int,
    val atas: Int,
)

/**
 * Harga yang berlaku untuk setiap bahan berbayar. Harga yang dibetulkan ibu sudah digabung
 * di sini sebagai bawah dan atas sekaligus (HG-2), jadi aturan tidak perlu tahu asalnya.
 */
data class DaftarHarga(
    val harga: Map<BahanId, Harga>,
)

/** Centangan di layar Ada Bahan Apa (BA, istilah 4.1). */
data class BahanTersedia(
    val diRumah: Set<BahanId> = emptySet(),
    val dijual: Set<BahanId> = emptySet(),
)

/** Selera keluarga (HI-7): masakan dan bahan yang tidak pernah boleh tampil. */
data class TidakDoyan(
    val masakan: Set<MasakanId> = emptySet(),
    val bahan: Set<BahanId> = emptySet(),
)

/** Satu baris riwayat_masak (PRD 7.2), dipakai untuk masa jeda (HI-10). */
data class MenuDimasak(
    val tanggal: LocalDate,
    val lauk: MasakanId,
    val sayur: MasakanId,
    val pelengkap: MasakanId? = null,
)

/**
 * Urutan pemutus seri (HI-16): masakan yang lebih dulu di [urutan] menang. Di produksi
 * urutannya acak dari tanggal dan jumlah tekan Ganti; di tes dimasukkan langsung.
 */
data class PengurutSeri(
    val urutan: List<MasakanId>,
) {
    /** Letak pertama setiap id di [urutan], seperti indexOf (MT-3: dipakai berulang saat membandingkan). */
    internal val peringkatMenurutId: Map<MasakanId, Int> by lazy {
        HashMap<MasakanId, Int>().also { peta -> urutan.forEachIndexed { i, id -> peta.putIfAbsent(id, i) } }
    }
}
