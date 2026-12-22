package io.github.chandrasyahputra898.dapur

import android.content.Context
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.PilihanHari
import io.github.chandrasyahputra898.dapur.data.PilihanTersimpan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.data.SumberPengguna
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.HasilGanti
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.denganHargaIbu
import io.github.chandrasyahputra898.dapur.inti.pilihanDariSimpanan
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.urutanSeri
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

    /**
     * Uang belanja diubah dari Hari Ini: langsung disimpan sebagai angka tetap (HI-21), lalu pilihan
     * [tanggal] disusun ulang dengan catatan tampil dikosongkan (HI-19, HI-20).
     */
    suspend fun ubahUangBelanja(uangBelanja: Int, tanggal: LocalDate, konten: KontenBawaan): HasilPilihan

    /** Tombol Ganti Pilihan (HI-20): lauk di kartu dicatat sudah tampil, lalu pilihan disusun lagi. */
    suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan): HasilGanti
}

/** Putaran sebelum tombol Ganti ditekan (HI-16). */
private const val PUTARAN_AWAL = 0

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

    override suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan): HasilPilihan = pengguna { p ->
        val pengaturan = checkNotNull(p.pengaturan()) { "Pertanyaan Awal belum dijawab" }
        val harga = konten.harga.denganHargaIbu(p.hargaIbu(konten.konten))
        val tersedia = p.bahanTersedia(tanggal, konten.konten)
        val tersimpan = p.pilihanHari(tanggal, konten.konten)
        if (tersimpan != null) {
            return@pengguna pilihanDariSimpanan(
                tersimpan.pilihan.map { Menu(it.lauk, it.sayur, it.pelengkap) },
                pengaturan.anggota, konten.konten, harga, tersedia.diRumah,
            )
        }
        val hasil = susunPilihan(
            tanggal = tanggal,
            uangBelanja = pengaturan.uangBelanja,
            anggota = pengaturan.anggota,
            konten = konten.konten,
            harga = harga,
            tersedia = tersedia,
            tidakDoyan = p.tidakDoyan(konten.konten),
            riwayat = p.riwayat(konten.konten),
            laukSudahTampil = emptySet(),
            urutan = urutanSeri(tanggal, PUTARAN_AWAL, konten.konten),
        )
        // KURANG dan HABIS tidak disimpan: keduanya tidak memakai masa jeda atau catatan tampil, jadi
        // hasilnya sama setiap kali disusun dari masukan yang sama.
        val menu = when (hasil) {
            is HasilPilihan.Lengkap -> hasil.pilihan
            is HasilPilihan.Sebagian -> hasil.pilihan
            is HasilPilihan.Kurang, is HasilPilihan.Habis -> emptyList()
        }
        if (menu.isNotEmpty()) {
            p.simpanPilihanHari(
                PilihanHari(tanggal, PUTARAN_AWAL, menu.mapIndexed { i, m -> PilihanTersimpan(i + 1, m.lauk, m.sayur, m.pelengkap) }),
            )
        }
        hasil
    }

    override suspend fun ubahUangBelanja(uangBelanja: Int, tanggal: LocalDate, konten: KontenBawaan): HasilPilihan = TODO("tugas 57")

    override suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan): HasilGanti = TODO("tugas 57")

    private suspend fun <T> pengguna(blok: suspend (SumberPengguna) -> T): T = SumberPengguna.buka(context).use { blok(it) }
}
