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
): HasilPilihan = TODO("Aturan susunPilihan belum ada (tugas 40-45)")
