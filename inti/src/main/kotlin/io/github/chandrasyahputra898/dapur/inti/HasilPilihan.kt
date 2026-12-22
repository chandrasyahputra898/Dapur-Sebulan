package io.github.chandrasyahputra898.dapur.inti

/** Biaya asli dalam rupiah bulat, sebelum dibulatkan untuk tampil (HI-5, HI-6). */
data class Biaya(
    val bawah: Int,
    val atas: Int,
)

/** Satu kartu di layar Hari Ini: lauk + sayur, boleh ditambah pelengkap (istilah 4.1). */
data class Pilihan(
    val lauk: MasakanId,
    val sayur: MasakanId,
    val pelengkap: MasakanId?,
    val biaya: Biaya,
    val palingHemat: Boolean,
)

/** Hasil susunPilihan (PRD 4.5). */
sealed interface HasilPilihan {
    /** Tiga pilihan. */
    data class Lengkap(val pilihan: List<Pilihan>) : HasilPilihan

    /** Satu atau dua pilihan. */
    data class Sebagian(val pilihan: List<Pilihan>) : HasilPilihan

    /** Tidak ada pasangan yang cukup: menu termurah tanpa pelengkap dan kekurangannya. */
    data class Kurang(val menu: Pilihan, val kekuranganRupiah: Int) : HasilPilihan

    /**
     * Tidak ada lauk atau tidak ada sayur yang tersisa setelah HI-7. [laukHabis] dan [sayurHabis]
     * menunjukkan yang mana, supaya pesannya bisa menyebutnya (14-Semua-Tidak-Doyan).
     */
    data class Habis(val laukHabis: Boolean, val sayurHabis: Boolean) : HasilPilihan
}
