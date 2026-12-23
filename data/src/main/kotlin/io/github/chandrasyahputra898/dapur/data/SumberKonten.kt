package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.room.Room
import io.github.chandrasyahputra898.dapur.inti.SidikKode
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
import io.github.chandrasyahputra898.dapur.inti.SatuanDasar
import java.time.LocalDate
import java.util.Locale

/**
 * Isi konten.db dalam bentuk yang dipakai :inti, ditambah nama berkas foto setiap masakan di
 * aset [FOLDER_FOTO].
 */
data class KontenBawaan(
    val konten: Konten,
    val harga: DaftarHarga,
    val foto: Map<MasakanId, String>,
    val info: Map<MasakanId, InfoMasakan>,
    /** Tanggal data harga awal terbaru, untuk "diperbarui [bulan tahun]" (HG-5); null kalau belum ada harga. */
    val tanggalHarga: LocalDate? = null,
    /** Isi Detail Resep per masakan (PRD 7.1). */
    val resep: Map<MasakanId, IsiResep> = emptyMap(),
    /** Satuan dasar setiap bahan untuk takaran resep (RS-2). */
    val satuanDasar: Map<BahanId, SatuanDasar> = emptyMap(),
)

/**
 * Isi Detail Resep: [langkah] urut, [asalDaerah], [alergen] (misalnya "telur", SK-4), dan
 * [pengganti] bahan kalau ada ("tongkol bisa diganti ikan kembung").
 */
data class IsiResep(
    val langkah: List<String>,
    val asalDaerah: String,
    val alergen: List<String>,
    val pengganti: Map<BahanId, String>,
    /** Pembuat, lisensi, dan asal foto milik orang lain; kosong untuk foto atau gambar sendiri. */
    val sumberFoto: String = "",
)

/** Keterangan masakan untuk tampilan: lama memasak dan tingkat pedas 0 sampai 3 (PRD 7.1). */
data class InfoMasakan(val waktuMenit: Int, val pedas: Int)

/** Folder foto masakan di aset aplikasi, disalin bersama konten.db. */
const val FOLDER_FOTO = "foto"

/** Nama konten.db di aset aplikasi, disalin oleh tugas Gradle :data:salinKontenDb. */
private const val ASET_KONTEN = "konten.db"

private val POLA_BERKAS_KONTEN = Regex("""konten-\d+\.db""")

/**
 * konten.db bawaan aplikasi (PRD 7.1): disalin dari aset, hanya dibaca, dan diganti utuh setiap
 * kali aplikasi dipasang atau diperbarui.
 */
class SumberKonten private constructor(private val db: KontenDb) : AutoCloseable {
    /** Semua masakan, bahan, dan harga awal. */
    suspend fun muat(): KontenBawaan {
        val dao = db.dao()
        val barisBahanResep = dao.masakanBahan()
        val bahanResep = barisBahanResep.groupBy({ it.masakanId }, { BahanResep(BahanId(it.bahanId), it.jumlah) })
        val pengganti = barisBahanResep.filter { !it.pengganti.isNullOrBlank() }
            .groupBy({ it.masakanId }, { BahanId(it.bahanId) to it.pengganti!!.trim() })
        val langkah = dao.langkah().groupBy({ it.masakanId }, { it.teks })
        val barisMasakan = dao.masakan()
        val masakan = barisMasakan.map {
            Masakan(MasakanId(it.id), it.nama, JenisMasakan.valueOf(it.jenis.uppercase(Locale.ROOT)), bahanResep[it.id].orEmpty())
        }
        val barisBahan = dao.bahan()
        val satuanDasar = barisBahan.associate { BahanId(it.id) to SatuanDasar.dariTeks(it.satuanDasar) }
        val resep = barisMasakan.associate {
            MasakanId(it.id) to IsiResep(
                langkah = langkah[it.id].orEmpty(),
                asalDaerah = it.asalDaerah,
                alergen = it.alergen.split(',').map(String::trim).filter(String::isNotEmpty),
                pengganti = pengganti[it.id].orEmpty().toMap(),
                sumberFoto = it.sumberFoto,
            )
        }
        val bahan = barisBahan.map { Bahan(BahanId(it.id), it.nama, it.isiPerSatuan, it.bumbuDapur, KelompokBahan.dariTeks(it.kelompok), it.satuanPasar) }
        val barisHarga = dao.hargaAwal()
        val harga = barisHarga.associate { BahanId(it.bahanId) to Harga(it.bawah, it.atas) }
        val tanggalHarga = barisHarga.maxOfOrNull { LocalDate.parse(it.tanggal) }
        val foto = barisMasakan.associate { MasakanId(it.id) to it.foto }
        val info = barisMasakan.associate { MasakanId(it.id) to InfoMasakan(it.waktuMenit, it.pedas) }
        return KontenBawaan(Konten(masakan, bahan), DaftarHarga(harga), foto, info, tanggalHarga, resep, satuanDasar)
    }

    /** BY-10: sidik kode aktivasi beserta masa berlakunya, untuk memeriksa kode yang dimasukkan. */
    suspend fun kodeAktivasi(): List<SidikKode> =
        db.dao().kodeAktivasi().map { SidikKode(it.sidik, LocalDate.parse(it.berlakuDari), LocalDate.parse(it.berlakuSampai)) }

    override fun close() = db.close()

    companion object {
        /** Membuka konten.db untuk pemasangan aplikasi yang sedang berjalan. */
        fun buka(context: Context): SumberKonten = buka(context, versiPasang(context))

        /**
         * [versiPasang] berubah setiap kali APK dipasang atau diperbarui. Setiap versi memakai salinan
         * sendiri, jadi konten baru di APK selalu disalin ulang dari aset, dan salinan lama dihapus.
         */
        internal fun buka(context: Context, versiPasang: Long): SumberKonten {
            val nama = berkasKonten(versiPasang)
            context.databaseList()
                .filter { it != nama && POLA_BERKAS_KONTEN.matches(it) }
                .forEach { context.deleteDatabase(it) }
            val db = Room.databaseBuilder(context, KontenDb::class.java, nama)
                .createFromAsset(ASET_KONTEN)
                .build()
            return SumberKonten(db)
        }

        /** Waktu APK terakhir dipasang atau diperbarui. */
        private fun versiPasang(context: Context): Long {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            return info.lastUpdateTime
        }
    }
}

/** Nama berkas salinan konten.db untuk satu pemasangan. */
internal fun berkasKonten(versiPasang: Long): String = "konten-$versiPasang.db"
