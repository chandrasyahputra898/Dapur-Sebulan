package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** PS-7: data harga dianggap lama kalau umurnya lebih dari sekian hari. */
const val UMUR_HARGA_LAMA_HARI = 90L

/** PS-7: baris harga lama yang ditutup muncul lagi setelah sekian hari. */
const val JEDA_HARGA_LAMA_HARI = 30L

/**
 * PS-7 dan T-PS-4: baris "Harga terakhir diperbarui" tampil di Hari Ini kalau data harga berumur lebih
 * dari 90 hari pada [hariIni], dan belum ditutup dalam 30 hari terakhir.
 */
fun tampilHargaLama(tanggalHarga: LocalDate?, hariIni: LocalDate, ditutupPada: LocalDate?): Boolean {
    if (tanggalHarga == null || !hariIni.isAfter(tanggalHarga.plusDays(UMUR_HARGA_LAMA_HARI))) return false
    return ditutupPada == null || !hariIni.isBefore(ditutupPada.plusDays(JEDA_HARGA_LAMA_HARI))
}
