package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/**
 * Menyusun tiga pilihan menu untuk satu hari (PRD bagian 4, bentuk di PRD 9).
 * Tanggal dan urutan pemutus seri masuk lewat parameter, tidak pernah diambil sendiri,
 * supaya masukan yang sama selalu memberi hasil yang sama (T-HI-P4).
 *
 * Aturannya diisi bertahap lewat tes: tugas 40 sampai 45.
 */
@Suppress("UNUSED_PARAMETER")
fun susunPilihan(
    tanggal: LocalDate,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    tersedia: BahanTersedia,
    tidakDoyan: TidakDoyan,
    riwayat: List<MenuDimasak>,
    laukSudahTampil: Set<MasakanId>,
    urutan: PengurutSeri,
): HasilPilihan {
    val masakan = saringTidakDoyan(konten, tidakDoyan)
    if (masakan.none { it.jenis == JenisMasakan.LAUK } || masakan.none { it.jenis == JenisMasakan.SAYUR }) {
        return HasilPilihan.Habis
    }
    TODO("Pemilihan pasangan belum ada (tugas 43-45)")
}
