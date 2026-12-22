package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * BY-1 dan BY-2: masa gratis aktif selama [AngkaTetap.HARI_GRATIS] hari kalender termasuk hari
 * pertama. Kalau tanggal HP dimundurkan sebelum [terakhirDibuka], yang dipakai tanggal terakhir itu.
 */
fun masaGratisAktif(mulai: LocalDate, terakhirDibuka: LocalDate, hariIni: LocalDate): Boolean =
    sisaHariGratis(mulai, terakhirDibuka, hariIni) > 0

/** BY-1 dan BY-2: sisa hari masa gratis, termasuk hari ini; 0 kalau sudah habis. */
fun sisaHariGratis(mulai: LocalDate, terakhirDibuka: LocalDate, hariIni: LocalDate): Int {
    val dipakai = maxOf(hariIni, terakhirDibuka)
    return (AngkaTetap.HARI_GRATIS - ChronoUnit.DAYS.between(mulai, dipakai)).coerceIn(0, AngkaTetap.HARI_GRATIS).toInt()
}

/** BY-3: baris "Sisa gratis" tampil di Hari Ini mulai 3 hari sebelum habis, selama belum habis. */
fun tampilSisaGratis(mulai: LocalDate, terakhirDibuka: LocalDate, hariIni: LocalDate): Boolean =
    sisaHariGratis(mulai, terakhirDibuka, hariIni) in 1..AngkaTetap.HARI_SISA_GRATIS_TAMPIL

/** PG-3: pengingat berikutnya pada [jam], hari ini kalau belum lewat, kalau sudah besok. */
fun waktuPengingatBerikut(sekarang: LocalDateTime, jam: LocalTime): LocalDateTime {
    val hariIni = sekarang.toLocalDate().atTime(jam)
    return if (sekarang < hariIni) hariIni else hariIni.plusDays(1)
}

/**
 * PG-3 dan PG-4: pengingat untuk [tanggalTujuan] dikirim kalau pengingat [aktif], hari ini masih
 * [tanggalTujuan] (yang terlambat sampai besok dilewati, jadi paling banyak satu sehari), menu hari
 * ini belum dipilih, dan masa gratis masih aktif atau ibu sudah membeli.
 */
fun bolehKirimPengingat(
    aktif: Boolean,
    tanggalTujuan: LocalDate,
    hariIni: LocalDate,
    menuSudahDipilih: Boolean,
    gratisAktif: Boolean,
    sudahBeli: Boolean,
): Boolean = aktif && tanggalTujuan == hariIni && !menuSudahDipilih && (gratisAktif || sudahBeli)

/**
 * PG-1: tawaran pengingat di Hari Ini muncul hanya pada hari kedua sejak [tanggalMulai] (hari Hari Ini
 * pertama tampil), selama pengingat belum aktif dan tawarannya belum dijawab atau ditutup.
 */
fun tawarkanPengingat(tanggalMulai: LocalDate?, hariIni: LocalDate, pengingatAktif: Boolean, tawaranSelesai: Boolean): Boolean =
    tanggalMulai != null && hariIni == tanggalMulai.plusDays(1) && !pengingatAktif && !tawaranSelesai
