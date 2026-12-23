package io.github.chandrasyahputra898.dapur.alatkonten

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SusunKontenTest {
    private fun kesalahan(lembar: LembarKerja): List<String> =
        when (val hasil = susunKonten(lembar)) {
            is HasilSusun.Gagal -> hasil.kesalahan.map { it.toString() }
            is HasilSusun.Berhasil -> error("Lembar seharusnya ditolak, tetapi diterima: ${hasil.konten.isi}")
        }

    private fun isi(lembar: LembarKerja): IsiKontenDb =
        when (val hasil = susunKonten(lembar)) {
            is HasilSusun.Berhasil -> hasil.konten.isi
            is HasilSusun.Gagal -> error("Lembar seharusnya diterima, tetapi ditolak: ${hasil.kesalahan}")
        }

    @Test
    fun `lembar kerja yang sah menjadi isi semua tabel konten db`() {
        val diharapkan = IsiKontenDb(
            masakan = listOf(
                MasakanDb("L1", "Tongkol balado", "lauk", 30, 2, "Sumatera Barat", "L1.webp", ""),
                MasakanDb("L3", "Telur bumbu merah", "lauk", 25, 2, "Jawa Timur", "L3.webp", "telur"),
                MasakanDb("S1", "Tumis kangkung", "sayur", 15, 1, "DKI Jakarta", "S1.webp", ""),
            ),
            langkah = listOf(
                LangkahDb("L1", 1, "Goreng tongkol."),
                LangkahDb("L1", 2, "Masak dengan sambal."),
                LangkahDb("L3", 1, "Rebus telur."),
                LangkahDb("L3", 2, "Masak dengan bumbu merah."),
                LangkahDb("S1", 1, "Tumis kangkung."),
                LangkahDb("S1", 2, "Beri garam."),
            ),
            bahan = listOf(
                BahanDb("tongkol", "Tongkol", "Lauk", "gram", "1/4 kg", 250, false),
                BahanDb("telur", "Telur", "Lauk", "butir", "1/4 kg", 4, false),
                BahanDb("kangkung", "Kangkung", "Sayur", "gram", "ikat", 200, false),
                BahanDb("garam", "Garam", "Bumbu dapur", "gram", "bungkus", 250, true),
            ),
            masakanBahan = listOf(
                MasakanBahanDb("L1", "tongkol", 500, "ikan kembung"),
                MasakanBahanDb("L1", "garam", 5, null),
                MasakanBahanDb("L3", "telur", 4, null),
                MasakanBahanDb("S1", "kangkung", 400, "bayam"),
            ),
            hargaAwal = listOf(
                HargaAwalDb("kangkung", 2_500, 3_000, "Survei pasar", LocalDate.of(2026, 12, 20)),
                HargaAwalDb("tongkol", 8_900, 11_000, "SISP Kemendag", LocalDate.of(2026, 12, 7)),
                HargaAwalDb("telur", 6_100, 8_000, "Info Pangan Jakarta, PIHPS BI, SISP Kemendag", LocalDate.of(2026, 12, 19)),
            ),
        )
        assertEquals(diharapkan, isi(lembarSah()))
    }

    @Test
    fun `T-KN-9 harga per kg di lembar kerja dihitung menjadi harga per satuan pasar`() {
        val tongkol = isi(lembarSah()).hargaAwal.single { it.bahanId == "tongkol" }
        assertEquals(8_900 to 11_000, tongkol.bawah to tongkol.atas)
    }

    @Test
    fun `sumber_foto boleh kosong, dan dibaca kalau diisi`() {
        assertEquals(listOf("", "", ""), isi(lembarSah()).masakan.map { it.sumberFoto })
        val dengan = lembarSah().ganti(
            "masakan",
            tab(
                JUDUL_MASAKAN,
                "${BARIS_MASAKAN[0]}| Budi, CC BY-SA 4.0, Wikimedia Commons ",
                "${BARIS_MASAKAN[1]}|",
                "${BARIS_MASAKAN[2]}|Sinta, CC0, Wikimedia Commons",
            ),
        )
        assertEquals(
            listOf("Budi, CC BY-SA 4.0, Wikimedia Commons", "", "Sinta, CC0, Wikimedia Commons"),
            isi(dengan).masakan.map { it.sumberFoto },
        )
    }

    @Test
    fun `kolom sumber_foto yang hilang atau salah ketik ditolak supaya keterangan foto tidak lenyap`() {
        val lembar = lembarSah().ganti("masakan", tab(JUDUL_MASAKAN.replace("sumber_foto", "sumber foto"), *BARIS_MASAKAN))
        assertEquals(listOf("masakan: kolom sumber_foto tidak ada"), kesalahan(lembar))
    }

    @Test
    fun `sumber_foto dengan lisensi NC atau ND ditolak walau ditulis dengan spasi`() {
        for (lisensi in listOf("CC BY NC 4.0", "CC BY SA NC 4.0", "cc by-sa nc 4.0", "CC BY ND 2.0", "CC BY-NC-SA 4.0")) {
            val lembar = lembarSah().ganti("masakan", tab(JUDUL_MASAKAN, "${BARIS_MASAKAN[0]}|Budi, $lisensi, Flickr", BARIS_MASAKAN[1], BARIS_MASAKAN[2]))
            assertEquals(lisensi, 1, kesalahan(lembar).size)
        }
    }

    @Test
    fun `sumber_foto harus menyebut lisensi yang boleh dijual dan tidak terlalu panjang`() {
        val lembar = lembarSah().ganti(
            "masakan",
            tab(
                JUDUL_MASAKAN,
                "${BARIS_MASAKAN[0]}|Budi, Wikimedia Commons",
                "${BARIS_MASAKAN[1]}|Budi, CC BY-NC 4.0, Wikimedia Commons",
                "${BARIS_MASAKAN[2]}|Sinta, CC0, ${"x".repeat(150)}",
            ),
        )
        val lisensi = "sumber_foto harus menyebut lisensi yang boleh dipakai untuk dijual (CC0, CC BY, CC BY-SA, atau domain publik)"
        assertEquals(
            listOf(
                "masakan baris 2: $lisensi, tertulis \"Budi, Wikimedia Commons\"",
                "masakan baris 3: $lisensi, tertulis \"Budi, CC BY-NC 4.0, Wikimedia Commons\"",
                "masakan baris 4: sumber_foto paling panjang 150 huruf",
            ),
            kesalahan(lembar),
        )
    }

    @Test
    fun `tab harga_kg boleh tidak ada`() {
        val lembar = lembarSah().tanpa("harga_kg")
        assertEquals(listOf("kangkung"), isi(lembar).hargaAwal.map { it.bahanId })
    }

    @Test
    fun `tab dan kolom yang hilang disebut tanpa memeriksa baris`() {
        val bahanTanpaIsi = tab(
            "id|nama|kelompok|satuan_dasar|satuan_pasar|bumbu_dapur|alergen",
            "tongkol|Tongkol|Lauk|gram|1/4 kg|FALSE|",
        )
        val lembar = lembarSah().tanpa("langkah").ganti("bahan", bahanTanpaIsi)
        assertEquals(listOf("langkah: tab tidak ada", "bahan: kolom isi_per_satuan tidak ada"), kesalahan(lembar))
    }

    @Test
    fun `isi sel yang salah menyebut tab, baris, dan isinya`() {
        val lembar = lembarSah()
            .ganti(
                "masakan",
                tab(
                    JUDUL_MASAKAN,
                    "L1|Tongkol balado|Lauk pauk|30|4|Sumatera Barat|L1.webp|",
                    "L3|Telur bumbu merah|lauk|25|2|Jawa Timur|L3.webp|telur, gluten",
                    // Sel teks "1.000" berarti seribu, bukan satu: angka di sel teks harus tanpa titik.
                    "S1|Tumis kangkung|sayur|1.000|1|DKI Jakarta|S1.webp|",
                ),
            )
            .ganti("langkah", tab(JUDUL_LANGKAH, "L1|1|", *BARIS_LANGKAH.drop(1).toTypedArray()))
            .ganti(
                "bahan",
                tab(JUDUL_BAHAN, BARIS_BAHAN[0], BARIS_BAHAN[1], "kangkung|Kangkung|Sayur|kg|ikat|200|ya", BARIS_BAHAN[3]),
            )
            .ganti(
                "masakan_bahan",
                tab(JUDUL_MASAKAN_BAHAN, BARIS_MASAKAN_BAHAN[0], "L1|garam|2,5|", BARIS_MASAKAN_BAHAN[2], BARIS_MASAKAN_BAHAN[3]),
            )
            .ganti("harga_awal", tab(JUDUL_HARGA_AWAL, "kangkung|2500|3000|Survei pasar|20/12/2026"))
        assertEquals(
            listOf(
                "masakan baris 2: jenis harus lauk, sayur, atau pelengkap, tertulis \"Lauk pauk\"",
                "masakan baris 2: pedas harus 0 sampai 3, tertulis \"4\"",
                "masakan baris 3: alergen hanya boleh telur, kacang, udang, atau susu, tertulis \"gluten\"",
                "masakan baris 4: waktu_menit harus bilangan bulat, tertulis \"1.000\"",
                "langkah baris 2: teks kosong",
                "bahan baris 4: satuan_dasar harus gram, ml, atau butir, tertulis \"kg\"",
                "bahan baris 4: bumbu_dapur harus TRUE atau FALSE, tertulis \"ya\"",
                "masakan_bahan baris 3: jumlah harus bilangan bulat, tertulis \"2,5\"",
                "harga_awal baris 2: tanggal harus YYYY-MM-DD, tertulis \"20/12/2026\"",
            ),
            kesalahan(lembar),
        )
    }

    @Test
    fun `nama masakan atau bahan yang sama ditolak supaya ibu bisa membedakannya`() {
        // Huruf besar kecil dan spasi di ujung tidak membuat nama berbeda.
        val lembar = lembarSah()
            .ganti("masakan", tab(JUDUL_MASAKAN, *BARIS_MASAKAN, "L9| tongkol Balado |lauk|30|2|Jawa Barat|L9.webp|"))
            .ganti("bahan", tab(JUDUL_BAHAN, *BARIS_BAHAN, "garam_halus|GARAM|Bumbu dapur|gram|bungkus|250|TRUE|"))
        assertEquals(
            listOf(
                "masakan baris 5: nama \"tongkol Balado\" sudah dipakai di baris 2",
                "bahan baris 6: nama \"GARAM\" sudah dipakai di baris 5",
            ),
            kesalahan(lembar),
        )
    }

    @Test
    fun `DT-1 id ganda dan rujukan yang tidak ada ditolak`() {
        val lembar = lembarSah()
            .ganti("masakan", tab(JUDUL_MASAKAN, *BARIS_MASAKAN, "L1|Tongkol lagi|lauk|30|2|Jawa Barat|L1b.webp|"))
            .ganti("langkah", tab(JUDUL_LANGKAH, *BARIS_LANGKAH, "L1|1|Ulang.", "L9|1|Tidak ada."))
            .ganti(
                "masakan_bahan",
                tab(JUDUL_MASAKAN_BAHAN, "L1|tongkoll|500|", *BARIS_MASAKAN_BAHAN.drop(1).toTypedArray(), "L1|garam|7|"),
            )
            .ganti(
                "harga_kg",
                tab(
                    JUDUL_HARGA_KG,
                    BARIS_HARGA_KG[0],
                    "telur|27149|29000||SISP Kemendag|2026-12-19",
                    "kangkung|10000|12000||Survei pasar|2026-12-20",
                ),
            )
        assertEquals(
            listOf(
                "masakan baris 5: id \"L1\" sudah dipakai di baris 2",
                "langkah baris 8: urutan 1 untuk L1 sudah dipakai di baris 2",
                "langkah baris 9: masakan_id \"L9\" tidak ada di tab masakan",
                "masakan_bahan baris 2: bahan_id \"tongkoll\" tidak ada di tab bahan",
                "masakan_bahan baris 6: bahan garam untuk L1 sudah ada di baris 3",
                "harga_kg baris 3: gram_per_satuan wajib diisi karena satuan dasar telur bukan gram",
                "harga_kg baris 4: harga kangkung sudah ada di harga_awal baris 2",
            ),
            kesalahan(lembar),
        )
    }

    @Test
    fun `T-KN-7 alergen bahan dan letak baris ikut dibaca untuk pemeriksaan`() {
        val konten = (susunKonten(lembarSah()) as HasilSusun.Berhasil).konten
        assertEquals(
            mapOf("tongkol" to emptySet(), "telur" to setOf("telur"), "kangkung" to emptySet(), "garam" to emptySet<String>()),
            konten.alergenBahan,
        )
        assertEquals(Letak("masakan", 4), konten.letakMasakan["S1"])
        assertEquals(Letak("bahan", 5), konten.letakBahan["garam"])
        assertEquals(Letak("masakan_bahan", 3), konten.letakMasakanBahan["L1" to "garam"])
        assertEquals(Letak("harga_awal", 2), konten.letakHarga["kangkung"])
        assertEquals(Letak("harga_kg", 3), konten.letakHarga["telur"])
    }

    @Test
    fun `alergen bahan yang tidak dikenal dan kolom alergen yang hilang ditolak`() {
        val salahIsi = lembarSah().ganti(
            "bahan",
            tab(JUDUL_BAHAN, BARIS_BAHAN[0], BARIS_BAHAN[1], "kangkung|Kangkung|Sayur|gram|ikat|200|FALSE|gluten", BARIS_BAHAN[3]),
        )
        assertEquals(
            listOf("bahan baris 4: alergen hanya boleh telur, kacang, udang, atau susu, tertulis \"gluten\""),
            kesalahan(salahIsi),
        )
        val tanpaKolom = lembarSah().ganti(
            "bahan",
            tab("id|nama|kelompok|satuan_dasar|satuan_pasar|isi_per_satuan|bumbu_dapur", "tongkol|Tongkol|Lauk|gram|1/4 kg|250|FALSE"),
        )
        assertEquals(listOf("bahan: kolom alergen tidak ada"), kesalahan(tanpaKolom))
    }
}
