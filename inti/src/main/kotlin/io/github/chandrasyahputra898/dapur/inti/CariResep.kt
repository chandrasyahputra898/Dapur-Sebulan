package io.github.chandrasyahputra898.dapur.inti

/** RS-1: masakan yang namanya memuat [kata], tanpa membedakan huruf besar dan kecil; kosong berarti semua. */
fun cariMasakan(masakan: List<Masakan>, kata: String): List<Masakan> {
    val dicari = kata.trim()
    return if (dicari.isEmpty()) masakan else masakan.filter { it.nama.contains(dicari, ignoreCase = true) }
}

/** HI-7 dan T-SK-3: masakan ini ditandai tidak doyan, atau memuat bahan yang ditandai tidak doyan. */
fun TidakDoyan.menolak(masakan: Masakan): Boolean =
    masakan.id in this.masakan || masakan.bahan.any { it.bahan in bahan }
