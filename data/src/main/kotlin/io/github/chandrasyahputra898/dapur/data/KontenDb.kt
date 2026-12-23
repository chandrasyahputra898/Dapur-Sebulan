package io.github.chandrasyahputra898.dapur.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

// Tabel konten.db (PRD 7.1). Kolom, tipe, NOT NULL, dan kunci utama harus sama persis dengan
// yang ditulis :alatkonten (TulisKontenDb.kt); Room menolak berkas bawaan yang skemanya berbeda.

@Entity(tableName = "masakan")
internal data class MasakanEntitas(
    @PrimaryKey val id: String,
    val nama: String,
    val jenis: String,
    @ColumnInfo(name = "waktu_menit") val waktuMenit: Int,
    val pedas: Int,
    @ColumnInfo(name = "asal_daerah") val asalDaerah: String,
    val foto: String,
    val alergen: String,
    @ColumnInfo(name = "sumber_foto") val sumberFoto: String,
)

@Entity(tableName = "langkah", primaryKeys = ["masakan_id", "urutan"])
internal data class LangkahEntitas(
    @ColumnInfo(name = "masakan_id") val masakanId: String,
    val urutan: Int,
    val teks: String,
)

@Entity(tableName = "bahan")
internal data class BahanEntitas(
    @PrimaryKey val id: String,
    val nama: String,
    val kelompok: String,
    @ColumnInfo(name = "satuan_dasar") val satuanDasar: String,
    @ColumnInfo(name = "satuan_pasar") val satuanPasar: String,
    @ColumnInfo(name = "isi_per_satuan") val isiPerSatuan: Int,
    @ColumnInfo(name = "bumbu_dapur") val bumbuDapur: Boolean,
)

@Entity(tableName = "masakan_bahan", primaryKeys = ["masakan_id", "bahan_id"])
internal data class MasakanBahanEntitas(
    @ColumnInfo(name = "masakan_id") val masakanId: String,
    @ColumnInfo(name = "bahan_id") val bahanId: String,
    val jumlah: Int,
    val pengganti: String?,
)

@Entity(tableName = "harga_awal")
internal data class HargaAwalEntitas(
    @PrimaryKey @ColumnInfo(name = "bahan_id") val bahanId: String,
    val bawah: Int,
    val atas: Int,
    val sumber: String,
    /** YYYY-MM-DD (DT-3). */
    val tanggal: String,
)

/** Sidik kode aktivasi dan masa berlakunya, tanggal YYYY-MM-DD (BY-10). */
@Entity(tableName = "kode_aktivasi")
internal data class KodeAktivasiEntitas(
    @PrimaryKey val sidik: String,
    @ColumnInfo(name = "berlaku_dari") val berlakuDari: String,
    @ColumnInfo(name = "berlaku_sampai") val berlakuSampai: String,
)

/** Hanya membaca: konten.db tidak pernah diubah aplikasi (PRD 7.1). */
@Dao
internal interface KontenDao {
    @Query("SELECT * FROM masakan ORDER BY rowid")
    suspend fun masakan(): List<MasakanEntitas>

    /** Urutan bahan resep mengikuti urutan baris di lembar kerja. */
    @Query("SELECT * FROM masakan_bahan ORDER BY rowid")
    suspend fun masakanBahan(): List<MasakanBahanEntitas>

    @Query("SELECT * FROM langkah ORDER BY masakan_id, urutan")
    suspend fun langkah(): List<LangkahEntitas>

    @Query("SELECT * FROM bahan ORDER BY rowid")
    suspend fun bahan(): List<BahanEntitas>

    @Query("SELECT * FROM harga_awal ORDER BY rowid")
    suspend fun hargaAwal(): List<HargaAwalEntitas>

    @Query("SELECT * FROM kode_aktivasi ORDER BY berlaku_dari")
    suspend fun kodeAktivasi(): List<KodeAktivasiEntitas>
}

/**
 * Versi skema sama dengan PRAGMA user_version yang ditulis :alatkonten (VERSI_SKEMA_KONTEN).
 * Skema tidak diekspor: konten.db tidak pernah dimigrasikan, melainkan diganti utuh.
 */
@Database(
    entities = [MasakanEntitas::class, LangkahEntitas::class, BahanEntitas::class, MasakanBahanEntitas::class, HargaAwalEntitas::class, KodeAktivasiEntitas::class],
    version = 2,
    exportSchema = false,
)
internal abstract class KontenDb : RoomDatabase() {
    abstract fun dao(): KontenDao
}
