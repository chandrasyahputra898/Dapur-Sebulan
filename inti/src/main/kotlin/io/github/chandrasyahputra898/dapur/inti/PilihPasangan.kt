package io.github.chandrasyahputra898.dapur.inti

/**
 * HI-11: 2 poin untuk setiap bahan di rumah yang terpakai dan 1 poin untuk setiap bahan dijual.
 * Bahan yang dicentang di keduanya dihitung sebagai bahan di rumah. Setiap bahan dihitung sekali
 * per menu. Bumbu dapur tidak memberi poin.
 */
internal fun nilaiMenu(masakan: List<MasakanId>, konten: Konten, tersedia: BahanTersedia): Int {
    // MT-3: dipanggil untuk setiap pasangan, jadi memakai indeks konten, bukan menyisir semua masakan.
    val bahanTerpakai = HashSet<BahanId>()
    masakan.toSet().forEach { id -> konten.bahanMasakan[id]?.let(bahanTerpakai::addAll) }
    bahanTerpakai.removeAll(konten.idBumbuDapur)
    return bahanTerpakai.sumOf { bahan ->
        when (bahan) {
            in tersedia.diRumah -> AngkaTetap.POIN_DI_RUMAH
            in tersedia.dijual -> AngkaTetap.POIN_DIJUAL
            else -> 0
        }
    }
}

/**
 * Memilih sampai tiga pasangan, satu per satu tanpa menghitung ulang pilihan sebelumnya.
 *
 * - HI-14: untuk setiap pilihan, mulai lagi dari kelompok 1, lalu 2, lalu 3. Kelompok dianggap
 *   habis kalau tidak ada pasangan dengan lauk yang belum terpilih. Di kelompok 3, menu yang paling
 *   lama dimasak didahulukan sebelum HI-12 atau HI-13.
 * - HI-15: lauk wajib berbeda; sayur yang belum terpakai didahulukan di dalam kelompok yang sama,
 *   dan baru diulang kalau tidak ada lagi, tanpa pindah kelompok. Syarat ini didahulukan daripada
 *   nilai dan tanggal dimasak.
 * - HI-12: pilihan pertama batas atas terendah, seri diputus dengan nilai tertinggi.
 * - HI-13: pilihan kedua dan ketiga nilai tertinggi; biaya tidak dipakai.
 * - HI-16: seri terakhir diputus dengan [urutan], lauk dulu lalu sayur.
 *
 * Pemilihan berhenti kalau tidak ada lagi pasangan dengan lauk yang belum terpilih.
 */
internal fun pilihPasangan(
    pasangan: List<Pasangan>,
    konten: Konten,
    tersedia: BahanTersedia,
    urutan: PengurutSeri,
): List<Pasangan> {
    val nilai = pasangan.associateWith { nilaiMenu(listOf(it.lauk, it.sayur), konten, tersedia) }
    val seri = compareBy<Pasangan>({ urutan.peringkat(it.lauk) }, { urutan.peringkat(it.sayur) })
    val pertama = compareBy<Pasangan> { it.biaya.atas }.thenByDescending { nilai.getValue(it) }.then(seri)
    val berikutnya = compareByDescending<Pasangan> { nilai.getValue(it) }.then(seri)

    val palingLamaDimasak = compareBy<Pasangan> { it.dimasakTerakhir }

    val terpilih = mutableListOf<Pasangan>()
    while (terpilih.size < AngkaTetap.JUMLAH_PILIHAN) {
        val laukTerpakai = terpilih.map { it.lauk }.toSet()
        val sayurTerpakai = terpilih.map { it.sayur }.toSet()
        val kandidat = Kelompok.entries
            .map { k -> pasangan.filter { it.kelompok == k && it.lauk !in laukTerpakai } }
            .firstOrNull { it.isNotEmpty() }
            ?: break
        val sayurBaru = kandidat.filter { it.sayur !in sayurTerpakai }.ifEmpty { kandidat }
        val aturan = if (terpilih.isEmpty()) pertama else berikutnya
        val pembanding = if (kandidat.first().kelompok == Kelompok.DALAM_JEDA) palingLamaDimasak.then(aturan) else aturan
        terpilih += sayurBaru.minWith(pembanding)
    }
    return terpilih
}

/** Peringkat pemutus seri: makin kecil makin didahulukan; yang tidak ada di daftar paling akhir. */
internal fun PengurutSeri.peringkat(id: MasakanId): Int = peringkatMenurutId[id] ?: Int.MAX_VALUE

/** BA-5: bahan di rumah yang dipakai [masakan], urut lauk lalu sayur lalu pelengkap, tanpa bumbu dapur. */
fun bahanDiRumahDipakai(masakan: List<MasakanId>, konten: Konten, diRumah: Set<BahanId>): List<Bahan> {
    val bahan = konten.bahan.associateBy { it.id }
    return masakan
        .mapNotNull { id -> konten.masakan.firstOrNull { it.id == id } }
        .flatMap { m -> m.bahan.map { it.bahan } }
        .distinct()
        .filter { it in diRumah }
        .mapNotNull { bahan[it] }
        .filterNot { it.bumbuDapur }
}
