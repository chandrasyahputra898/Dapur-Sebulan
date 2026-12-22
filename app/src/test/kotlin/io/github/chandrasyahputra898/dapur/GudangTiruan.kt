package io.github.chandrasyahputra898.dapur

import io.github.chandrasyahputra898.dapur.inti.HasilKode
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.Biaya
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.HasilGanti
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDate
import java.time.LocalTime

/**
 * Gudang tiruan untuk menguji keadaan layar yang sulit dibuat dari pengguna.db: hasil aturan,
 * menu yang sudah dipilih, dan isi daftar belanja dimasukkan langsung. Centang disimpan di memori.
 */
internal class GudangTiruan(
    private val konten: KontenBawaan,
    private val uangBelanja: Int,
    private val hasil: HasilPilihan,
    private val dipilih: Pilihan? = null,
    private val daftar: DaftarBelanja = DaftarBelanja(4, emptyList(), emptyList(), emptyList(), emptyList(), Biaya(0, 0)),
    /** Kalau diisi, penghapusan data baru selesai setelah tes menyelesaikannya. */
    private val hapus: CompletableDeferred<Unit>? = null,
    private val hak: HakPakai = HakPakai.Gratis(21),
) : GudangDapur {
    private val centang = mutableSetOf<BahanId>()

    private val atur = Pengaturan(uangBelanja, 4, pengingatAktif = false, jamPengingat = LocalTime.of(15, 0))

    override suspend fun muat() = DataAwal(konten, atur)

    override suspend fun pengaturan() = atur

    override suspend fun tawarkanPengingat(tanggal: LocalDate) = false

    override suspend fun tutupTawaranPengingat() = Unit

    override suspend fun tampilkanHargaLama(tanggal: LocalDate, tanggalHarga: LocalDate?) = false

    override suspend fun tutupHargaLama(tanggal: LocalDate) = Unit

    override suspend fun aturPengingat(aktif: Boolean) = Unit

    override suspend fun simpanJawaban(uangBelanja: Int, anggota: Int) = Unit

    override suspend fun catatHariIniTampil() = Unit

    override suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan) = hasil

    override suspend fun ubahUangBelanja(uangBelanja: Int, tanggal: LocalDate, konten: KontenBawaan) = hasil

    override suspend fun ubahAnggota(anggota: Int, tanggal: LocalDate, konten: KontenBawaan) = hasil

    override suspend fun ubahJamPengingat(jam: LocalTime) = Unit

    override suspend fun hapusSemuaData() {
        hapus?.await()
    }

    override suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan) = HasilGanti(hasil, emptySet(), diulang = false)

    override suspend fun rincianBelanja(tanggal: LocalDate, konten: KontenBawaan, menu: Menu) = daftar

    override suspend fun menuDipilih(tanggal: LocalDate, konten: KontenBawaan): Pilihan? = dipilih

    override suspend fun masakIni(tanggal: LocalDate, menu: Menu) = Unit

    override suspend fun gantiMenu(tanggal: LocalDate) = Unit

    override suspend fun centangBelanja(tanggal: LocalDate, konten: KontenBawaan): Set<BahanId> = centang.toSet()

    override suspend fun ubahCentang(tanggal: LocalDate, bahan: BahanId, dicentang: Boolean) {
        if (dicentang) centang += bahan else centang -= bahan
    }

    private var tersedia = BahanTersedia()

    override suspend fun bahanTersedia(tanggal: LocalDate, konten: KontenBawaan) = tersedia

    override suspend fun ubahTersedia(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, diRumah: Boolean, dicentang: Boolean) {
        fun ubah(s: Set<BahanId>) = if (dicentang) s + bahan else s - bahan
        tersedia = if (diRumah) tersedia.copy(diRumah = ubah(tersedia.diRumah)) else tersedia.copy(dijual = ubah(tersedia.dijual))
    }

    override suspend fun tandaiTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, masakan: MasakanId, tandai: Boolean) = hasil

    override suspend fun tidakDoyan(konten: KontenBawaan) = TidakDoyan()

    override suspend fun tandaiBahanTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, tandai: Boolean) = Unit

    override suspend fun hargaIbu(konten: KontenBawaan) = emptyMap<BahanId, Int>()

    override suspend fun ubahHargaIbu(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, harga: Int?) = Unit

    override suspend fun catatResepDibuka(masakan: MasakanId) = Unit

    override suspend fun simpanTautan(tautan: String, judul: String, tanggal: java.time.LocalDate) =
        io.github.chandrasyahputra898.dapur.data.HasilSimpan.TERSIMPAN

    override suspend fun simpanan(): List<io.github.chandrasyahputra898.dapur.data.Simpanan> = emptyList()

    override suspend fun hapusSimpanan(id: Long) = Unit

    override suspend fun pulihkanSimpanan(simpanan: io.github.chandrasyahputra898.dapur.data.Simpanan) = Unit

    override suspend fun hakPakai() = hak

    override suspend fun resepDibuka(konten: KontenBawaan) = emptySet<MasakanId>()

    override suspend fun menuTerakhir(konten: KontenBawaan): MenuDimasak? = null

    override suspend fun masukkanKode(masukan: String): HasilKode = HasilKode.Salah

}
