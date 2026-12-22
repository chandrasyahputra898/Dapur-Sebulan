package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/**
 * T-KN-8: lauk yang bisa dipasangkan dengan setidaknya satu sayur dalam [uangBelanja] untuk
 * [anggota] orang, dengan aturan HI-8 yang sama seperti Hari Ini: tanpa bahan di rumah, tanpa
 * riwayat, dan tanpa tidak doyan.
 */
fun laukYangCukup(uangBelanja: Int, anggota: Int, konten: Konten, harga: DaftarHarga): Set<MasakanId> =
    susunPasangan(
        masakan = konten.masakan,
        // Tanggal hanya dipakai untuk masa jeda, dan riwayatnya kosong.
        tanggal = TANGGAL_TANPA_RIWAYAT,
        uangBelanja = uangBelanja,
        anggota = anggota,
        konten = konten,
        harga = harga,
        diRumah = emptySet(),
        riwayat = emptyList(),
        laukSudahTampil = emptySet(),
    ).map { it.lauk }.toSet()

private val TANGGAL_TANPA_RIWAYAT: LocalDate = LocalDate.of(2000, 1, 1)
