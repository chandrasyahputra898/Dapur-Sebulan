package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.inti.SidikKode

import java.time.LocalDate

// Isi tabel konten.db (PRD 7.1), satu kelas untuk satu baris tabel.

data class MasakanDb(
    val id: String,
    val nama: String,
    val jenis: String,
    val waktuMenit: Int,
    val pedas: Int,
    val asalDaerah: String,
    val foto: String,
    /** Dipisah koma, misalnya "telur, kacang". Kosong kalau tidak ada. */
    val alergen: String,
    /** Pembuat, lisensi, dan asal foto yang bukan milik sendiri, misalnya "Budi, CC BY-SA 4.0, Wikimedia Commons". Kosong untuk foto sendiri. */
    val sumberFoto: String = "",
)

data class LangkahDb(val masakanId: String, val urutan: Int, val teks: String)

data class BahanDb(
    val id: String,
    val nama: String,
    val kelompok: String,
    val satuanDasar: String,
    val satuanPasar: String,
    val isiPerSatuan: Int,
    val bumbuDapur: Boolean,
)

data class MasakanBahanDb(val masakanId: String, val bahanId: String, val jumlah: Int, val pengganti: String?)

data class HargaAwalDb(val bahanId: String, val bawah: Int, val atas: Int, val sumber: String, val tanggal: LocalDate)

data class IsiKontenDb(
    val masakan: List<MasakanDb>,
    val langkah: List<LangkahDb>,
    val bahan: List<BahanDb>,
    val masakanBahan: List<MasakanBahanDb>,
    val hargaAwal: List<HargaAwalDb>,
    /** Sidik kode aktivasi dan masa berlakunya (BY-10); diisi alat pembuat kode di tugas 93. */
    val kodeAktivasi: List<SidikKode> = emptyList(),
)

/** Letak satu baris di lembar kerja, untuk pesan pemeriksaan. */
data class Letak(val tab: String, val baris: Int)

/** Hasil membaca lembar kerja: isi konten.db ditambah keterangan yang hanya dipakai pemeriksaan. */
data class KontenLembar(
    val isi: IsiKontenDb,
    /** Alergen setiap bahan dari kolom alergen di tab bahan (T-KN-7). Tidak masuk konten.db. */
    val alergenBahan: Map<String, Set<String>>,
    val letakMasakan: Map<String, Letak>,
    val letakBahan: Map<String, Letak>,
    val letakMasakanBahan: Map<Pair<String, String>, Letak>,
    val letakHarga: Map<String, Letak>,
)
