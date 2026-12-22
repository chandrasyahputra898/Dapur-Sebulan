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
fun takaranKeluarga(jumlahEmpatPorsi: Int, anggota: Int, satuan: SatuanDasar): Int = TODO()

/** "750 gram", "6 butir". */
fun tulisTakaranResep(jumlah: Int, satuan: SatuanDasar): String = "$jumlah ${satuan.teks}"
