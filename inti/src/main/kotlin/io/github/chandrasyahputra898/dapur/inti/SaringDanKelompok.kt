package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** Kelompok pasangan menurut HI-9, berurutan dari yang didahulukan. */
internal enum class Kelompok { BELUM_TAMPIL, SUDAH_TAMPIL, DALAM_JEDA }

/** Satu pasangan lauk dan sayur yang batas atasnya cukup (HI-8). */
internal data class Pasangan(
    val lauk: MasakanId,
    val sayur: MasakanId,
    val biaya: Biaya,
    val kelompok: Kelompok,
    /** Tanggal masak terbaru di antara lauk dan sayur yang masih dalam jeda; null kalau tidak ada. */
    val dimasakTerakhir: LocalDate?,
)

@Suppress("UNUSED_PARAMETER")
internal fun saringTidakDoyan(konten: Konten, tidakDoyan: TidakDoyan): List<Masakan> = TODO("HI-7")

@Suppress("UNUSED_PARAMETER")
internal fun susunPasangan(
    masakan: List<Masakan>,
    tanggal: LocalDate,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
    riwayat: List<MenuDimasak>,
    laukSudahTampil: Set<MasakanId>,
): List<Pasangan> = TODO("HI-8 sampai HI-10")
