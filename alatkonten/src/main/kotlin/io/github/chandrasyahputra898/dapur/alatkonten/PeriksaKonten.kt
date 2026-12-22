package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanResep
import io.github.chandrasyahputra898.dapur.inti.DaftarHarga
import io.github.chandrasyahputra898.dapur.inti.Harga
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.KelompokBahan
import io.github.chandrasyahputra898.dapur.inti.Konten
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.laukYangCukup
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.time.LocalDate
import java.util.Locale

/** Batas pemeriksaan konten (PRD 8). Nilai bawaan sesuai PRD; tes boleh memakai nilai lain. */
data class AturanPeriksa(
    /** T-KN-8: uang belanja dan anggota untuk menghitung lauk yang cukup. */
    val uangLaukCukup: Int = 30_000,
    val anggotaLaukCukup: Int = 4,
    val minimalLaukCukup: Int = 10,
    /** KN-2 dan T-KN-6: maksimal 80 KB dan sisi terpanjang 800 piksel. */
    val batasFotoByte: Long = 80L * 1024,
    val sisiFotoMaksimal: Int = 800,
    /** T-KN-10: umur harga paling lama saat rilis. */
    val umurHargaMaksimalHari: Long = 30,
)

/** Nama "tab" untuk kesalahan di berkas id rilis. */
private const val TAB_ID_RILIS = "id rilis"

/** T-KN-2: jumlah langkah paling sedikit untuk setiap masakan. */
private const val MINIMAL_LANGKAH = 2

/**
 * Pemeriksaan konten T-KN-1 sampai T-KN-8, ditambah T-KN-10 kalau [tanggalRilis] diisi.
 * [idRilisSebelumnya] adalah isi berkas id rilis terakhir (lihat [tulisIdRilis]); kalau null,
 * bagian "tidak ada yang hilang" di T-KN-1 dilewati. Keunikan id sudah diperiksa [susunKonten].
 * Urutan hasil: masakan, bahan, bahan resep, harga, lalu T-KN-8 dan T-KN-1.
 */
fun periksaKonten(
    konten: KontenLembar,
    folderFoto: Path,
    idRilisSebelumnya: String? = null,
    tanggalRilis: LocalDate? = null,
    aturan: AturanPeriksa = AturanPeriksa(),
    hariIni: LocalDate = LocalDate.now(),
): List<Kesalahan> {
    val pemeriksa = Pemeriksa(konten, folderFoto, aturan)
    val perBaris = pemeriksa.masakan() + pemeriksa.bahan() + pemeriksa.bahanResep() + pemeriksa.harga(tanggalRilis)
    val adaPelanggaranHarga = perBaris.any { k -> listOf(3, 4, 5).any { k.pesan.startsWith("[T-KN-$it]") } }
    return perBaris + pemeriksa.laukCukup(adaPelanggaranHarga) + idRilisSebelumnya?.let { periksaIdRilis(it, konten.isi, tanggalRilis ?: hariIni) }.orEmpty()
}

/**
 * Isi berkas id rilis: satu baris "masakan <id>" atau "bahan <id>" untuk setiap id, dan
 * "kode <sidik> <berlaku sampai>" untuk setiap kode aktivasi (BY-10).
 */
fun tulisIdRilis(isi: IsiKontenDb): String = buildString {
    isi.masakan.forEach { append("masakan ").append(it.id).append('\n') }
    isi.bahan.forEach { append("bahan ").append(it.id).append('\n') }
    isi.kodeAktivasi.forEach { append("kode ").append(it.sidik).append(' ').append(it.berlakuSampai).append('\n') }
}

private fun salah(letak: Letak, kode: Int, pesan: String) = Kesalahan(letak.tab, letak.baris, "[T-KN-$kode] $pesan")

private class Pemeriksa(private val konten: KontenLembar, private val folderFoto: Path, private val aturan: AturanPeriksa) {
    private val isi = konten.isi

    /** T-KN-2, T-KN-6, dan T-KN-7 untuk setiap masakan. */
    fun masakan(): List<Kesalahan> = isi.masakan.flatMap { m ->
        val letak = konten.letakMasakan.getValue(m.id)
        val bahanResep = isi.masakanBahan.filter { it.masakanId == m.id }
        val jumlahLangkah = isi.langkah.count { it.masakanId == m.id }
        buildList {
            addAll(foto(m.foto).map { (kode, pesan) -> salah(letak, kode, pesan) })
            if (bahanResep.isEmpty()) add(salah(letak, 2, "${m.id} tidak punya bahan"))
            if (jumlahLangkah < MINIMAL_LANGKAH) {
                add(salah(letak, 2, "${m.id} hanya punya $jumlahLangkah langkah, minimal $MINIMAL_LANGKAH"))
            }
            val ditulis = m.alergen.split(",").map { it.trim() }.toSet()
            val dimuat = linkedMapOf<String, MutableList<String>>()
            bahanResep.forEach { br -> konten.alergenBahan[br.bahanId].orEmpty().forEach { dimuat.getOrPut(it) { mutableListOf() } += br.bahanId } }
            dimuat.filterKeys { it !in ditulis }.forEach { (alergen, dari) ->
                add(salah(letak, 7, "memuat $alergen (bahan ${dari.joinToString(", ")}) tetapi kolom alergen tidak menulisnya"))
            }
        }
    }

    /** T-KN-2 (foto ada) dan T-KN-6 (WebP, ukuran berkas, ukuran gambar). */
    private fun foto(nama: String): List<Pair<Int, String>> {
        if (nama.isEmpty()) return listOf(2 to "foto kosong")
        // Hanya nama berkas di folder foto: aplikasi hanya membawa isi folder itu.
        val berkas = try {
            folderFoto.resolve(nama).takeIf { it.fileName?.toString() == nama }
        } catch (_: InvalidPathException) {
            null
        } ?: return listOf(2 to "foto \"$nama\" harus nama berkas saja, tanpa folder")
        if (!Files.isRegularFile(berkas)) return listOf(2 to "foto $nama tidak ada di folder foto")
        val kepala = Files.newInputStream(berkas).use { it.readNBytes(KEPALA_WEBP_BYTE) }
        val gambar = ukuranWebp(kepala) ?: return listOf(6 to "foto $nama bukan berkas WebP")
        return buildList {
            val ukuran = Files.size(berkas)
            if (ukuran > aturan.batasFotoByte) {
                add(6 to "foto $nama ${kb(ukuran)} KB, maksimal ${kb(aturan.batasFotoByte)} KB")
            }
            if (maxOf(gambar.lebar, gambar.tinggi) > aturan.sisiFotoMaksimal) {
                add(6 to "foto $nama ${gambar.lebar} x ${gambar.tinggi} piksel, sisi terpanjang maksimal ${aturan.sisiFotoMaksimal}")
            }
        }
    }

    /** T-KN-3 dan T-KN-5 untuk setiap bahan. */
    fun bahan(): List<Kesalahan> {
        val punyaHarga = isi.hargaAwal.map { it.bahanId }.toSet()
        return isi.bahan.flatMap { b ->
            val letak = konten.letakBahan.getValue(b.id)
            listOfNotNull(
                salah(letak, 3, "${b.id} bukan bumbu dapur tetapi tidak punya harga").takeIf { !b.bumbuDapur && b.id !in punyaHarga },
                salah(letak, 5, "isi_per_satuan harus lebih dari nol, tertulis ${b.isiPerSatuan}").takeIf { b.isiPerSatuan <= 0 },
            )
        }
    }

    /** T-KN-5 untuk setiap bahan resep. */
    fun bahanResep(): List<Kesalahan> = isi.masakanBahan.filter { it.jumlah <= 0 }.map {
        salah(konten.letakMasakanBahan.getValue(it.masakanId to it.bahanId), 5, "jumlah harus lebih dari nol, tertulis ${it.jumlah}")
    }

    /** T-KN-4, dan T-KN-10 kalau [tanggalRilis] diisi. */
    fun harga(tanggalRilis: LocalDate?): List<Kesalahan> = isi.hargaAwal.flatMap { h ->
        val letak = konten.letakHarga.getValue(h.bahanId)
        listOfNotNull(
            when {
                h.bawah <= 0 || h.atas <= 0 -> salah(letak, 4, "harga harus lebih dari nol, tertulis bawah ${h.bawah} dan atas ${h.atas}")
                h.bawah > h.atas -> salah(letak, 4, "harga bawah ${h.bawah} lebih besar dari atas ${h.atas}")
                else -> null
            },
            tanggalRilis?.takeIf { h.tanggal < it.minusDays(aturan.umurHargaMaksimalHari) }?.let {
                salah(letak, 10, "harga ${h.bahanId} bertanggal ${h.tanggal}, lebih dari ${aturan.umurHargaMaksimalHari} hari sebelum rilis $it")
            },
        )
    }

    /** T-KN-8, memakai aturan HI-8 dari :inti. Harga dan jumlah yang salah membuat hitungannya tidak bermakna. */
    fun laukCukup(adaPelanggaranHarga: Boolean): List<Kesalahan> {
        if (adaPelanggaranHarga) {
            return listOf(Kesalahan("masakan", null, "[T-KN-8] belum bisa dihitung karena ada pelanggaran T-KN-3 sampai T-KN-5"))
        }
        val cukup = laukYangCukup(aturan.uangLaukCukup, aturan.anggotaLaukCukup, kontenInti(), daftarHarga())
        if (cukup.size >= aturan.minimalLaukCukup) return emptyList()
        val daftar = isi.masakan.map { it.id }.filter { MasakanId(it) in cukup }.joinToString(", ").ifEmpty { "tidak ada" }
        return listOf(
            Kesalahan(
                "masakan",
                null,
                "[T-KN-8] hanya ${cukup.size} lauk yang cukup dengan ${rupiah(aturan.uangLaukCukup)} untuk " +
                    "${aturan.anggotaLaukCukup} orang ($daftar), minimal ${aturan.minimalLaukCukup}",
            ),
        )
    }

    private fun kontenInti() = Konten(
        masakan = isi.masakan.map { m ->
            Masakan(
                id = MasakanId(m.id),
                nama = m.nama,
                jenis = JenisMasakan.valueOf(m.jenis.uppercase(Locale.ROOT)),
                bahan = isi.masakanBahan.filter { it.masakanId == m.id }.map { BahanResep(BahanId(it.bahanId), it.jumlah) },
            )
        },
        bahan = isi.bahan.map { Bahan(BahanId(it.id), it.nama, it.isiPerSatuan, it.bumbuDapur, KelompokBahan.dariTeks(it.kelompok), it.satuanPasar) },
    )

    private fun daftarHarga() = DaftarHarga(isi.hargaAwal.associate { BahanId(it.bahanId) to Harga(it.bawah, it.atas) })
}

/** T-KN-1: setiap id di rilis sebelumnya masih ada. */
/**
 * T-KN-1: id masakan dan bahan rilis sebelumnya tidak boleh hilang. BY-10: kode aktivasi rilis
 * sebelumnya juga tidak, kecuali masanya sudah lewat pada [hariIni], karena mungkin sudah dibagikan.
 */
private fun periksaIdRilis(teks: String, isi: IsiKontenDb, hariIni: LocalDate): List<Kesalahan> {
    val ada = mapOf(
        "masakan" to isi.masakan.map { it.id }.toSet(),
        "bahan" to isi.bahan.map { it.id }.toSet(),
    )
    val sidikAda = isi.kodeAktivasi.map { it.sidik }.toSet()
    return teks.lines().withIndex().mapNotNull { (i, mentah) ->
        val letak = Letak(TAB_ID_RILIS, i + 1)
        val baris = mentah.trim()
        if (baris.isEmpty() || baris.startsWith("#")) return@mapNotNull null
        val bagian = baris.split(Regex("""\s+"""))
        val daftar = ada[bagian[0]]
        val sampai = if (bagian[0] == "kode" && bagian.size == 3) runCatching { LocalDate.parse(bagian[2]) }.getOrNull() else null
        when {
            sampai != null -> if (bagian[1] !in sidikAda && !sampai.isBefore(hariIni)) {
                salah(letak, 1, "kode bersidik ${bagian[1].take(8)}… berlaku sampai $sampai ada di rilis sebelumnya tetapi hilang")
            } else {
                null
            }
            bagian.size != 2 || daftar == null -> salah(letak, 1, BENTUK_ID_RILIS)
            bagian[1] !in daftar -> salah(letak, 1, "${bagian[0]} ${bagian[1]} ada di rilis sebelumnya tetapi hilang")
            else -> null
        }
    }
}

private const val BENTUK_ID_RILIS = "baris harus berbentuk \"masakan <id>\", \"bahan <id>\", atau \"kode <sidik> <berlaku sampai>\""

/** Ukuran dalam KB, dibulatkan naik supaya 80,1 KB tidak tertulis 80 KB. */
private fun kb(byte: Long): Long = (byte + 1023) / 1024

private fun rupiah(nilai: Int): String = "Rp" + String.format(Locale.ROOT, "%,d", nilai).replace(',', '.')
