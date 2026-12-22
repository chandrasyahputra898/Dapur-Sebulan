package io.github.chandrasyahputra898.dapur

import io.github.chandrasyahputra898.dapur.inti.tampilHargaLama
import io.github.chandrasyahputra898.dapur.inti.periksaKode
import io.github.chandrasyahputra898.dapur.inti.SidikKode
import io.github.chandrasyahputra898.dapur.inti.HasilKode
import android.content.Context
import io.github.chandrasyahputra898.dapur.data.HasilSimpan
import io.github.chandrasyahputra898.dapur.data.JadwalPengingat
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.PilihanHari
import io.github.chandrasyahputra898.dapur.data.PilihanTersimpan
import io.github.chandrasyahputra898.dapur.data.Simpanan
import io.github.chandrasyahputra898.dapur.data.SumberKonten
import io.github.chandrasyahputra898.dapur.data.SumberPengguna
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.hakPakai
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.DaftarHarga
import io.github.chandrasyahputra898.dapur.inti.HasilGanti
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.denganHargaIbu
import io.github.chandrasyahputra898.dapur.inti.gantiPilihan as susunGanti
import io.github.chandrasyahputra898.dapur.inti.hitungBelanja
import io.github.chandrasyahputra898.dapur.inti.laukDiKartu
import io.github.chandrasyahputra898.dapur.inti.pilihanDariSimpanan
import io.github.chandrasyahputra898.dapur.inti.susunDaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.susunPilihan
import io.github.chandrasyahputra898.dapur.inti.tawarkanPengingat
import io.github.chandrasyahputra898.dapur.inti.urutanSeri
import java.time.LocalDate
import java.time.LocalTime

/** Yang dibaca saat aplikasi dibuka. [pengaturan] null berarti Pertanyaan Awal belum dijawab. */
data class DataAwal(val konten: KontenBawaan, val pengaturan: Pengaturan?)

/** Penyimpanan yang dipakai tampilan: konten.db dan pengguna.db. */
interface GudangDapur {
    suspend fun muat(): DataAwal

    /** Jawaban Pertanyaan Awal (AW-2, AW-3). */
    suspend fun simpanJawaban(uangBelanja: Int, anggota: Int)

    /** Hari Ini menampilkan hasil: masa gratis dimulai kalau belum (AW-5), kalau sudah tanggal dibuka dicatat (BY-2). */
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

    /** Jumlah anggota diubah di Pengaturan (AT-1): pilihan [tanggal] langsung disusun ulang seperti HI-19. */
    suspend fun ubahAnggota(anggota: Int, tanggal: LocalDate, konten: KontenBawaan): HasilPilihan

    /** AT-1: jam pengingat diubah; kalau pengingat menyala, jadwalnya ikut berubah (PG-3). */
    suspend fun ubahJamPengingat(jam: LocalTime)

    /** AT-2: semua data ibu dihapus dan pengingat dihentikan; aktivasi dan masa gratis tetap. */
    suspend fun hapusSemuaData()

    /** Tombol Ganti Pilihan (HI-20): lauk di kartu dicatat sudah tampil, lalu pilihan disusun lagi. */
    suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan): HasilGanti

    /** Rincian belanja satu menu dengan harga ibu dan bahan di rumah [tanggal] (03-Detail-Menu). */
    suspend fun rincianBelanja(tanggal: LocalDate, konten: KontenBawaan, menu: Menu): DaftarBelanja

    /** Menu yang sudah dipilih untuk [tanggal] dengan biaya saat ini, atau null (HI-23). */
    suspend fun menuDipilih(tanggal: LocalDate, konten: KontenBawaan): Pilihan?

    /** Masak ini: menu menjadi menu hari itu dan dicatat sudah dimasak (HI-22). */
    suspend fun masakIni(tanggal: LocalDate, menu: Menu)

    /** Ganti menu: catatan dimasak [tanggal] dihapus, pilihan hari itu tetap (HI-23). */
    suspend fun gantiMenu(tanggal: LocalDate)

    /** Bahan yang sudah dicentang di daftar belanja [tanggal]; tanggal lain tidak ikut (DB-4). */
    suspend fun centangBelanja(tanggal: LocalDate, konten: KontenBawaan): Set<BahanId>

    suspend fun ubahCentang(tanggal: LocalDate, bahan: BahanId, dicentang: Boolean)

    /** Centang Ada Bahan Apa untuk [tanggal] (BA-3, BA-4). */
    suspend fun bahanTersedia(tanggal: LocalDate, konten: KontenBawaan): BahanTersedia

    /** Mencentang atau melepas [bahan] di bagian di rumah atau dijual hari ini (BA-1). */
    suspend fun ubahTersedia(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, diRumah: Boolean, dicentang: Boolean)

    /** SK-1 dan SK-3: menandai atau membatalkan tidak doyan pada [masakan], lalu pilihan [tanggal] disusun ulang. */
    suspend fun tandaiTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, masakan: MasakanId, tandai: Boolean): HasilPilihan

    /** RS-4: resep [masakan] pernah dibuka, supaya tetap bisa dibuka setelah masa gratis habis. */
    suspend fun catatResepDibuka(masakan: MasakanId)

    /** SM-2: simpan [tautan] saja dengan [judul]; tautan yang sudah ada tidak diubah (T-SM-3). */
    suspend fun simpanTautan(tautan: String, judul: String, tanggal: LocalDate): HasilSimpan

    /** Semua simpanan, yang terbaru di atas (44-Simpanan). */
    suspend fun simpanan(): List<Simpanan>

    /** SM-5: hapus satu simpanan. */
    suspend fun hapusSimpanan(id: Long)

    /** SM-5: Batalkan hapus; simpanan kembali di tempatnya. */
    suspend fun pulihkanSimpanan(simpanan: Simpanan)

    /** Pengaturan tersimpan, atau null sebelum Pertanyaan Awal dijawab. */
    suspend fun pengaturan(): Pengaturan?

    /** PG-1: tawaran pengingat ditampilkan di Hari Ini pada [tanggal]. */
    suspend fun tawarkanPengingat(tanggal: LocalDate): Boolean

    /** PG-1: tawaran ditutup atau izinnya ditolak; tawaran tidak muncul lagi. */
    suspend fun tutupTawaranPengingat()

    /** PS-7: baris harga lama tampil di Hari Ini pada [tanggal] untuk data harga bertanggal [tanggalHarga]. */
    suspend fun tampilkanHargaLama(tanggal: LocalDate, tanggalHarga: LocalDate?): Boolean

    /** PS-7: baris harga lama ditutup pada [tanggal]; muncul lagi setelah 30 hari. */
    suspend fun tutupHargaLama(tanggal: LocalDate)

    /** PG-1 dan PG-3: menyalakan atau mematikan pengingat sore beserta jadwalnya; tawaran ikut selesai. */
    suspend fun aturPengingat(aktif: Boolean)

    /** Harga yang dibetulkan ibu per bahan (HG-2). */
    suspend fun hargaIbu(konten: KontenBawaan): Map<BahanId, Int>

    /**
     * HG-2 dan HG-4: menyimpan harga dari ibu untuk [bahan], atau kembali ke harga awal kalau [harga]
     * null. Pilihan [tanggal] lalu dihitung ulang (HI-19).
     */
    suspend fun ubahHargaIbu(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, harga: Int?)

    /** Tanda tidak doyan yang tersimpan (Selera Keluarga). */
    suspend fun tidakDoyan(konten: KontenBawaan): TidakDoyan

    /** SK-2: menandai atau membatalkan tidak doyan pada [bahan], lalu pilihan [tanggal] disusun ulang. */
    suspend fun tandaiBahanTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, tandai: Boolean)

    /** PRD 6.1 dan 6.2: hak pakai hari ini menurut masa gratis dan aktivasi. */
    suspend fun hakPakai(): HakPakai

    /** RS-4 dan PRD 6.2: resep yang pernah dibuka, tetap terbuka setelah masa gratis habis. */
    suspend fun resepDibuka(konten: KontenBawaan): Set<MasakanId>

    /** PRD 6.2: menu terakhir yang dipilih untuk dimasak, untuk Daftar belanja terakhir; kosong kalau belum pernah. */
    suspend fun menuTerakhir(konten: KontenBawaan): MenuDimasak?

    /**
     * BY-8 sampai BY-11: memeriksa kode dari ketikan atau pesan yang ditempel dengan tanggal HP apa
     * adanya. Kode yang diterima disimpan di pengguna.db, dan aplikasi aktif selamanya. Tanpa internet.
     */
    suspend fun masukkanKode(masukan: String): HasilKode
}

/** Putaran sebelum tombol Ganti ditekan (HI-16). */
private const val PUTARAN_AWAL = 0

/** [GudangDapur] di HP: setiap urusan membuka dan menutup database sendiri. */
class GudangAndroid(
    private val context: Context,
    /** Sidik kode aktivasi; bawaannya dibaca dari konten.db (BY-10). */
    private val daftarKode: (suspend () -> List<SidikKode>)? = null,
    private val hariIni: () -> LocalDate = JamDapur::hariIni,
) : GudangDapur {
    override suspend fun muat(): DataAwal {
        val konten = SumberKonten.buka(context).use { it.muat() }
        // T-PG-2: jadwal pengingat yang hilang (misalnya dihapus sistem) dibuat lagi saat aplikasi dibuka.
        JadwalPengingat.pastikan(context)
        return DataAwal(
            konten,
            pengguna {
                // BY-2: setiap aplikasi dibuka, tanggal terakhir dibuka dimajukan.
                it.catatDibuka(hariIni())
                it.pengaturan()
            },
        )
    }

    override suspend fun simpanJawaban(uangBelanja: Int, anggota: Int) = pengguna {
        val lama = it.pengaturan()
        it.simpanPengaturan(
            lama?.copy(uangBelanja = uangBelanja, anggota = anggota) ?: Pengaturan(
                uangBelanja = uangBelanja,
                anggota = anggota,
                pengingatAktif = AngkaTetap.PENGINGAT_AKTIF_AWAL,
                jamPengingat = AngkaTetap.JAM_PENGINGAT_AWAL,
            ),
        )
    }

    override suspend fun pengaturan(): Pengaturan? = pengguna { it.pengaturan() }

    override suspend fun tawarkanPengingat(tanggal: LocalDate): Boolean = pengguna {
        val atur = it.pengaturan() ?: return@pengguna false
        tawarkanPengingat(it.masaGratis()?.tanggalMulai, tanggal, atur.pengingatAktif, atur.tawaranPengingatSelesai)
    }

    override suspend fun tutupTawaranPengingat() = pengguna { it.tutupTawaranPengingat() }

    override suspend fun tampilkanHargaLama(tanggal: LocalDate, tanggalHarga: LocalDate?): Boolean = pengguna {
        tampilHargaLama(tanggalHarga, tanggal, it.pengaturan()?.hargaLamaDitutup)
    }

    override suspend fun tutupHargaLama(tanggal: LocalDate) = pengguna { it.tutupHargaLama(tanggal) }

    override suspend fun aturPengingat(aktif: Boolean) = pengguna {
        it.aturPengingat(aktif)
        val jam = it.pengaturan()?.jamPengingat ?: return@pengguna
        JadwalPengingat.atur(context, aktif, jam)
    }

    override suspend fun catatHariIniTampil() = pengguna {
        val tanggal = hariIni()
        if (it.masaGratis() == null) {
            it.simpanMasaGratis(MasaGratis(tanggalMulai = tanggal, tanggalTerakhirDibuka = tanggal))
        } else {
            // BY-2: aplikasi yang lama di latar belakang juga tercatat dibuka saat Hari Ini tampil lagi.
            it.catatDibuka(tanggal)
        }
    }

    override suspend fun pilihanHariIni(tanggal: LocalDate, konten: KontenBawaan): HasilPilihan = pengguna { p ->
        val m = p.masukan(tanggal, konten)
        p.pilihanHari(tanggal, konten.konten)?.let { return@pengguna m.dariSimpanan(it, konten) }
        val hasil = m.susun(tanggal, konten, p.laukTampil(tanggal, konten.konten), PUTARAN_AWAL)
        p.simpanPilihan(tanggal, PUTARAN_AWAL, hasil)
        hasil
    }

    override suspend fun ubahUangBelanja(uangBelanja: Int, tanggal: LocalDate, konten: KontenBawaan): HasilPilihan =
        ubahLaluSusunUlang(tanggal, konten) { it.ubahUangBelanja(uangBelanja) }

    override suspend fun ubahAnggota(anggota: Int, tanggal: LocalDate, konten: KontenBawaan): HasilPilihan =
        ubahLaluSusunUlang(tanggal, konten) { it.ubahAnggota(anggota) }

    override suspend fun hapusSemuaData() = pengguna {
        it.hapusDataIbu()
        // Pengingat berhenti; jamnya tidak dipakai saat mematikan.
        JadwalPengingat.atur(context, aktif = false, jam = LocalTime.MIDNIGHT)
    }

    override suspend fun ubahJamPengingat(jam: LocalTime) = pengguna {
        it.ubahJamPengingat(jam)
        if (it.pengaturan()?.pengingatAktif == true) JadwalPengingat.atur(context, aktif = true, jam = jam)
    }

    /** Menyimpan satu isian lewat [ubah], lalu menyusun ulang pilihan [tanggal] (HI-19, HI-20). */
    private suspend fun ubahLaluSusunUlang(tanggal: LocalDate, konten: KontenBawaan, ubah: suspend (SumberPengguna) -> Unit): HasilPilihan = pengguna { p ->
        checkNotNull(p.pengaturan()) { "Pertanyaan Awal belum dijawab" }
        ubah(p)
        // HI-16: jumlah Ganti hari itu tetap dihitung; HI-20: catatan tampil dikosongkan.
        val putaran = p.pilihanHari(tanggal, konten.konten)?.putaran ?: PUTARAN_AWAL
        p.simpanLaukTampil(tanggal, emptySet())
        val hasil = p.masukan(tanggal, konten).susun(tanggal, konten, emptySet(), putaran)
        p.simpanPilihan(tanggal, putaran, hasil)
        hasil
    }

    override suspend fun gantiPilihan(tanggal: LocalDate, konten: KontenBawaan): HasilGanti = pengguna { p ->
        val m = p.masukan(tanggal, konten)
        val catatan = p.laukTampil(tanggal, konten.konten)
        val tersimpan = p.pilihanHari(tanggal, konten.konten)
        val putaran = tersimpan?.putaran ?: PUTARAN_AWAL
        val sekarang = tersimpan?.let { m.dariSimpanan(it, konten) } ?: m.susun(tanggal, konten, catatan, putaran)
        val baru = putaran + 1
        val hasil = susunGanti(
            tanggal = tanggal,
            uangBelanja = m.pengaturan.uangBelanja,
            anggota = m.pengaturan.anggota,
            konten = konten.konten,
            harga = m.harga,
            tersedia = m.tersedia,
            tidakDoyan = m.tidakDoyan,
            riwayat = m.riwayat,
            laukSudahTampil = catatan,
            laukDiKartu = sekarang.laukDiKartu,
            urutan = urutanSeri(tanggal, baru, konten.konten),
        )
        p.simpanLaukTampil(tanggal, hasil.laukSudahTampil)
        p.simpanPilihan(tanggal, baru, hasil.hasil)
        hasil
    }

    override suspend fun rincianBelanja(tanggal: LocalDate, konten: KontenBawaan, menu: Menu): DaftarBelanja = pengguna { p ->
        val m = p.masukan(tanggal, konten)
        susunDaftarBelanja(listOfNotNull(menu.lauk, menu.sayur, menu.pelengkap), m.pengaturan.anggota, konten.konten, m.harga, m.tersedia.diRumah)
    }

    override suspend fun menuDipilih(tanggal: LocalDate, konten: KontenBawaan): Pilihan? = pengguna { p ->
        val dimasak = p.riwayat(konten.konten).firstOrNull { it.tanggal == tanggal } ?: return@pengguna null
        val m = p.masukan(tanggal, konten)
        val masakan = listOfNotNull(dimasak.lauk, dimasak.sayur, dimasak.pelengkap)
        val biaya = hitungBelanja(masakan, m.pengaturan.anggota, konten.konten, m.harga, m.tersedia.diRumah).biaya
        Pilihan(dimasak.lauk, dimasak.sayur, dimasak.pelengkap, biaya, palingHemat = false)
    }

    override suspend fun masakIni(tanggal: LocalDate, menu: Menu) = pengguna {
        it.catatMasak(MenuDimasak(tanggal, menu.lauk, menu.sayur, menu.pelengkap))
    }

    override suspend fun gantiMenu(tanggal: LocalDate) = pengguna { it.hapusMasak(tanggal) }

    override suspend fun centangBelanja(tanggal: LocalDate, konten: KontenBawaan): Set<BahanId> =
        pengguna { it.centangBelanja(tanggal, konten.konten) }

    override suspend fun ubahCentang(tanggal: LocalDate, bahan: BahanId, dicentang: Boolean) =
        pengguna { it.ubahCentang(tanggal, bahan, dicentang) }

    override suspend fun bahanTersedia(tanggal: LocalDate, konten: KontenBawaan) = pengguna { it.bahanTersedia(tanggal, konten.konten) }

    override suspend fun catatResepDibuka(masakan: MasakanId) = pengguna { it.catatResepDibuka(masakan) }

    override suspend fun simpanTautan(tautan: String, judul: String, tanggal: LocalDate): HasilSimpan =
        pengguna { it.simpanTautan(tautan, judul, tanggal) }

    override suspend fun simpanan(): List<Simpanan> = pengguna { it.simpanan() }

    override suspend fun hapusSimpanan(id: Long) = pengguna { it.hapusSimpanan(id) }

    override suspend fun pulihkanSimpanan(simpanan: Simpanan) = pengguna { it.pulihkanSimpanan(simpanan) }

    override suspend fun hargaIbu(konten: KontenBawaan): Map<BahanId, Int> = pengguna { it.hargaIbu(konten.konten) }

    override suspend fun ubahHargaIbu(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, harga: Int?) = pengguna { p ->
        if (harga == null) p.hapusHargaIbu(bahan) else p.simpanHargaIbu(bahan, harga, tanggal)
        p.susunUlangKalauBelumDipilih(tanggal, konten)
    }

    override suspend fun tidakDoyan(konten: KontenBawaan): TidakDoyan = pengguna { it.tidakDoyan(konten.konten) }

    override suspend fun tandaiBahanTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, tandai: Boolean) = pengguna { p ->
        p.ubahTidakDoyanBahan(bahan, tandai)
        p.susunUlangKarenaSelera(tanggal, konten)
        Unit
    }

    override suspend fun tandaiTidakDoyan(tanggal: LocalDate, konten: KontenBawaan, masakan: MasakanId, tandai: Boolean): HasilPilihan =
        pengguna { p ->
            p.ubahTidakDoyan(masakan, tandai)
            p.susunUlangKarenaSelera(tanggal, konten)
        }

    /** SK-3 dan HI-19: langsung disusun ulang; HI-16: putaran Ganti tetap; HI-20: catatan tampil dikosongkan. */
    private suspend fun SumberPengguna.susunUlangKarenaSelera(tanggal: LocalDate, konten: KontenBawaan): HasilPilihan {
        val putaran = pilihanHari(tanggal, konten.konten)?.putaran ?: PUTARAN_AWAL
        simpanLaukTampil(tanggal, emptySet())
        val hasil = masukan(tanggal, konten).susun(tanggal, konten, emptySet(), putaran)
        simpanPilihan(tanggal, putaran, hasil)
        return hasil
    }

    override suspend fun ubahTersedia(tanggal: LocalDate, konten: KontenBawaan, bahan: BahanId, diRumah: Boolean, dicentang: Boolean) = pengguna { p ->
        if (diRumah) p.ubahDiRumah(tanggal, bahan, dicentang) else p.ubahDijual(tanggal, bahan, dicentang)
        p.susunUlangKalauBelumDipilih(tanggal, konten)
    }

    /**
     * HI-19: pilihan [tanggal] dihitung ulang, kecuali menunya sudah dipilih (HI-23). Pilihan yang
     * belum pernah disusun akan disusun saat Hari Ini dibuka.
     */
    private suspend fun SumberPengguna.susunUlangKalauBelumDipilih(tanggal: LocalDate, konten: KontenBawaan) {
        val tersimpan = pilihanHari(tanggal, konten.konten) ?: return
        if (riwayat(konten.konten).any { it.tanggal == tanggal }) return
        // HI-16: jumlah Ganti hari itu tetap; HI-20: catatan tampil dikosongkan.
        simpanLaukTampil(tanggal, emptySet())
        val hasil = masukan(tanggal, konten).susun(tanggal, konten, emptySet(), tersimpan.putaran)
        simpanPilihan(tanggal, tersimpan.putaran, hasil)
    }

    /** Masukan aturan dari pengguna.db untuk [tanggal]. */
    private class Masukan(
        val pengaturan: Pengaturan,
        val harga: DaftarHarga,
        val tersedia: BahanTersedia,
        val tidakDoyan: TidakDoyan,
        val riwayat: List<MenuDimasak>,
    ) {
        fun susun(tanggal: LocalDate, konten: KontenBawaan, laukSudahTampil: Set<MasakanId>, putaran: Int) = susunPilihan(
            tanggal = tanggal,
            uangBelanja = pengaturan.uangBelanja,
            anggota = pengaturan.anggota,
            konten = konten.konten,
            harga = harga,
            tersedia = tersedia,
            tidakDoyan = tidakDoyan,
            riwayat = riwayat,
            laukSudahTampil = laukSudahTampil,
            urutan = urutanSeri(tanggal, putaran, konten.konten),
        )

        /** HI-19: kartu yang tersimpan, biayanya dengan harga dan centang saat ini. */
        fun dariSimpanan(tersimpan: PilihanHari, konten: KontenBawaan) = pilihanDariSimpanan(
            tersimpan.pilihan.map { Menu(it.lauk, it.sayur, it.pelengkap) },
            pengaturan.anggota, konten.konten, harga, tersedia.diRumah,
        )
    }

    private suspend fun SumberPengguna.masukan(tanggal: LocalDate, konten: KontenBawaan) = Masukan(
        pengaturan = checkNotNull(pengaturan()) { "Pertanyaan Awal belum dijawab" },
        harga = konten.harga.denganHargaIbu(hargaIbu(konten.konten)),
        tersedia = bahanTersedia(tanggal, konten.konten),
        tidakDoyan = tidakDoyan(konten.konten),
        riwayat = riwayat(konten.konten),
    )

    /**
     * Menyimpan kartu LENGKAP dan SEBAGIAN supaya sama sepanjang hari. KURANG dan HABIS tidak
     * disimpan (pilihan lama tanggal itu dihapus): keduanya tidak memakai masa jeda atau catatan
     * tampil, jadi hasilnya sama setiap kali disusun dari masukan yang sama.
     */
    private suspend fun SumberPengguna.simpanPilihan(tanggal: LocalDate, putaran: Int, hasil: HasilPilihan) {
        val menu = when (hasil) {
            is HasilPilihan.Lengkap -> hasil.pilihan
            is HasilPilihan.Sebagian -> hasil.pilihan
            is HasilPilihan.Kurang, is HasilPilihan.Habis -> emptyList()
        }
        simpanPilihanHari(PilihanHari(tanggal, putaran, menu.mapIndexed { i, m -> PilihanTersimpan(i + 1, m.lauk, m.sayur, m.pelengkap) }))
    }

    private suspend fun <T> pengguna(blok: suspend (SumberPengguna) -> T): T = SumberPengguna.buka(context).use { blok(it) }

    override suspend fun hakPakai(): HakPakai = pengguna {
        val gratis = it.masaGratis()
        hakPakai(gratis?.tanggalMulai, gratis?.tanggalTerakhirDibuka, hariIni(), it.sudahAktif())
    }

    override suspend fun resepDibuka(konten: KontenBawaan): Set<MasakanId> = pengguna { it.resepDibuka(konten.konten) }

    override suspend fun masukkanKode(masukan: String): HasilKode {
        val daftar = daftarKode?.invoke() ?: SumberKonten.buka(context).use { it.kodeAktivasi() }
        // BY-11: tanggal HP apa adanya, bukan tanggal terakhir dibuka (BY-2).
        val hari = hariIni()
        val hasil = periksaKode(masukan, daftar, hari)
        if (hasil is HasilKode.Diterima) pengguna { it.aktifkan(hasil.sidik, hari) }
        return hasil
    }

    override suspend fun menuTerakhir(konten: KontenBawaan): MenuDimasak? = pengguna { p ->
        val hari = hariIni()
        p.riwayat(konten.konten).filter { it.tanggal <= hari }.maxByOrNull { it.tanggal }
    }

}
