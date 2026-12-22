package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** Hak ibu memakai aplikasi menurut masa gratis dan aktivasi (PRD 6.1 dan 6.2). */
sealed interface HakPakai {
    /** Masih masa gratis, dengan [sisaHari] termasuk hari ini. */
    data class Gratis(val sisaHari: Int) : HakPakai

    /** Masa gratis habis dan belum ada kode aktivasi. */
    data object Habis : HakPakai

    /** Kode aktivasi sudah diterima: aktif selamanya. */
    data object Aktif : HakPakai
}

/**
 * Hak pakai pada [hariIni]. Masa gratis yang belum dimulai ([mulai] kosong, sebelum Hari Ini pertama
 * kali tampil) dihitung penuh. Tanggal HP yang dimundurkan memakai [terakhirDibuka] (BY-2).
 */
fun hakPakai(mulai: LocalDate?, terakhirDibuka: LocalDate?, hariIni: LocalDate, sudahAktif: Boolean): HakPakai = TODO()

/** BY-3: baris "Sisa gratis" tampil di Hari Ini. */
val HakPakai.tampilSisaGratis: Boolean get() = TODO()

/** PRD 6.2: tiga pilihan dan Ganti Pilihan hanya selama masa gratis atau setelah aktif. */
val HakPakai.bolehPilihMenu: Boolean get() = TODO()

/** PRD 6.2: setelah masa gratis habis, hanya resep yang pernah [dibuka] yang terbuka. */
fun HakPakai.resepTerbuka(masakan: MasakanId, dibuka: Set<MasakanId>): Boolean = TODO()
