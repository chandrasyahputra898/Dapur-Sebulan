package io.github.chandrasyahputra898.dapur.inti

/** Satuan dasar bahan di resep (PRD 7.1): gram, ml, atau butir. */
enum class SatuanDasar(val teks: String) {
    GRAM("gram"),
    ML("ml"),
    BUTIR("butir"),
    ;

    companion object {
        fun dariTeks(teks: String): SatuanDasar = entries.first { it.teks == teks }
    }
}

/**
 * RS-2: jumlah bahan untuk [anggota] orang dari resep 4 porsi (HI-1). Gram dan ml dibulatkan ke
 * kelipatan [AngkaTetap.KELIPATAN_TAKARAN_RESEP] terdekat, butir dibulatkan ke atas; paling
 * sedikit satu kelipatan atau satu butir.
 */
fun takaranKeluarga(jumlahEmpatPorsi: Int, anggota: Int, satuan: SatuanDasar): Int {
    // Dihitung dengan bilangan bulat: total / PORSI_RESEP adalah takaran sebenarnya.
    val total = jumlahEmpatPorsi.toLong() * anggota
    val porsi = AngkaTetap.PORSI_RESEP.toLong()
    return when (satuan) {
        SatuanDasar.BUTIR -> maxOf(1L, (total + porsi - 1) / porsi)
        SatuanDasar.GRAM, SatuanDasar.ML -> {
            val kelipatan = AngkaTetap.KELIPATAN_TAKARAN_RESEP.toLong()
            val penyebut = porsi * kelipatan
            maxOf(kelipatan, (total + penyebut / 2) / penyebut * kelipatan)
        }
    }.toInt()
}

/** "750 gram", "6 butir". */
fun tulisTakaranResep(jumlah: Int, satuan: SatuanDasar): String = "$jumlah ${satuan.teks}"
