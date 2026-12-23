package io.github.chandrasyahputra898.dapur

private val CC_BY = Regex("""\bCC BY([- ]SA)? (\d\.\d)( JP)?\b""", RegexOption.IGNORE_CASE)
private val CC0 = Regex("""\bCC0\b""", RegexOption.IGNORE_CASE)

/**
 * Alamat lisensi dari keterangan foto, misalnya "Budi, CC BY-SA 4.0, Wikimedia Commons". CC BY dan
 * CC BY-SA meminta alamat ini ikut disebut. Null kalau tidak ada, misalnya untuk domain publik.
 */
internal fun alamatLisensi(sumberFoto: String): String? {
    CC_BY.find(sumberFoto)?.let {
        val (sa, versi, negara) = it.destructured
        return "creativecommons.org/licenses/" + (if (sa.isEmpty()) "by" else "by-sa") + "/$versi" + (if (negara.isEmpty()) "" else "/jp")
    }
    return if (CC0.containsMatchIn(sumberFoto)) "creativecommons.org/publicdomain/zero/1.0" else null
}
