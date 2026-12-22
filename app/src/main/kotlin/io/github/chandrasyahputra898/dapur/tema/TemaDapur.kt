package io.github.chandrasyahputra898.dapur.tema

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** Pasangan warna teks dan latarnya. Teks besar (minimal 18sp, atau 14sp tebal) cukup 3:1 (MT-7). */
data class PasanganKontras(val nama: String, val teks: Color, val latar: Color, val teksBesar: Boolean)

/** Gaya teks Panduan Gaya. */
object HurufDapur {
    val judulLayar: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val langkahResep: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val namaMasakan: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val isi: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val keterangan: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val tombol: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
    val labelTab: TextStyle get() = TODO("tema belum dibuat (tugas 53)")
}

fun tipografiDapur(): Typography = TODO("tema belum dibuat (tugas 53)")

fun pasanganKontras(): List<PasanganKontras> = TODO("tema belum dibuat (tugas 53)")

@Composable
fun TemaDapur(isi: @Composable () -> Unit): Unit = TODO("tema belum dibuat (tugas 53)")
