package io.github.chandrasyahputra898.dapur.inti

import java.time.LocalDate

/** Kelompok pasangan menurut HI-9, berurutan dari yang didahulukan. */
internal enum class Kelompok { BELUM_TAMPIL, SUDAH_TAMPIL, DALAM_JEDA }

/** Satu pasangan lauk dan sayur yang batas atasnya cukup (HI-8). */
internal data class Pasangan(
    val lauk: MasakanId,
    val sayur: MasakanId,
    val biaya: Biaya,
    val kelompok: Kelompok,
    /** Tanggal masak terbaru di antara lauk dan sayur yang masih dalam jeda; null kalau tidak ada. */
    val dimasakTerakhir: LocalDate?,
)

/**
 * HI-7: buang masakan tidak doyan dan semua masakan yang memuat bahan tidak doyan, termasuk
 * pelengkap dan bumbu dapur. Tidak pernah dilonggarkan.
 */
internal fun saringTidakDoyan(konten: Konten, tidakDoyan: TidakDoyan): List<Masakan> =
    konten.masakan.filter { masakan ->
        masakan.id !in tidakDoyan.masakan && masakan.bahan.none { it.bahan in tidakDoyan.bahan }
    }

/**
 * HI-8: semua pasangan lauk dan sayur dari [masakan] yang batas atasnya tidak melebihi uang belanja.
 * Yang dibandingkan batas atas setelah dibulatkan untuk tampil (HI-6), supaya angka di layar tidak
 * pernah melebihi uang belanja (T-HI-P1).
 * HI-9 dan HI-10: setiap pasangan diberi kelompok. Masakan yang dimasak pada tanggal D dijeda sampai
 * D+9; yang dihitung tanggal masak terakhir. Pelengkap di riwayat tidak dijeda.
 */
internal fun susunPasangan(
    masakan: List<Masakan>,
    tanggal: LocalDate,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
    riwayat: List<MenuDimasak>,
    laukSudahTampil: Set<MasakanId>,
): List<Pasangan> {
    val masihDijeda = masakDalamJeda(tanggal, riwayat)
    val lauk = masakan.filter { it.jenis == JenisMasakan.LAUK }
    val sayur = masakan.filter { it.jenis == JenisMasakan.SAYUR }

    return lauk.flatMap { l ->
        sayur.mapNotNull { s ->
            val biaya = hitungBelanja(listOf(l.id, s.id), anggota, konten, harga, diRumah).biaya
            if (bulatkanAtasTampil(biaya.atas) > uangBelanja) return@mapNotNull null
            val dimasakTerakhir = listOfNotNull(masihDijeda[l.id], masihDijeda[s.id]).maxOrNull()
            Pasangan(
                lauk = l.id,
                sayur = s.id,
                biaya = biaya,
                kelompok = when {
                    dimasakTerakhir != null -> Kelompok.DALAM_JEDA
                    l.id in laukSudahTampil -> Kelompok.SUDAH_TAMPIL
                    else -> Kelompok.BELUM_TAMPIL
                },
                dimasakTerakhir = dimasakTerakhir,
            )
        }
    }
}

/** Lauk dan sayur yang masih dalam masa jeda pada [tanggal], dengan tanggal masak terakhirnya. */
private fun masakDalamJeda(tanggal: LocalDate, riwayat: List<MenuDimasak>): Map<MasakanId, LocalDate> {
    val terakhir = HashMap<MasakanId, LocalDate>()
    for (menu in riwayat) {
        for (id in listOf(menu.lauk, menu.sayur)) {
            terakhir.merge(id, menu.tanggal) { a, b -> maxOf(a, b) }
        }
    }
    return terakhir.filterValues { dimasak -> tanggal < dimasak.plusDays(AngkaTetap.MASA_JEDA_HARI) }
}
