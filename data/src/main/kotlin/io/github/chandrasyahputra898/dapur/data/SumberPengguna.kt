package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import androidx.room.Room
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.Konten
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.hargaIbuSah
import java.time.LocalDate
import java.time.LocalTime

/** Jawaban Pertanyaan Awal dan pengingat (PRD 7.2 tabel pengaturan). */
data class Pengaturan(
    val uangBelanja: Int,
    val anggota: Int,
    val pengingatAktif: Boolean,
    val jamPengingat: LocalTime,
    /** PG-1: tawaran pengingat di Hari Ini sudah dijawab atau ditutup, jadi tidak muncul lagi. */
    val tawaranPengingatSelesai: Boolean = false,
    /** PS-7: tanggal baris harga lama di Hari Ini terakhir ditutup; null kalau belum pernah. */
    val hargaLamaDitutup: LocalDate? = null,
)

/** Masa gratis (PRD 7.2 tabel masa_gratis). */
data class MasaGratis(val tanggalMulai: LocalDate, val tanggalTerakhirDibuka: LocalDate)

/** Satu kartu yang tersimpan di pilihan_hari; [urutan] mulai dari 1. */
data class PilihanTersimpan(val urutan: Int, val lauk: MasakanId, val sayur: MasakanId, val pelengkap: MasakanId?)

/** Satu tautan resep yang disimpan ibu (SM-2). */
data class Simpanan(val id: Long, val tautan: String, val judul: String, val dibuatPada: LocalDate)

/** Hasil menyimpan tautan: baru tersimpan, atau tautan yang sama sudah ada (T-SM-3). */
enum class HasilSimpan { TERSIMPAN, SUDAH_ADA }

/** Pilihan satu tanggal (HI-19). [putaran] bertambah setiap kali Ganti ditekan. */
data class PilihanHari(val tanggal: LocalDate, val putaran: Int, val pilihan: List<PilihanTersimpan>)

/** Nama berkas pengguna.db. Tidak pernah dihapus atau diganti saat pembaruan (PRD 7.2). */
internal const val BERKAS_PENGGUNA = "pengguna.db"

/**
 * pengguna.db milik ibu (PRD 7.2): tidak pernah dihapus saat pembaruan. Baris yang menunjuk
 * masakan atau bahan yang sudah tidak ada di konten diabaikan saat dibaca (DT-2).
 */
class SumberPengguna private constructor(private val db: PenggunaDb) : AutoCloseable {
    private val dao = db.dao()

    suspend fun pengaturan(): Pengaturan? =
        dao.pengaturan()?.let { Pengaturan(it.uangBelanja, it.anggota, it.pengingatAktif, it.jamPengingat, it.tawaranPengingatSelesai, it.hargaLamaDitutup) }

    suspend fun simpanPengaturan(pengaturan: Pengaturan) = with(pengaturan) {
        dao.simpan(
            PengaturanEntitas(
                uangBelanja = uangBelanja,
                anggota = anggota,
                pengingatAktif = pengingatAktif,
                jamPengingat = jamPengingat,
                tawaranPengingatSelesai = tawaranPengingatSelesai,
                hargaLamaDitutup = hargaLamaDitutup,
            ),
        )
    }

    /** AT-1: mengubah satu isian Pengaturan tanpa menulis ulang isian lain. */
    suspend fun ubahUangBelanja(uangBelanja: Int) = dao.ubahUangBelanja(uangBelanja)

    suspend fun ubahAnggota(anggota: Int) = dao.ubahAnggota(anggota)

    /** PG-1: menyalakan atau mematikan pengingat; tawarannya ikut selesai. */
    suspend fun aturPengingat(aktif: Boolean) = dao.aturPengingat(aktif)

    suspend fun tutupTawaranPengingat() = dao.tutupTawaranPengingat()

    /** PS-7: baris harga lama ditutup pada [tanggal]. */
    suspend fun tutupHargaLama(tanggal: LocalDate) = dao.tutupHargaLama(tanggal)

    suspend fun ubahJamPengingat(jam: LocalTime) = dao.ubahJamPengingat(jam)

    /**
     * AT-2: menghapus semua data ibu. Masa gratis, aktivasi, dan resep yang pernah dibuka tetap ada,
     * supaya penghapusan tidak mengulang masa gratis dan tidak mengunci resep yang sudah terbuka.
     */
    suspend fun hapusDataIbu() = dao.hapusDataIbu()

    suspend fun masaGratis(): MasaGratis? = dao.masaGratis()?.let { MasaGratis(it.tanggalMulai, it.tanggalTerakhirDibuka) }

    /** BY-2: aplikasi dibuka pada [tanggal]; tanggal terakhir dibuka hanya maju. Tanpa masa gratis, tidak ada yang diubah. */
    suspend fun catatDibuka(tanggal: LocalDate) = dao.catatDibuka(tanggal)

    suspend fun simpanMasaGratis(masaGratis: MasaGratis) =
        dao.simpan(MasaGratisEntitas(tanggalMulai = masaGratis.tanggalMulai, tanggalTerakhirDibuka = masaGratis.tanggalTerakhirDibuka))

    /**
     * Pilihan tersimpan untuk [tanggal]. Kartu yang lauk atau sayurnya terhapus diabaikan dan
     * pelengkap yang terhapus dilepas (DT-2). Null kalau tidak ada kartu yang tersisa.
     */
    suspend fun pilihanHari(tanggal: LocalDate, konten: Konten): PilihanHari? {
        val ada = konten.idMasakan()
        val pilihan = dao.pilihanHari(tanggal).filter { it.laukId in ada && it.sayurId in ada }
        if (pilihan.isEmpty()) return null
        return PilihanHari(
            tanggal,
            pilihan.first().putaran,
            pilihan.map { PilihanTersimpan(it.urutan, MasakanId(it.laukId), MasakanId(it.sayurId), it.pelengkapId.takeIf { id -> id in ada }?.let(::MasakanId)) },
        )
    }

    /** Mengganti seluruh pilihan untuk tanggalnya (HI-19). */
    suspend fun simpanPilihanHari(pilihan: PilihanHari) = dao.gantiPilihanHari(
        pilihan.tanggal,
        pilihan.pilihan.map { PilihanHariEntitas(pilihan.tanggal, pilihan.putaran, it.urutan, it.lauk.nilai, it.sayur.nilai, it.pelengkap?.nilai) },
    )

    /** Lauk yang sudah tampil sebelum Ganti ditekan pada [tanggal] (HI-20). Lauk yang terhapus diabaikan (DT-2). */
    suspend fun laukTampil(tanggal: LocalDate, konten: Konten): Set<MasakanId> =
        konten.idMasakan().let { ada -> dao.laukTampil(tanggal).filter { it in ada }.map(::MasakanId).toSet() }

    /** Mengganti catatan lauk yang sudah tampil; catatan tanggal lain ikut dibuang (HI-20). */
    suspend fun simpanLaukTampil(tanggal: LocalDate, lauk: Set<MasakanId>) =
        dao.gantiLaukTampil(tanggal, lauk.map { it.nilai }.toSet())

    /** Riwayat masak untuk masa jeda (HI-10). Baris yang lauk atau sayurnya terhapus diabaikan (DT-2). */
    suspend fun riwayat(konten: Konten): List<MenuDimasak> {
        val ada = konten.idMasakan()
        return dao.riwayat().filter { it.laukId in ada && it.sayurId in ada }.map {
            MenuDimasak(it.tanggal, MasakanId(it.laukId), MasakanId(it.sayurId), it.pelengkapId.takeIf { id -> id in ada }?.let(::MasakanId))
        }
    }

    /** HI-23 dan PG-4: menu [tanggal] sudah dipilih untuk dimasak. */
    suspend fun menuSudahDipilih(tanggal: LocalDate): Boolean = dao.adaRiwayat(tanggal)

    /** Kode aktivasi sudah pernah diterima (PRD 6). */
    suspend fun sudahAktif(): Boolean = dao.adaAktivasi()

    /** BY-8: menyimpan sidik kode yang diterima; aktivasi pertama yang dipertahankan. */
    suspend fun aktifkan(sidik: String, tanggal: LocalDate) {
        if (!dao.adaAktivasi()) dao.simpanAktivasi(AktivasiEntitas(sidik = sidik, tanggalAktif = tanggal))
    }

    /** Satu menu per tanggal: mencatat lagi di tanggal yang sama menggantinya (HI-22). */
    suspend fun catatMasak(menu: MenuDimasak) =
        dao.catat(RiwayatMasakEntitas(menu.tanggal, menu.lauk.nilai, menu.sayur.nilai, menu.pelengkap?.nilai))

    suspend fun hapusMasak(tanggal: LocalDate) = dao.hapusRiwayat(tanggal)

    /** Bahan yang dicentang di daftar belanja [tanggal]. */
    suspend fun centangBelanja(tanggal: LocalDate, konten: Konten): Set<BahanId> =
        konten.idBahan().let { ada -> dao.centang(tanggal).filter { it in ada }.map(::BahanId).toSet() }

    suspend fun ubahCentang(tanggal: LocalDate, bahan: BahanId, dicentang: Boolean) =
        if (dicentang) dao.centang(BelanjaCentangEntitas(tanggal, bahan.nilai)) else dao.hapusCentang(tanggal, bahan.nilai)

    /** Masukan aturan yang diisi di tahap 3; tabelnya sudah ada supaya skema tidak berubah. */
    suspend fun tidakDoyan(konten: Konten): TidakDoyan {
        val baris = dao.tidakDoyan()
        val masakan = konten.idMasakan().let { ada -> baris.filter { it.jenis == JENIS_MASAKAN && it.refId in ada } }
        val bahan = konten.idBahan().let { ada -> baris.filter { it.jenis == JENIS_BAHAN && it.refId in ada } }
        return TidakDoyan(masakan.map { MasakanId(it.refId) }.toSet(), bahan.map { BahanId(it.refId) }.toSet())
    }

    /** SK-2: menandai atau membatalkan tanda tidak doyan pada satu bahan. */
    suspend fun ubahTidakDoyanBahan(bahan: BahanId, tandai: Boolean) =
        if (tandai) dao.simpanTidakDoyan(TidakDoyanEntitas(JENIS_BAHAN, bahan.nilai)) else dao.hapusTidakDoyan(JENIS_BAHAN, bahan.nilai)

    /** SK-1: menandai atau membatalkan tanda tidak doyan pada satu masakan. */
    suspend fun ubahTidakDoyan(masakan: MasakanId, tandai: Boolean) =
        if (tandai) dao.simpanTidakDoyan(TidakDoyanEntitas(JENIS_MASAKAN, masakan.nilai)) else dao.hapusTidakDoyan(JENIS_MASAKAN, masakan.nilai)

    /**
     * Centang Ada Bahan Apa untuk [tanggal]. Dijual hanya berlaku di tanggalnya (BA-3). Di rumah
     * berlaku sejak dicentang, kecuali bahannya dipakai menu yang dimasak dari hari dicentang sampai
     * kemarin (BA-4): pergantian tanggal tidak perlu kerja tengah malam, cukup dihitung saat dibaca.
     */
    suspend fun bahanTersedia(tanggal: LocalDate, konten: Konten): BahanTersedia {
        val ada = konten.idBahan()
        val baris = dao.bahanTersedia(tanggal).filter { it.bahanId in ada }
        val dimasak = riwayat(konten).filter { it.tanggal < tanggal }
        val bahanMasakan = konten.masakan.associate { m -> m.id to m.bahan.map { it.bahan }.toSet() }
        fun terpakaiSejak(bahan: BahanId, sejak: LocalDate) = dimasak.any { menu ->
            menu.tanggal >= sejak && listOfNotNull(menu.lauk, menu.sayur, menu.pelengkap).any { bahan in bahanMasakan[it].orEmpty() }
        }
        val diRumah = baris.filter { it.jenis == TERSEDIA_RUMAH }
            .map { BahanId(it.bahanId) to it.tanggal }
            .filterNot { (bahan, sejak) -> terpakaiSejak(bahan, sejak) }
            .map { it.first }.toSet()
        val dijual = baris.filter { it.jenis == TERSEDIA_DIJUAL }.map { BahanId(it.bahanId) }.toSet()
        return BahanTersedia(diRumah = diRumah, dijual = dijual)
    }

    /** BA-4: centang "Sudah ada di rumah", berlaku sejak [tanggal] sampai bahannya dimasak. */
    suspend fun ubahDiRumah(tanggal: LocalDate, bahan: BahanId, ada: Boolean) = dao.ubahDiRumah(tanggal, bahan.nilai, ada)

    /** BA-3: centang "Dijual hari ini", hanya untuk [tanggal]. */
    suspend fun ubahDijual(tanggal: LocalDate, bahan: BahanId, dijual: Boolean) = dao.ubahDijual(tanggal, bahan.nilai, dijual)

    /** HG-2: satu angka per satuan pasar untuk [bahan], dipakai sebagai harga bawah dan atas. Di luar HG-3 ditolak. */
    suspend fun simpanHargaIbu(bahan: BahanId, harga: Int, tanggal: LocalDate) {
        require(hargaIbuSah(harga)) { "Harga $harga di luar batas HG-3" }
        dao.simpanHargaIbu(HargaIbuEntitas(bahan.nilai, harga, tanggal))
    }

    /** HG-4: Kembali ke harga awal. */
    suspend fun hapusHargaIbu(bahan: BahanId) = dao.hapusHargaIbu(bahan.nilai)

    /** SM-2: simpan [tautan] saja dengan [judul]; tautan yang sudah ada tidak diubah (T-SM-3). */
    suspend fun simpanTautan(tautan: String, judul: String, tanggal: LocalDate): HasilSimpan =
        if (dao.simpanSimpanan(SimpananEntitas(tautan = tautan, judul = judul, dibuatPada = tanggal)) == -1L) HasilSimpan.SUDAH_ADA else HasilSimpan.TERSIMPAN

    /** Semua simpanan, yang terbaru di atas. */
    suspend fun simpanan(): List<Simpanan> = dao.simpanan().map { Simpanan(it.id, it.tautan, it.judul, it.dibuatPada) }

    /** SM-5: hapus satu simpanan. */
    suspend fun hapusSimpanan(id: Long) = dao.hapusSimpanan(id)

    /** SM-5: Batalkan hapus; simpanan kembali dengan id yang sama, jadi urutannya tetap. */
    suspend fun pulihkanSimpanan(simpanan: Simpanan) {
        // Kalau tautan yang sama sudah disimpan lagi selama itu, yang baru dibiarkan (IGNORE).
        dao.simpanSimpanan(SimpananEntitas(simpanan.id, simpanan.tautan, simpanan.judul, simpanan.dibuatPada))
    }

    /** RS-4: resep [masakan] pernah dibuka. */
    suspend fun catatResepDibuka(masakan: MasakanId) = dao.catatResepDibuka(ResepDibukaEntitas(masakan.nilai))

    /** RS-4: resep yang pernah dibuka dan masih ada di konten. */
    suspend fun resepDibuka(konten: Konten): Set<MasakanId> {
        val ada = konten.masakan.map { it.id.nilai }.toSet()
        return dao.resepDibuka().map { it.masakanId }.filter { it in ada }.map(::MasakanId).toSet()
    }

    suspend fun hargaIbu(konten: Konten): Map<BahanId, Int> =
        konten.idBahan().let { ada -> dao.hargaIbu().filter { it.bahanId in ada }.associate { BahanId(it.bahanId) to it.harga } }

    override fun close() = db.close()

    companion object {
        fun buka(context: Context): SumberPengguna =
            SumberPengguna(Room.databaseBuilder(context, PenggunaDb::class.java, BERKAS_PENGGUNA).build())
    }
}

private fun Konten.idMasakan(): Set<String> = masakan.map { it.id.nilai }.toSet()

private fun Konten.idBahan(): Set<String> = bahan.map { it.id.nilai }.toSet()
