package io.github.chandrasyahputra898.dapur.inti

/** Satu baris daftar belanja: berapa satuan pasar yang dibeli dan biayanya. */
data class BarangBelanja(
    val bahan: BahanId,
    val jumlahBeli: Int,
    val biaya: Biaya,
)

/** Daftar belanja satu menu dan biaya totalnya. */
data class Belanja(
    val barang: List<BarangBelanja>,
    val biaya: Biaya,
)

/**
 * Menghitung daftar belanja untuk satu menu (lauk, sayur, dan pelengkap bila ada).
 *
 * - HI-2: kebutuhan bahan yang sama dari semua masakan dijumlahkan dulu.
 * - HI-3: jumlah beli = pembulatan ke atas dari (total x anggota) / (4 x isi per satuan).
 * - HI-4: bahan di rumah dan bumbu dapur dilewati.
 * - HI-5: biaya = jumlah beli x harga, dalam rupiah bulat.
 *
 * Urutan barang mengikuti kemunculan pertama bahan di daftar masakan.
 */
fun hitungBelanja(
    masakan: List<MasakanId>,
    anggota: Int,
    konten: Konten,
    harga: DaftarHarga,
    diRumah: Set<BahanId>,
): Belanja {
    val totalKebutuhan = LinkedHashMap<BahanId, Int>()
    for (id in masakan) {
        val resep = konten.masakan.first { it.id == id }
        for (bahanResep in resep.bahan) {
            totalKebutuhan.merge(bahanResep.bahan, bahanResep.jumlah, Math::addExact)
        }
    }

    val barang = totalKebutuhan.mapNotNull { (id, total) ->
        val bahan = konten.bahan.first { it.id == id }
        if (bahan.bumbuDapur || id in diRumah) return@mapNotNull null
        val jumlahBeli = bagiBulatKeAtas(
            Math.multiplyExact(total, anggota),
            AngkaTetap.PORSI_RESEP * bahan.isiPerSatuan,
        )
        val hargaBahan = harga.harga.getValue(id)
        BarangBelanja(
            bahan = id,
            jumlahBeli = jumlahBeli,
            biaya = Biaya(
                bawah = Math.multiplyExact(jumlahBeli, hargaBahan.bawah),
                atas = Math.multiplyExact(jumlahBeli, hargaBahan.atas),
            ),
        )
    }

    return Belanja(
        barang = barang,
        biaya = Biaya(
            bawah = barang.fold(0) { jumlah, b -> Math.addExact(jumlah, b.biaya.bawah) },
            atas = barang.fold(0) { jumlah, b -> Math.addExact(jumlah, b.biaya.atas) },
        ),
    )
}

/** Pembagian bilangan bulat positif yang dibulatkan ke atas, tanpa Float atau Double (HI-5). */
private fun bagiBulatKeAtas(pembilang: Int, penyebut: Int): Int = (pembilang + penyebut - 1) / penyebut
