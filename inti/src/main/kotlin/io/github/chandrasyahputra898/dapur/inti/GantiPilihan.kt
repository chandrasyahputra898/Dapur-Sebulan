package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/**
 * Hasil tombol Ganti (HI-20): pilihan baru, catatan lauk yang sudah tampil hari itu untuk disimpan,
 * dan [diulang] kalau catatan itu baru saja dikosongkan karena semua lauk yang cukup sudah tampil.
 */
data class HasilGanti(val hasil: HasilPilihan, val laukSudahTampil: Set<MasakanId>, val diulang: Boolean)

/**
 * Tombol Ganti Pilihan (HI-20). Lauk di kartu yang sedang tampil ([laukDiKartu]) dicatat sudah
 * tampil, lalu pilihan disusun lagi dengan HI-9 dan HI-14. Kalau semua lauk yang cukup (pasangan
 * HI-8 setelah tidak doyan disaring) sudah tercatat, catatannya dikosongkan dan susunan diulang
 * dari awal. [urutan] memakai jumlah Ganti yang baru (HI-16).
 */
fun gantiPilihan(
    tanggal: LocalDate,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    tersedia: BahanTersedia,
    tidakDoyan: TidakDoyan,
    riwayat: List<MenuDimasak>,
    laukSudahTampil: Set<MasakanId>,
    laukDiKartu: Collection<MasakanId>,
    urutan: PengurutSeri,
): HasilGanti {
    val catatan = laukSudahTampil + laukDiKartu
    val laukCukup = susunPasangan(
        masakan = saringTidakDoyan(konten, tidakDoyan),
        tanggal = tanggal,
        uangBelanja = uangBelanja,
        anggota = anggota,
        konten = konten,
        harga = harga,
        diRumah = tersedia.diRumah,
        riwayat = riwayat,
        laukSudahTampil = emptySet(),
    ).map { it.lauk }.toSet()
    // KURANG tidak punya lauk yang cukup, jadi catatannya tidak pernah dianggap penuh.
    val diulang = laukCukup.isNotEmpty() && catatan.containsAll(laukCukup)
    val dipakai = if (diulang) emptySet() else catatan
    val hasil = susunPilihan(tanggal, uangBelanja, anggota, konten, harga, tersedia, tidakDoyan, riwayat, dipakai, urutan)
    return HasilGanti(hasil, dipakai, diulang)
}

/** Lauk di setiap kartu [this], untuk dicatat sudah tampil (HI-20). */
val HasilPilihan.laukDiKartu: List<MasakanId>
    get() = when (this) {
        is HasilPilihan.Lengkap -> pilihan.map { it.lauk }
        is HasilPilihan.Sebagian -> pilihan.map { it.lauk }
        is HasilPilihan.Kurang -> listOf(menu.lauk)
        is HasilPilihan.Habis -> emptyList()
    }
