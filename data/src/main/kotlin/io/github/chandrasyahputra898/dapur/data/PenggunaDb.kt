package io.github.chandrasyahputra898.dapur.data

import androidx.room.AutoMigration
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Tabel pengguna.db (PRD 7.2). Kolom mengikuti urutan di PRD. Skema 1 dipakai APK uji tahap 2;
// skema 2 menambah aktivasi, resep_dibuka, dan simpanan untuk tahap 3 (migrasi otomatis 1 ke 2);
// skema 3 menambah pengaturan.tawaran_pengingat_selesai (migrasi otomatis 2 ke 3); skema 4 menambah
// pengaturan.harga_lama_ditutup (migrasi otomatis 3 ke 4).

/** Tabel pengaturan dan masa_gratis hanya punya satu baris. */
internal const val BARIS_TUNGGAL = 1

@Entity(tableName = "pengaturan")
internal data class PengaturanEntitas(
    @PrimaryKey val id: Int = BARIS_TUNGGAL,
    @ColumnInfo(name = "uang_belanja") val uangBelanja: Int,
    val anggota: Int,
    @ColumnInfo(name = "pengingat_aktif") val pengingatAktif: Boolean,
    @ColumnInfo(name = "jam_pengingat") val jamPengingat: LocalTime,
    // Skema 3: PG-1, tawaran pengingat di Hari Ini sudah dijawab atau ditutup.
    @ColumnInfo(name = "tawaran_pengingat_selesai", defaultValue = "0") val tawaranPengingatSelesai: Boolean = false,
    // Skema 4: PS-7, tanggal baris harga lama di Hari Ini terakhir ditutup.
    @ColumnInfo(name = "harga_lama_ditutup") val hargaLamaDitutup: LocalDate? = null,
)

@Entity(tableName = "masa_gratis")
internal data class MasaGratisEntitas(
    @PrimaryKey val id: Int = BARIS_TUNGGAL,
    @ColumnInfo(name = "tanggal_mulai") val tanggalMulai: LocalDate,
    @ColumnInfo(name = "tanggal_terakhir_dibuka") val tanggalTerakhirDibuka: LocalDate,
)

@Entity(tableName = "pilihan_hari", primaryKeys = ["tanggal", "urutan"])
internal data class PilihanHariEntitas(
    val tanggal: LocalDate,
    val putaran: Int,
    val urutan: Int,
    @ColumnInfo(name = "lauk_id") val laukId: String,
    @ColumnInfo(name = "sayur_id") val sayurId: String,
    @ColumnInfo(name = "pelengkap_id") val pelengkapId: String?,
)

/** Lauk yang sudah tampil sebelum tombol Ganti ditekan, hanya untuk satu tanggal (HI-20). */
@Entity(tableName = "lauk_tampil", primaryKeys = ["tanggal", "lauk_id"])
internal data class LaukTampilEntitas(
    val tanggal: LocalDate,
    @ColumnInfo(name = "lauk_id") val laukId: String,
)

/** Satu menu yang dimasak per tanggal (HI-22). */
@Entity(tableName = "riwayat_masak")
internal data class RiwayatMasakEntitas(
    @PrimaryKey val tanggal: LocalDate,
    @ColumnInfo(name = "lauk_id") val laukId: String,
    @ColumnInfo(name = "sayur_id") val sayurId: String,
    @ColumnInfo(name = "pelengkap_id") val pelengkapId: String?,
)

@Entity(tableName = "belanja_centang", primaryKeys = ["tanggal", "bahan_id"])
internal data class BelanjaCentangEntitas(
    val tanggal: LocalDate,
    @ColumnInfo(name = "bahan_id") val bahanId: String,
)

/** [jenis] masakan atau bahan. */
@Entity(tableName = "tidak_doyan", primaryKeys = ["jenis", "ref_id"])
internal data class TidakDoyanEntitas(
    val jenis: String,
    @ColumnInfo(name = "ref_id") val refId: String,
)

/** [jenis] rumah atau dijual. */
@Entity(tableName = "bahan_tersedia", primaryKeys = ["tanggal", "jenis", "bahan_id"])
internal data class BahanTersediaEntitas(
    @ColumnInfo(name = "bahan_id") val bahanId: String,
    val jenis: String,
    val tanggal: LocalDate,
)

@Entity(tableName = "harga_ibu")
internal data class HargaIbuEntitas(
    @PrimaryKey @ColumnInfo(name = "bahan_id") val bahanId: String,
    val harga: Int,
    @ColumnInfo(name = "diubah_pada") val diubahPada: LocalDate,
)

/** Kode aktivasi yang diterima: hanya sidiknya yang disimpan, satu baris (PRD 6). */
@Entity(tableName = "aktivasi")
internal data class AktivasiEntitas(
    @PrimaryKey val id: Int = BARIS_TUNGGAL,
    val sidik: String,
    @ColumnInfo(name = "tanggal_aktif") val tanggalAktif: LocalDate,
)

/** Masakan yang resepnya pernah dibuka, supaya tetap bisa dibuka setelah masa gratis habis. */
@Entity(tableName = "resep_dibuka")
internal data class ResepDibukaEntitas(
    @PrimaryKey @ColumnInfo(name = "masakan_id") val masakanId: String,
)

/** Resep dari luar yang disimpan ibu; satu tautan hanya disimpan sekali. */
@Entity(tableName = "simpanan", indices = [Index(value = ["tautan"], unique = true)])
internal data class SimpananEntitas(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tautan: String,
    val judul: String,
    @ColumnInfo(name = "dibuat_pada") val dibuatPada: LocalDate,
)

internal const val JENIS_MASAKAN = "masakan"
internal const val JENIS_BAHAN = "bahan"
internal const val TERSEDIA_RUMAH = "rumah"
internal const val TERSEDIA_DIJUAL = "dijual"

/** DT-3: tanggal disimpan sebagai teks YYYY-MM-DD, jam sebagai HH:mm. */
internal class PengubahWaktu {
    @TypeConverter
    fun keTeks(tanggal: LocalDate): String = tanggal.toString()

    @TypeConverter
    fun keTanggal(teks: String): LocalDate = LocalDate.parse(teks)

    @TypeConverter
    fun keTeks(jam: LocalTime): String = jam.format(FORMAT_JAM)

    @TypeConverter
    fun keJam(teks: String): LocalTime = LocalTime.parse(teks, FORMAT_JAM)

    private companion object {
        val FORMAT_JAM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}

@Dao
internal abstract class PenggunaDao {
    @Query("SELECT * FROM pengaturan WHERE id = $BARIS_TUNGGAL")
    abstract suspend fun pengaturan(): PengaturanEntitas?

    @Upsert
    abstract suspend fun simpan(pengaturan: PengaturanEntitas)

    // Perubahan satu isian hanya menulis kolomnya, supaya simpanan dari layar lain yang berjalan
    // bersamaan tidak tertimpa nilai lama (AT-1).
    @Query("UPDATE pengaturan SET uang_belanja = :uangBelanja")
    abstract suspend fun ubahUangBelanja(uangBelanja: Int)

    @Query("UPDATE pengaturan SET anggota = :anggota")
    abstract suspend fun ubahAnggota(anggota: Int)

    @Query("UPDATE pengaturan SET pengingat_aktif = :aktif, tawaran_pengingat_selesai = 1")
    abstract suspend fun aturPengingat(aktif: Boolean)

    @Query("UPDATE pengaturan SET tawaran_pengingat_selesai = 1")
    abstract suspend fun tutupTawaranPengingat()

    @Query("UPDATE pengaturan SET harga_lama_ditutup = :tanggal")
    abstract suspend fun tutupHargaLama(tanggal: LocalDate)

    @Query("UPDATE pengaturan SET jam_pengingat = :jam")
    abstract suspend fun ubahJamPengingat(jam: LocalTime)

    @Query("DELETE FROM pengaturan")
    protected abstract suspend fun kosongkanPengaturan()

    @Query("DELETE FROM pilihan_hari")
    protected abstract suspend fun kosongkanPilihanHari()

    @Query("DELETE FROM riwayat_masak")
    protected abstract suspend fun kosongkanRiwayat()

    @Query("DELETE FROM belanja_centang")
    protected abstract suspend fun kosongkanCentang()

    @Query("DELETE FROM tidak_doyan")
    protected abstract suspend fun kosongkanTidakDoyan()

    @Query("DELETE FROM bahan_tersedia")
    protected abstract suspend fun kosongkanBahanTersedia()

    @Query("DELETE FROM harga_ibu")
    protected abstract suspend fun kosongkanHargaIbu()

    @Query("DELETE FROM simpanan")
    protected abstract suspend fun kosongkanSimpanan()

    /**
     * AT-2: semua data ibu dihapus dalam satu transaksi. masa_gratis, aktivasi, dan resep_dibuka
     * sengaja tidak disentuh supaya masa gratis tidak terulang dan resep yang sudah terbuka tetap terbuka.
     */
    @Transaction
    open suspend fun hapusDataIbu() {
        kosongkanPengaturan()
        kosongkanPilihanHari()
        hapusLaukTampil()
        kosongkanRiwayat()
        kosongkanCentang()
        kosongkanTidakDoyan()
        kosongkanBahanTersedia()
        kosongkanHargaIbu()
        kosongkanSimpanan()
    }

    @Query("SELECT * FROM masa_gratis WHERE id = $BARIS_TUNGGAL")
    abstract suspend fun masaGratis(): MasaGratisEntitas?

    @Upsert
    abstract suspend fun simpan(masaGratis: MasaGratisEntitas)

    /** BY-2: hanya memajukan tanggal terakhir dibuka, satu pernyataan supaya tidak berebut dengan penulis lain. */
    @Query("UPDATE masa_gratis SET tanggal_terakhir_dibuka = :tanggal WHERE id = $BARIS_TUNGGAL AND tanggal_terakhir_dibuka < :tanggal")
    abstract suspend fun catatDibuka(tanggal: LocalDate)

    @Query("SELECT * FROM pilihan_hari WHERE tanggal = :tanggal ORDER BY urutan")
    abstract suspend fun pilihanHari(tanggal: LocalDate): List<PilihanHariEntitas>

    @Query("DELETE FROM pilihan_hari WHERE tanggal = :tanggal")
    protected abstract suspend fun hapusPilihanHari(tanggal: LocalDate)

    @Upsert
    protected abstract suspend fun simpanPilihan(pilihan: List<PilihanHariEntitas>)

    /** HI-19: pilihan satu tanggal selalu diganti utuh. */
    @Transaction
    open suspend fun gantiPilihanHari(tanggal: LocalDate, pilihan: List<PilihanHariEntitas>) {
        hapusPilihanHari(tanggal)
        simpanPilihan(pilihan)
    }

    @Query("SELECT lauk_id FROM lauk_tampil WHERE tanggal = :tanggal")
    abstract suspend fun laukTampil(tanggal: LocalDate): List<String>

    @Query("DELETE FROM lauk_tampil")
    protected abstract suspend fun hapusLaukTampil()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun simpanLaukTampil(lauk: List<LaukTampilEntitas>)

    /** HI-20: catatan diganti utuh, dan catatan tanggal lain ikut dibuang karena tidak dipakai lagi. */
    @Transaction
    open suspend fun gantiLaukTampil(tanggal: LocalDate, lauk: Set<String>) {
        hapusLaukTampil()
        simpanLaukTampil(lauk.map { LaukTampilEntitas(tanggal, it) })
    }

    @Query("SELECT * FROM riwayat_masak ORDER BY tanggal")
    abstract suspend fun riwayat(): List<RiwayatMasakEntitas>

    @Query("SELECT EXISTS(SELECT 1 FROM riwayat_masak WHERE tanggal = :tanggal)")
    abstract suspend fun adaRiwayat(tanggal: LocalDate): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM aktivasi)")
    abstract suspend fun adaAktivasi(): Boolean

    @Upsert
    abstract suspend fun simpanAktivasi(aktivasi: AktivasiEntitas)

    @Upsert
    abstract suspend fun catat(riwayat: RiwayatMasakEntitas)

    @Query("DELETE FROM riwayat_masak WHERE tanggal = :tanggal")
    abstract suspend fun hapusRiwayat(tanggal: LocalDate)

    @Query("SELECT bahan_id FROM belanja_centang WHERE tanggal = :tanggal")
    abstract suspend fun centang(tanggal: LocalDate): List<String>

    @Upsert
    abstract suspend fun centang(centang: BelanjaCentangEntitas)

    @Query("DELETE FROM belanja_centang WHERE tanggal = :tanggal AND bahan_id = :bahanId")
    abstract suspend fun hapusCentang(tanggal: LocalDate, bahanId: String)

    @Query("SELECT * FROM tidak_doyan")
    abstract suspend fun tidakDoyan(): List<TidakDoyanEntitas>

    @Upsert
    abstract suspend fun simpanTidakDoyan(baris: TidakDoyanEntitas)

    @Query("DELETE FROM tidak_doyan WHERE jenis = :jenis AND ref_id = :refId")
    abstract suspend fun hapusTidakDoyan(jenis: String, refId: String)

    /** Centang dijual tanggal itu saja (BA-3) dan centang di rumah sejak tanggal mana pun sampai tanggal itu (BA-4). */
    @Query(
        "SELECT * FROM bahan_tersedia WHERE (jenis = '$TERSEDIA_DIJUAL' AND tanggal = :tanggal) " +
            "OR (jenis = '$TERSEDIA_RUMAH' AND tanggal <= :tanggal)",
    )
    abstract suspend fun bahanTersedia(tanggal: LocalDate): List<BahanTersediaEntitas>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun simpanTersedia(baris: BahanTersediaEntitas)

    @Query("DELETE FROM bahan_tersedia WHERE jenis = '$TERSEDIA_RUMAH' AND bahan_id = :bahanId")
    protected abstract suspend fun hapusDiRumah(bahanId: String)

    @Query("DELETE FROM bahan_tersedia WHERE jenis = '$TERSEDIA_DIJUAL' AND (tanggal < :tanggal OR (tanggal = :tanggal AND bahan_id = :bahanId))")
    protected abstract suspend fun hapusDijual(tanggal: LocalDate, bahanId: String)

    /** Satu baris di rumah per bahan, bertanggal hari dicentang; centang lama bahan itu diganti. */
    @Transaction
    open suspend fun ubahDiRumah(tanggal: LocalDate, bahanId: String, ada: Boolean) {
        hapusDiRumah(bahanId)
        if (ada) simpanTersedia(BahanTersediaEntitas(bahanId, TERSEDIA_RUMAH, tanggal))
    }

    /** Centang dijual tanggal sebelumnya sudah tidak berlaku (BA-3), jadi ikut dibersihkan. */
    @Transaction
    open suspend fun ubahDijual(tanggal: LocalDate, bahanId: String, dijual: Boolean) {
        hapusDijual(tanggal, bahanId)
        if (dijual) simpanTersedia(BahanTersediaEntitas(bahanId, TERSEDIA_DIJUAL, tanggal))
    }

    @Query("SELECT * FROM harga_ibu")
    abstract suspend fun hargaIbu(): List<HargaIbuEntitas>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun catatResepDibuka(resep: ResepDibukaEntitas)

    @Query("SELECT * FROM resep_dibuka")
    abstract suspend fun resepDibuka(): List<ResepDibukaEntitas>

    /** -1 kalau tautannya sudah ada (indeks unik tautan). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun simpanSimpanan(simpanan: SimpananEntitas): Long

    @Query("SELECT * FROM simpanan ORDER BY id DESC")
    abstract suspend fun simpanan(): List<SimpananEntitas>

    @Query("DELETE FROM simpanan WHERE id = :id")
    abstract suspend fun hapusSimpanan(id: Long)

    @Upsert
    abstract suspend fun simpanHargaIbu(harga: HargaIbuEntitas)

    @Query("DELETE FROM harga_ibu WHERE bahan_id = :bahanId")
    abstract suspend fun hapusHargaIbu(bahanId: String)
}

/** Skema diekspor ke data/schemas; setiap perubahan versi wajib punya migrasi dan tesnya (T-DT-1). */
@Database(
    entities = [
        PengaturanEntitas::class, MasaGratisEntitas::class, PilihanHariEntitas::class, LaukTampilEntitas::class, RiwayatMasakEntitas::class,
        BelanjaCentangEntitas::class, TidakDoyanEntitas::class, BahanTersediaEntitas::class, HargaIbuEntitas::class,
        AktivasiEntitas::class, ResepDibukaEntitas::class, SimpananEntitas::class,
    ],
    version = 4,
    exportSchema = true,
    // 1 ke 2 hanya menambah tabel, 2 ke 3 hanya menambah kolom dengan nilai awal, jadi cukup migrasi
    // otomatis Room; isi lama tidak disentuh (T-DT-1).
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4)],
)
@TypeConverters(PengubahWaktu::class)
internal abstract class PenggunaDb : RoomDatabase() {
    abstract fun dao(): PenggunaDao
}
