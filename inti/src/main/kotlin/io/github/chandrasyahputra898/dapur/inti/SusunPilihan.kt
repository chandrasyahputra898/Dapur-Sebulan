package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/**
 * Menyusun tiga pilihan menu untuk satu hari (PRD bagian 4, bentuk di PRD 9).
 * Tanggal dan urutan pemutus seri masuk lewat parameter, tidak pernah diambil sendiri,
 * supaya masukan yang sama selalu memberi hasil yang sama (T-HI-P4).
 *
 * Urutan kerjanya: saring tidak doyan (HI-7), susun pasangan dan kelompok (HI-8 sampai HI-10),
 * pilih pasangan (HI-11 sampai HI-16), tambahkan pelengkap (HI-17), lalu beri label (HI-18).
 */
fun susunPilihan(
    tanggal: LocalDate,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    tersedia: BahanTersedia,
    tidakDoyan: TidakDoyan,
    riwayat: List<MenuDimasak>,
    laukSudahTampil: Set<MasakanId>,
    urutan: PengurutSeri,
): HasilPilihan {
    val masakan = saringTidakDoyan(konten, tidakDoyan)
    if (masakan.none { it.jenis == JenisMasakan.LAUK } || masakan.none { it.jenis == JenisMasakan.SAYUR }) {
        return HasilPilihan.Habis
    }

    val pasangan = susunPasangan(
        masakan, tanggal, uangBelanja, anggota, konten, harga, tersedia.diRumah, riwayat, laukSudahTampil,
    )
    val terpilih = pilihPasangan(pasangan, konten, tersedia, urutan)
    if (terpilih.isEmpty()) {
        TODO("Status KURANG belum ada (tugas 46)")
    }

    val pilihan = tambahPelengkap(
        pasangan = terpilih,
        pelengkap = masakan.filter { it.jenis == JenisMasakan.PELENGKAP },
        uangBelanja = uangBelanja,
        anggota = anggota,
        konten = konten,
        harga = harga,
        tersedia = tersedia,
        urutan = urutan,
    )
    val berlabel = beriLabelPalingHemat(pilihan)
    return if (berlabel.size == AngkaTetap.JUMLAH_PILIHAN) HasilPilihan.Lengkap(berlabel) else HasilPilihan.Sebagian(berlabel)
}
