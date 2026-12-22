package io.github.chandrasyahputra898.dapur.inti

/**
 * HI-17: setelah ketiga pasangan terpilih, tambahkan satu pelengkap untuk pilihan kedua lalu
 * ketiga kalau batas atas totalnya, setelah dibulatkan untuk tampil (T-HI-P1), masih cukup. Pilih
 * yang nilai menunya tertinggi (seri diputus [urutan]), tidak boleh sama di dua pilihan, dan tetap
 * ditambahkan walaupun nilainya tidak bertambah. Pilihan pertama tidak diberi pelengkap. Pelengkap
 * tidak dijeda (HI-10).
 */
internal fun tambahPelengkap(
    pasangan: List<Pasangan>,
    pelengkap: List<Masakan>,
    uangBelanja: Int,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    tersedia: BahanTersedia,
    urutan: PengurutSeri,
): List<Pilihan> {
    val terpakai = mutableSetOf<MasakanId>()
    return pasangan.mapIndexed { ke, p ->
        val tanpaPelengkap = Pilihan(p.lauk, p.sayur, pelengkap = null, biaya = p.biaya, palingHemat = false)
        if (ke == 0) return@mapIndexed tanpaPelengkap

        val terbaik = pelengkap
            .filter { it.id !in terpakai }
            .mapNotNull { pel ->
                val menu = listOf(p.lauk, p.sayur, pel.id)
                val biaya = hitungBelanja(menu, anggota, konten, harga, tersedia.diRumah).biaya
                if (bulatkanAtasTampil(biaya.atas) > uangBelanja) null else CalonPelengkap(pel.id, biaya, nilaiMenu(menu, konten, tersedia))
            }
            .minWithOrNull(compareByDescending<CalonPelengkap> { it.nilai }.thenBy { urutan.peringkat(it.id) })
            ?: return@mapIndexed tanpaPelengkap

        terpakai += terbaik.id
        tanpaPelengkap.copy(pelengkap = terbaik.id, biaya = terbaik.biaya)
    }
}

private class CalonPelengkap(val id: MasakanId, val biaya: Biaya, val nilai: Int)

/**
 * HI-18: label "Paling hemat" untuk batas atas terendah di antara kartu yang tampil, dihitung dengan
 * pelengkapnya memakai angka asli. Kalau sama, kartu yang lebih atas. Hanya kalau ada dua kartu atau lebih.
 */
internal fun beriLabelPalingHemat(pilihan: List<Pilihan>): List<Pilihan> {
    if (pilihan.size < 2) return pilihan.map { it.copy(palingHemat = false) }
    val termurah = pilihan.indices.minBy { pilihan[it].biaya.atas }
    return pilihan.mapIndexed { i, p -> p.copy(palingHemat = i == termurah) }
}
