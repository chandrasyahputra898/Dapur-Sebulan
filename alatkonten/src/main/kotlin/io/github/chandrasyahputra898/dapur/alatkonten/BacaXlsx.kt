package io.github.chandrasyahputra898.dapur.alatkonten

import org.dhatim.fastexcel.reader.Cell
import org.dhatim.fastexcel.reader.CellType
import org.dhatim.fastexcel.reader.ReadableWorkbook
import org.dhatim.fastexcel.reader.Row
import org.dhatim.fastexcel.reader.Sheet
import java.nio.file.Path

/**
 * Membaca lembar kerja .xlsx unduhan Google Sheets. Baris 1 setiap tab adalah judul kolom.
 * Baris yang semua selnya kosong dilewati; centang kosong (FALSE) dihitung kosong, karena
 * Google Sheets menulis FALSE di setiap baris yang diberi kotak centang.
 */
fun bacaXlsx(berkas: Path): LembarKerja =
    ReadableWorkbook(berkas.toFile()).use { buku ->
        LembarKerja(buku.sheets.toList().associate { lembar -> lembar.name to bacaTab(lembar) })
    }

private fun bacaTab(lembar: Sheet): Tab {
    val semua = lembar.read()
    val barisJudul = semua.firstOrNull { it.rowNum == 1 } ?: return Tab(emptyList(), emptyList())
    val judul = (0 until barisJudul.cellCount).map { teksSel(barisJudul, it) }
    val kolom = judul.withIndex().filter { it.value.isNotEmpty() }
    val baris = semua
        .filter { it.rowNum > 1 && !kosong(it) }
        .map { row -> Baris(row.rowNum, kolom.associate { (i, nama) -> nama to teksSel(row, i) }) }
    return Tab(kolom.map { it.value }, baris)
}

private fun kosong(row: Row): Boolean = (0 until row.cellCount).all { i ->
    val sel = row.getOptionalCell(i).orElse(null)
    sel == null || teksSel(row, i).isEmpty() || (sel.type == CellType.BOOLEAN && !sel.asBoolean())
}

/** Teks satu sel: angka tanpa ".0", centang TRUE atau FALSE, rumus memakai hasil terakhirnya. */
private fun teksSel(row: Row, kolom: Int): String {
    val sel: Cell = row.getOptionalCell(kolom).orElse(null) ?: return ""
    return when (sel.type) {
        CellType.EMPTY -> ""
        CellType.BOOLEAN -> if (sel.asBoolean()) "TRUE" else "FALSE"
        CellType.NUMBER -> sel.asNumber().stripTrailingZeros().toPlainString()
        else -> sel.text.orEmpty().trim()
    }
}
