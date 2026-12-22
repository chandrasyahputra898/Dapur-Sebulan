package io.github.chandrasyahputra898.dapur.alatkonten

import io.github.chandrasyahputra898.dapur.inti.SidikKode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

class PeriksaKontenTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** lembarSah hanya punya dua lauk, jadi batas T-KN-8 diturunkan kecuali di tes T-KN-8. */
    private val longgar = AturanPeriksa(minimalLaukCukup = 2)

    private fun folderFoto(vararg berkas: Pair<String, ByteArray>): Path {
        val f = folder.newFolder().toPath()
        val semua = mapOf(
            "L1.webp" to webpVp8x(800, 600),
            "L3.webp" to webpVp8x(800, 600),
            "S1.webp" to webpVp8x(800, 600),
        ) + berkas
        semua.forEach { (nama, isi) -> Files.write(f.resolve(nama), isi) }
        return f
    }

    private fun periksa(
        lembar: LembarKerja = lembarSah(),
        foto: Path = folderFoto(),
        idRilis: String? = null,
        tanggalRilis: LocalDate? = null,
        aturan: AturanPeriksa = longgar,
    ): List<String> {
        val konten = (susunKonten(lembar) as? HasilSusun.Berhasil)?.konten ?: error("Lembar contoh ditolak: ${susunKonten(lembar)}")
        return periksaKonten(konten, foto, idRilis, tanggalRilis, aturan).map { it.toString() }
    }

    @Test
    fun `konten yang sah lulus semua pemeriksaan`() {
        assertEquals(emptyList<String>(), periksa())
    }

    @Test
    fun `T-KN-2 setiap masakan punya foto, bahan, dan dua langkah`() {
        val lembar = lembarSah()
            .ganti(
                "masakan",
                tab(
                    JUDUL_MASAKAN,
                    "L1|Tongkol balado|lauk|30|2|Sumatera Barat||",
                    "L3|Telur bumbu merah|lauk|25|2|Jawa Timur|L3x.webp|telur",
                    BARIS_MASAKAN[2],
                ),
            )
            .ganti("masakan_bahan", tab(JUDUL_MASAKAN_BAHAN, *BARIS_MASAKAN_BAHAN.dropLast(1).toTypedArray()))
            .ganti("langkah", tab(JUDUL_LANGKAH, *BARIS_LANGKAH.dropLast(1).toTypedArray()))
        assertEquals(
            listOf(
                "masakan baris 2: [T-KN-2] foto kosong",
                "masakan baris 3: [T-KN-2] foto L3x.webp tidak ada di folder foto",
                "masakan baris 4: [T-KN-2] S1 tidak punya bahan",
                "masakan baris 4: [T-KN-2] S1 hanya punya 1 langkah, minimal 2",
            ),
            periksa(lembar),
        )
    }

    @Test
    fun `T-KN-2 nama foto harus nama berkas di folder foto, tanpa folder lain`() {
        // Foto sah di luar folder foto tidak boleh terhitung: aplikasi hanya membawa isi folder foto.
        val foto = folderFoto()
        Files.write(foto.parent.resolve("L1.webp"), webpVp8x(800, 600))
        val lembar = lembarSah().ganti(
            "masakan",
            tab(
                JUDUL_MASAKAN,
                "L1|Tongkol balado|lauk|30|2|Sumatera Barat|../L1.webp|",
                "L3|Telur bumbu merah|lauk|25|2|Jawa Timur|L3\u0000.webp|telur",
                BARIS_MASAKAN[2],
            ),
        )
        assertEquals(
            listOf(
                "masakan baris 2: [T-KN-2] foto \"../L1.webp\" harus nama berkas saja, tanpa folder",
                "masakan baris 3: [T-KN-2] foto \"L3\u0000.webp\" harus nama berkas saja, tanpa folder",
            ),
            periksa(lembar, foto),
        )
    }

    @Test
    fun `T-KN-6 foto terlalu besar, terlalu lebar, atau bukan WebP`() {
        val foto = folderFoto(
            "L1.webp" to webpVp8x(800, 600, ukuranByte = 90 * 1024),
            "L3.webp" to webpVp8x(1200, 900),
            "S1.webp" to "bukan gambar".toByteArray(),
        )
        assertEquals(
            listOf(
                "masakan baris 2: [T-KN-6] foto L1.webp 90 KB, maksimal 80 KB",
                "masakan baris 3: [T-KN-6] foto L3.webp 1200 x 900 piksel, sisi terpanjang maksimal 800",
                "masakan baris 4: [T-KN-6] foto S1.webp bukan berkas WebP",
            ),
            periksa(foto = foto),
        )
    }

    @Test
    fun `T-KN-6 foto tepat 80 KB dan 800 piksel masih boleh`() {
        val foto = folderFoto("L1.webp" to webpVp8x(800, 800, ukuranByte = 80 * 1024))
        assertEquals(emptyList<String>(), periksa(foto = foto))
    }

    @Test
    fun `T-KN-3 sampai T-KN-5 harga dan jumlah`() {
        val lembar = lembarSah()
            .ganti("bahan", tab(JUDUL_BAHAN, *BARIS_BAHAN.dropLast(1).toTypedArray(), "garam|Garam|Bumbu dapur|gram|bungkus|0|TRUE|"))
            .ganti(
                "masakan_bahan",
                tab(JUDUL_MASAKAN_BAHAN, BARIS_MASAKAN_BAHAN[0], "L1|garam|0|", BARIS_MASAKAN_BAHAN[2], BARIS_MASAKAN_BAHAN[3]),
            )
            .ganti("harga_awal", tab(JUDUL_HARGA_AWAL, "kangkung|3500|3000|Survei pasar|2026-12-20"))
            .ganti("harga_kg", tab(JUDUL_HARGA_KG, "tongkol|0|0||SISP Kemendag|46363"))
        assertEquals(
            listOf(
                "bahan baris 3: [T-KN-3] telur bukan bumbu dapur tetapi tidak punya harga",
                "bahan baris 5: [T-KN-5] isi_per_satuan harus lebih dari nol, tertulis 0",
                "masakan_bahan baris 3: [T-KN-5] jumlah harus lebih dari nol, tertulis 0",
                "harga_awal baris 2: [T-KN-4] harga bawah 3500 lebih besar dari atas 3000",
                "harga_kg baris 2: [T-KN-4] harga harus lebih dari nol, tertulis bawah 0 dan atas 0",
                "masakan: [T-KN-8] belum bisa dihitung karena ada pelanggaran T-KN-3 sampai T-KN-5",
            ),
            periksa(lembar),
        )
    }

    @Test
    fun `T-KN-7 masakan wajib menulis alergen bahannya`() {
        val lembar = lembarSah()
            .ganti(
                "masakan",
                tab(JUDUL_MASAKAN, BARIS_MASAKAN[0], "L3|Telur bumbu merah|lauk|25|2|Jawa Timur|L3.webp|", BARIS_MASAKAN[2]),
            )
            .ganti(
                "bahan",
                tab(JUDUL_BAHAN, BARIS_BAHAN[0], BARIS_BAHAN[1], "kangkung|Kangkung|Sayur|gram|ikat|200|FALSE|udang", BARIS_BAHAN[3]),
            )
        assertEquals(
            listOf(
                "masakan baris 3: [T-KN-7] memuat telur (bahan telur) tetapi kolom alergen tidak menulisnya",
                "masakan baris 4: [T-KN-7] memuat udang (bahan kangkung) tetapi kolom alergen tidak menulisnya",
            ),
            periksa(lembar),
        )
    }

    @Test
    fun `T-KN-8 minimal 10 lauk yang cukup dengan Rp30000 untuk 4 orang`() {
        // Tongkol balado dengan tumis kangkung 28.000, telur bumbu merah 14.000: hanya dua lauk.
        assertEquals(
            listOf("masakan: [T-KN-8] hanya 2 lauk yang cukup dengan Rp30.000 untuk 4 orang (L1, L3), minimal 10"),
            periksa(aturan = AturanPeriksa()),
        )
        assertEquals(
            listOf("masakan: [T-KN-8] hanya 1 lauk yang cukup dengan Rp20.000 untuk 4 orang (L3), minimal 2"),
            periksa(aturan = longgar.copy(uangLaukCukup = 20_000)),
        )
    }

    @Test
    fun `T-KN-10 harga lebih dari 30 hari sebelum rilis hanya diperiksa saat rilis`() {
        assertEquals(emptyList<String>(), periksa(tanggalRilis = null))
        // Tongkol bertanggal 7 Desember 2026: tepat 30 hari sebelum 6 Januari 2027 masih boleh.
        assertEquals(emptyList<String>(), periksa(tanggalRilis = LocalDate.of(2027, 1, 6)))
        assertEquals(
            listOf("harga_kg baris 2: [T-KN-10] harga tongkol bertanggal 2026-12-07, lebih dari 30 hari sebelum rilis 2027-01-08"),
            periksa(tanggalRilis = LocalDate.of(2027, 1, 8)),
        )
    }

    @Test
    fun `T-KN-1 id rilis sebelumnya yang hilang disebut barisnya`() {
        val idRilis = "# rilis 1.0\nmasakan L1\nmasakan L2\nbahan tongkol\nbahan bawang\nsalah satu dua\n\n"
        assertEquals(
            listOf(
                "id rilis baris 3: [T-KN-1] masakan L2 ada di rilis sebelumnya tetapi hilang",
                "id rilis baris 5: [T-KN-1] bahan bawang ada di rilis sebelumnya tetapi hilang",
                "id rilis baris 6: [T-KN-1] baris harus berbentuk \"masakan <id>\", \"bahan <id>\", atau \"kode <sidik> <berlaku sampai>\"",
            ),
            periksa(idRilis = idRilis),
        )
    }

    @Test
    fun `T-KN-1 catatan id rilis memuat semua masakan dan bahan`() {
        val konten = (susunKonten(lembarSah()) as HasilSusun.Berhasil).konten
        val catatan = tulisIdRilis(konten.isi)
        assertEquals(
            "masakan L1\nmasakan L3\nmasakan S1\nbahan tongkol\nbahan telur\nbahan kangkung\nbahan garam\n",
            catatan,
        )
        assertEquals(emptyList<String>(), periksa(idRilis = catatan))
    }

    private val sidikA = "a".repeat(64)
    private val sidikB = "b".repeat(64)
    private val sidikC = "c".repeat(64)

    private fun denganKode(vararg sidik: String): KontenLembar {
        val konten = (susunKonten(lembarSah()) as HasilSusun.Berhasil).konten
        val kode = sidik.map { SidikKode(it, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 2, 28)) }
        return konten.copy(isi = konten.isi.copy(kodeAktivasi = kode))
    }

    @Test
    fun `BY-10 catatan id rilis memuat sidik kode dan masa berlakunya`() {
        val catatan = tulisIdRilis(denganKode(sidikA).isi)
        assertEquals(true, catatan.endsWith("bahan garam\nkode $sidikA 2027-02-28\n"))
    }

    @Test
    fun `BY-10 kode yang pernah dibagikan tidak boleh hilang selama masanya belum lewat`() {
        val idRilis = "masakan L1\nkode $sidikA 2027-02-28\nkode $sidikB 2027-01-14\nkode $sidikC 2027-02-28\nkode $sidikA kemarin\n"
        val temuan = periksaKonten(denganKode(sidikC), folderFoto(), idRilis, aturan = longgar, hariIni = LocalDate.of(2027, 1, 15))
            .map { it.toString() }
        assertEquals(
            listOf(
                "id rilis baris 2: [T-KN-1] kode bersidik aaaaaaaa… berlaku sampai 2027-02-28 ada di rilis sebelumnya tetapi hilang",
                "id rilis baris 5: [T-KN-1] baris harus berbentuk \"masakan <id>\", \"bahan <id>\", atau \"kode <sidik> <berlaku sampai>\"",
            ),
            temuan,
        )
    }
}
