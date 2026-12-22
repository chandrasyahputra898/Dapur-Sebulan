package io.github.chandrasyahputra898.dapur.alatkonten

import java.nio.file.Path

/**
 * Membaca lembar kerja .xlsx unduhan Google Sheets. Baris 1 setiap tab adalah judul kolom.
 * Baris yang semua selnya kosong dilewati; centang kosong (FALSE) dihitung kosong, karena
 * Google Sheets menulis FALSE di setiap baris yang diberi kotak centang.
 */
fun bacaXlsx(berkas: Path): LembarKerja = TODO("Baca xlsx belum dibuat (tugas 49)")
