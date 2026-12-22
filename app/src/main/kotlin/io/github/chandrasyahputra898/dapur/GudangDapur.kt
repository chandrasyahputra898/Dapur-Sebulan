package io.github.chandrasyahputra898.dapur

import android.content.Context
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.data.SumberPengguna
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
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

    /**
     * Pilihan Hari Ini untuk [tanggal]: yang sudah tersimpan untuk tanggal itu, atau disusun dengan
     * urutan seri tanggal itu lalu disimpan, supaya sama sepanjang hari (HI-16, HI-19).
     */
    suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan): HasilPilihan
}

/** [GudangDapur] di HP: setiap urusan membuka dan menutup database sendiri. */
class GudangAndroid(private val context: Context, private val hariIni: () -> LocalDate = JamDapur::hariIni) : GudangDapur {
    override suspend fun muat(): DataAwal {
        val konten = SumberKonten.buka(context).use { it.muat() }
        return DataAwal(konten, pengguna { it.pengaturan() })
    }

    override suspend fun simpanJawaban(uangBelanja: Int, anggota: Int) = pengguna {
        val lama = it.pengaturan()
        it.simpanPengaturan(
            Pengaturan(
                uangBelanja = uangBelanja,
                anggota = anggota,
                pengingatAktif = lama?.pengingatAktif ?: AngkaTetap.PENGINGAT_AKTIF_AWAL,
                jamPengingat = lama?.jamPengingat ?: AngkaTetap.JAM_PENGINGAT_AWAL,
            ),
        )
    }

    override suspend fun catatHariIniTampil() = pengguna {
        if (it.masaGratis() == null) {
            val tanggal = hariIni()
            it.simpanMasaGratis(MasaGratis(tanggalMulai = tanggal, tanggalTerakhirDibuka = tanggal))
        }
    }

    override suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan): HasilPilihan = TODO("Hari Ini belum dibuat (tugas 55)")

    private suspend fun <T> pengguna(blok: suspend (SumberPengguna) -> T): T = SumberPengguna.buka(context).use { blok(it) }
}
