package io.github.chandrasyahputra898.dapur.alatkonten

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.DriverManager

/** Versi skema konten.db, disimpan di PRAGMA user_version untuk Room (tugas 51). */
const val VERSI_SKEMA_KONTEN = 2

/**
 * Tabel konten.db menurut PRD 7.1. Kolom yang selalu terisi diberi NOT NULL supaya cocok dengan
 * entitas Room bertipe tidak-null di tugas 51. kode_aktivasi hanya berisi sidik, bukan kodenya (BY-10).
 */
private val SKEMA_KONTEN = listOf(
    """
    CREATE TABLE masakan (
        id TEXT NOT NULL, nama TEXT NOT NULL, jenis TEXT NOT NULL, waktu_menit INTEGER NOT NULL,
        pedas INTEGER NOT NULL, asal_daerah TEXT NOT NULL, foto TEXT NOT NULL, alergen TEXT NOT NULL,
        sumber_foto TEXT NOT NULL,
        PRIMARY KEY (id)
    )
    """,
    """
    CREATE TABLE langkah (
        masakan_id TEXT NOT NULL, urutan INTEGER NOT NULL, teks TEXT NOT NULL,
        PRIMARY KEY (masakan_id, urutan)
    )
    """,
    """
    CREATE TABLE bahan (
        id TEXT NOT NULL, nama TEXT NOT NULL, kelompok TEXT NOT NULL, satuan_dasar TEXT NOT NULL,
        satuan_pasar TEXT NOT NULL, isi_per_satuan INTEGER NOT NULL, bumbu_dapur INTEGER NOT NULL,
        PRIMARY KEY (id)
    )
    """,
    """
    CREATE TABLE masakan_bahan (
        masakan_id TEXT NOT NULL, bahan_id TEXT NOT NULL, jumlah INTEGER NOT NULL, pengganti TEXT,
        PRIMARY KEY (masakan_id, bahan_id)
    )
    """,
    """
    CREATE TABLE harga_awal (
        bahan_id TEXT NOT NULL, bawah INTEGER NOT NULL, atas INTEGER NOT NULL, sumber TEXT NOT NULL,
        tanggal TEXT NOT NULL,
        PRIMARY KEY (bahan_id)
    )
    """,
    """
    CREATE TABLE kode_aktivasi (
        sidik TEXT NOT NULL, berlaku_dari TEXT NOT NULL, berlaku_sampai TEXT NOT NULL,
        PRIMARY KEY (sidik)
    )
    """,
)

/**
 * Menulis [isi] ke [tujuan] sebagai konten.db baru. Berkas lama di [tujuan] diganti utuh, dan
 * baru diganti setelah berkas baru selesai ditulis, supaya tidak pernah ada konten.db setengah jadi.
 */
fun tulisKontenDb(isi: IsiKontenDb, tujuan: Path) {
    val folder = tujuan.toAbsolutePath().parent
    Files.createDirectories(folder)
    val sementara = Files.createTempFile(folder, "konten", ".db.sementara")
    try {
        DriverManager.getConnection("jdbc:sqlite:$sementara").use { db ->
            db.autoCommit = false
            db.createStatement().use { perintah ->
                SKEMA_KONTEN.forEach { perintah.executeUpdate(it.trimIndent()) }
                perintah.executeUpdate("PRAGMA user_version = $VERSI_SKEMA_KONTEN")
            }
            db.masukkan("masakan", isi.masakan) {
                listOf(it.id, it.nama, it.jenis, it.waktuMenit, it.pedas, it.asalDaerah, it.foto, it.alergen, it.sumberFoto)
            }
            db.masukkan("langkah", isi.langkah) { listOf(it.masakanId, it.urutan, it.teks) }
            db.masukkan("bahan", isi.bahan) {
                listOf(it.id, it.nama, it.kelompok, it.satuanDasar, it.satuanPasar, it.isiPerSatuan, if (it.bumbuDapur) 1 else 0)
            }
            db.masukkan("masakan_bahan", isi.masakanBahan) { listOf(it.masakanId, it.bahanId, it.jumlah, it.pengganti) }
            db.masukkan("harga_awal", isi.hargaAwal) { listOf(it.bahanId, it.bawah, it.atas, it.sumber, it.tanggal.toString()) }
            db.masukkan("kode_aktivasi", isi.kodeAktivasi) { listOf(it.sidik, it.berlakuDari.toString(), it.berlakuSampai.toString()) }
            db.commit()
        }
        Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING)
    } finally {
        Files.deleteIfExists(sementara)
    }
}

private fun <T> Connection.masukkan(tabel: String, baris: List<T>, nilai: (T) -> List<Any?>) {
    if (baris.isEmpty()) return
    val tanda = nilai(baris.first()).joinToString(", ") { "?" }
    prepareStatement("INSERT INTO $tabel VALUES ($tanda)").use { perintah ->
        for (b in baris) {
            nilai(b).forEachIndexed { i, v -> perintah.setObject(i + 1, v) }
            perintah.addBatch()
        }
        perintah.executeBatch()
    }
}
