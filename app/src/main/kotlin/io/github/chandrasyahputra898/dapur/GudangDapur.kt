package io.github.chandrasyahputra898.dapur

import android.content.Context
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import java.time.LocalDate

/** Yang dibaca saat aplikasi dibuka. [pengaturan] null berarti Pertanyaan Awal belum dijawab. */
data class DataAwal(val konten: KontenBawaan, val pengaturan: Pengaturan?)

/** Penyimpanan yang dipakai tampilan: konten.db dan pengguna.db. */
interface GudangDapur {
    suspend fun muat(): DataAwal

    /** Jawaban Pertanyaan Awal (AW-2, AW-3). */
    suspend fun simpanJawaban(uangBelanja: Int, anggota: Int)

    /** Hari Ini menampilkan hasil: masa gratis dimulai kalau belum (AW-5). */
    suspend fun catatHariIniTampil()
}

/** [GudangDapur] di HP: setiap urusan membuka dan menutup database sendiri. */
class GudangAndroid(private val context: Context, private val hariIni: () -> LocalDate = LocalDate::now) : GudangDapur {
    override suspend fun muat(): DataAwal = TODO("Pertanyaan Awal belum dibuat (tugas 54)")

    override suspend fun simpanJawaban(uangBelanja: Int, anggota: Int): Unit = TODO("Pertanyaan Awal belum dibuat (tugas 54)")

    override suspend fun catatHariIniTampil(): Unit = TODO("Pertanyaan Awal belum dibuat (tugas 54)")
}
