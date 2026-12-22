package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import io.github.chandrasyahputra898.dapur.inti.DaftarHarga
import io.github.chandrasyahputra898.dapur.inti.Konten

/** Isi konten.db dalam bentuk yang dipakai :inti. */
data class KontenBawaan(val konten: Konten, val harga: DaftarHarga)

/**
 * konten.db bawaan aplikasi (PRD 7.1): disalin dari aset, hanya dibaca, dan diganti utuh setiap
 * kali aplikasi dipasang atau diperbarui.
 */
class SumberKonten private constructor() : AutoCloseable {
    /** Semua masakan, bahan, dan harga awal. */
    suspend fun muat(): KontenBawaan = TODO("konten.db lewat Room belum dibuat (tugas 51)")

    override fun close() = TODO("konten.db lewat Room belum dibuat (tugas 51)")

    companion object {
        /** Membuka konten.db untuk pemasangan aplikasi yang sedang berjalan. */
        fun buka(context: Context): SumberKonten = TODO("konten.db lewat Room belum dibuat (tugas 51)")

        /** [versiPasang] berubah setiap kali APK dipasang atau diperbarui. */
        internal fun buka(context: Context, versiPasang: Long): SumberKonten =
            TODO("konten.db lewat Room belum dibuat (tugas 51)")
    }
}

/** Nama berkas salinan konten.db untuk satu pemasangan. */
internal fun berkasKonten(versiPasang: Long): String = "konten-$versiPasang.db"
