package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanResep
import io.github.chandrasyahputra898.dapur.inti.Harga
import io.github.chandrasyahputra898.dapur.inti.JenisMasakan
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.SatuanDasar
import io.github.chandrasyahputra898.dapur.inti.laukYangCukup
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** konten.db bawaan dari konten/data-uji.xlsx (lampiran 15 ditambah delapan lauk contoh), dibaca lewat Room sungguhan. */
@RunWith(RobolectricTestRunner::class)
class SumberKontenTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun muat(versiPasang: Long): KontenBawaan = SumberKonten.buka(context, versiPasang).use { runBlocking { it.muat() } }

    @Test
    fun `setiap masakan punya foto yang ikut di aset APK`() {
        val konten = muat(1)
        assertEquals(konten.konten.masakan.map { it.id }.toSet(), konten.foto.keys)
        konten.foto.values.forEach { nama ->
            val kepala = context.assets.open("$FOLDER_FOTO/$nama").use { it.readNBytes(12) }
            assertEquals("foto $nama harus WebP", "WEBP", String(kepala, 8, 4, Charsets.US_ASCII))
        }
    }

    @Test
    fun `PRD 7_1 semua masakan data uji dibaca menjadi Konten`() {
        val konten = muat(1).konten
        val lauk = listOf("L1", "L2", "L3", "L4", "L001", "L006", "L007", "L009", "L010", "L011", "L012", "L045")
        assertEquals(16, konten.masakan.size)
        assertEquals(
            (lauk.map { it to JenisMasakan.LAUK } + listOf("S1", "S2", "S3").map { it to JenisMasakan.SAYUR } + ("P1" to JenisMasakan.PELENGKAP)).toSet(),
            konten.masakan.map { it.id.nilai to it.jenis }.toSet(),
        )
        assertEquals(
            Masakan(
                MasakanId("L3"),
                "Telur bumbu merah",
                JenisMasakan.LAUK,
                listOf(BahanResep(BahanId("telur"), 4), BahanResep(BahanId("cabai_merah"), 100), BahanResep(BahanId("bawang_merah"), 30), BahanResep(BahanId("minyak"), 30)),
            ),
            konten.masakan.single { it.id == MasakanId("L3") },
        )
        assertEquals(24, konten.bahan.size)
        assertEquals(
            listOf("bawang_merah", "bawang_putih", "daun_salam", "garam", "gula", "gula_merah", "kecap", "ketumbar", "lengkuas", "merica", "minyak"),
            konten.bahan.filter { it.bumbuDapur }.map { it.id.nilai }.sorted(),
        )
        assertEquals(250, konten.bahan.single { it.id == BahanId("tongkol") }.isiPerSatuan)
    }

    @Test
    fun `PRD 7_1 semua harga awal data uji dibaca menjadi DaftarHarga`() {
        val harga = muat(1).harga.harga
        assertEquals(
            mapOf(
                "tongkol" to Harga(9_000, 11_000), "ayam" to Harga(9_500, 11_000), "telur" to Harga(2_000, 2_500),
                "tempe" to Harga(5_000, 6_000), "tahu" to Harga(4_000, 5_000), "kangkung" to Harga(2_500, 3_000),
                "bayam" to Harga(2_500, 3_500), "wortel" to Harga(3_500, 4_500), "cabai_merah" to Harga(4_000, 6_000),
                "daun_bawang" to Harga(2_000, 2_500), "asam_jawa" to Harga(2_500, 3_000), "cabai_hijau" to Harga(4_000, 5_000),
                // Dari harga per kg (KN-5): 18.875 dan 20.443 per kg, 1/4 kg.
                "tomat" to Harga(4_200, 5_700),
            ),
            harga.mapKeys { it.key.nilai },
        )
    }

    @Test
    fun `T-KN-8 konten yang dibaca lewat Room memberi 10 lauk yang cukup dengan Rp30000 untuk 4 orang`() {
        val isi = muat(1)
        assertEquals(10, laukYangCukup(30_000, 4, isi.konten, isi.harga).size)
    }

    @Test
    fun `PRD 7_1 konten diganti utuh saat aplikasi diperbarui`() {
        muat(1)
        // Salinan lama dirusak; pemasangan baru harus menyalin ulang dari aset, bukan memakainya.
        val lama = context.getDatabasePath(berkasKonten(1))
        SQLiteDatabase.openDatabase(lama.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.execSQL("DELETE FROM masakan") }

        assertEquals(16, muat(2).konten.masakan.size)
        assertFalse("salinan pemasangan lama harus dihapus", lama.exists())
    }


    @Test
    fun `PRD 7_1 setiap masakan punya waktu masak dan tingkat pedas 0 sampai 3`() {
        val konten = muat(1)
        assertEquals(konten.konten.masakan.map { it.id }.toSet(), konten.info.keys)
        konten.info.forEach { (id, info) ->
            assertTrue("waktu $id", info.waktuMenit > 0)
            assertTrue("pedas $id", info.pedas in 0..3)
        }
    }

    @Test
    fun `PRD 7_1 isi resep dibaca - langkah urut, asal daerah, pengganti, alergen, dan satuan dasar`() {
        val konten = muat(1)
        assertEquals(konten.konten.masakan.map { it.id }.toSet(), konten.resep.keys)
        konten.resep.forEach { (id, r) -> assertTrue("langkah $id", r.langkah.size >= 2) }
        val tongkolBalado = konten.resep.getValue(MasakanId("L1"))
        assertEquals(listOf("Potong tongkol, goreng sampai matang, angkat.", "Haluskan cabai, bawang merah, dan bawang putih, lalu tumis sampai harum.", "Masukkan tongkol, aduk rata dengan sambal, masak sebentar."), tongkolBalado.langkah)
        assertEquals(mapOf(BahanId("tongkol") to "ikan kembung"), tongkolBalado.pengganti)
        assertEquals(emptyList<String>(), tongkolBalado.alergen)
        assertEquals(listOf("telur"), konten.resep.getValue(MasakanId("L3")).alergen)
        assertEquals(konten.konten.bahan.map { it.id }.toSet(), konten.satuanDasar.keys)
        assertEquals(SatuanDasar.GRAM, konten.satuanDasar[BahanId("tongkol")])
        assertEquals(SatuanDasar.BUTIR, konten.satuanDasar[BahanId("telur")])
    }

    @Test
    fun `sumber foto orang lain dibaca, kosong untuk foto atau gambar sendiri`() {
        val konten = muat(1)
        assertEquals("Gunawan Kartapranata, CC BY-SA 4.0, Wikimedia Commons", konten.resep.getValue(MasakanId("L4")).sumberFoto)
        assertEquals("", konten.resep.getValue(MasakanId("L3")).sumberFoto)
    }

    @Test
    fun `BY-10 tabel kode_aktivasi ada di konten db dan bisa dibaca`() {
        val daftar = SumberKonten.buka(context, 1L).use { runBlocking { it.kodeAktivasi() } }
        // konten/sidik-kode.csv dari :alatkode (tugas 93): kode 36 bulan, masing-masing berlaku dua bulan.
        assertTrue(daftar.size >= 36)
        daftar.forEach { assertTrue(it.berlakuSampai > it.berlakuDari.plusMonths(1)) }
    }
}
