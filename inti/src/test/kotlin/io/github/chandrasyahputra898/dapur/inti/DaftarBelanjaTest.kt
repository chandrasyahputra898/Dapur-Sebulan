package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TONGKOL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Isi dan teks Daftar Belanja, PRD 5.5. */
class DaftarBelanjaTest {

    private fun susun(
        masakan: List<MasakanId>,
        anggota: Int = LampiranUji.ANGGOTA,
        diRumah: Set<BahanId> = emptySet(),
    ): DaftarBelanja = susunDaftarBelanja(masakan, anggota, LampiranUji.konten, LampiranUji.harga, diRumah)

    private fun DaftarBelanja.baris(): List<String> = barang.map { "${it.nama} ${it.takaran}" }

    @Test
    fun `T-DB-1 L1 dan S1 untuk 4 orang tanpa centang menghasilkan teks kirim persis`() {
        val daftar = susun(listOf(L1, S1))

        assertEquals(
            """
            Belanja hari ini (4 orang)
            Menu: Tongkol balado + Tumis kangkung

            - Kangkung 2 ikat
            - Cabai merah 2 ons
            - Tongkol 1/2 kg

            Cek di rumah: bawang merah, bawang putih, minyak

            Perkiraan: Rp31.000 - Rp40.000
            """.trimIndent(),
            daftar.teksKirim(),
        )
        assertEquals(Biaya(31_000, 40_000), daftar.biaya)
        assertFalse(daftar.semuaSudahAda)
    }

    @Test
    fun `T-DB-2 kangkung di rumah pindah ke baris Sudah ada dan perkiraannya turun`() {
        val daftar = susun(listOf(L1, S1), diRumah = setOf(KANGKUNG))

        assertEquals(listOf("Cabai merah 2 ons", "Tongkol 1/2 kg"), daftar.baris())
        assertEquals(listOf("kangkung"), daftar.sudahAda)
        assertEquals("Rp26.000 - Rp34.000", tampilkanBiaya(daftar.biaya))
        assertEquals(
            """
            Belanja hari ini (4 orang)
            Menu: Tongkol balado + Tumis kangkung

            - Cabai merah 2 ons
            - Tongkol 1/2 kg

            Sudah ada: kangkung
            Cek di rumah: bawang merah, bawang putih, minyak

            Perkiraan: Rp26.000 - Rp34.000
            """.trimIndent(),
            daftar.teksKirim(),
        )
    }

    @Test
    fun `T-DB-3 semua bahan di rumah berarti tidak ada yang dibeli`() {
        val daftar = susun(listOf(L1, S1), diRumah = setOf(TONGKOL, CABAI_MERAH, KANGKUNG))

        assertTrue(daftar.semuaSudahAda)
        assertEquals(emptyList<BarisBelanja>(), daftar.barang)
        assertEquals(Biaya(0, 0), daftar.biaya)
        assertEquals(listOf("kangkung", "cabai merah", "tongkol"), daftar.sudahAda)
        assertEquals(listOf("bawang merah", "bawang putih", "minyak"), daftar.cekDiRumah)
    }

    @Test
    fun `T-DB-5 tongkol 1, 3, 4, dan 5 satuan ditulis dalam kilo`() {
        // Tongkol L1 500 gram per 4 porsi, 250 gram per satuan: 1, 6, 8, dan 10 orang butuh 1, 3, 4, dan 5 satuan.
        val takaran = listOf(1, 6, 8, 10).map { anggota ->
            susun(listOf(L1), anggota = anggota).barang.first { it.bahan == TONGKOL }.takaran
        }

        assertEquals(listOf("1/4 kg", "3/4 kg", "1 kg", "1 1/4 kg"), takaran)
    }

    @Test
    fun `DB-2 takaran satuan pasar`() {
        assertEquals("1/2 kg", tulisTakaran(2, "1/4 kg"))
        assertEquals("1 1/2 kg", tulisTakaran(6, "1/4 kg"))
        assertEquals("1 3/4 kg", tulisTakaran(7, "1/4 kg"))
        assertEquals("2 kg", tulisTakaran(8, "1/4 kg"))
        assertEquals("1 ikat", tulisTakaran(1, "ikat"))
        assertEquals("3 papan", tulisTakaran(3, "papan"))
    }

    @Test
    fun `DB-2 satuan pecahan lain ditulis sebagai jumlahnya, bukan 1 lalu pecahannya`() {
        assertEquals(
            listOf("1/2 ons", "1 ons", "1 1/2 ons", "2 ons"),
            listOf(1, 2, 3, 4).map { tulisTakaran(it, "1/2 ons") },
        )
        assertEquals(
            listOf("1/8 kg", "1/4 kg", "3/8 kg", "1/2 kg", "1 kg", "1 1/8 kg"),
            listOf(1, 2, 3, 4, 8, 9).map { tulisTakaran(it, "1/8 kg") },
        )
    }

    @Test
    fun `DB-1 sayur, bumbu segar, lauk, lalu menurut nama, dan pelengkap ikut di baris menu`() {
        val daftar = susun(listOf(L3, S3, P1))

        assertEquals(listOf("Wortel 1/2 kg", "Cabai merah 1 ons", "Tahu 1 bungkus", "Telur 4 butir"), daftar.baris())
        assertEquals(
            listOf(KelompokBahan.SAYUR, KelompokBahan.BUMBU_SEGAR, KelompokBahan.LAUK, KelompokBahan.LAUK),
            daftar.barang.map { it.kelompok },
        )
        assertEquals(listOf("Telur bumbu merah", "Sop wortel", "Tahu goreng"), daftar.menu)
        assertEquals(listOf("bawang merah", "bawang putih", "garam", "minyak"), daftar.cekDiRumah)
        assertTrue(daftar.teksKirim().startsWith("Belanja hari ini (4 orang)\nMenu: Telur bumbu merah + Sop wortel + Tahu goreng\n"))
    }

    @Test
    fun `rincian per baris sama dengan hitungBelanja`() {
        val daftar = susun(listOf(L1, S1, P1), anggota = 3)
        val belanja = hitungBelanja(listOf(L1, S1, P1), 3, LampiranUji.konten, LampiranUji.harga, emptySet())

        assertEquals(belanja.biaya, daftar.biaya)
        assertEquals(belanja.barang.associate { it.bahan to it.biaya }, daftar.barang.associate { it.bahan to it.biaya })
    }

    @Test
    fun `kelompok dibaca dari teks konten db`() {
        assertEquals(KelompokBahan.SAYUR, KelompokBahan.dariTeks("Sayur"))
        assertEquals(KelompokBahan.BUMBU_SEGAR, KelompokBahan.dariTeks("Bumbu segar"))
        assertEquals(KelompokBahan.LAUK, KelompokBahan.dariTeks(" lauk "))
        assertEquals(KelompokBahan.LAINNYA, KelompokBahan.dariTeks("Bumbu dapur"))
        assertEquals(KelompokBahan.LAINNYA, KelompokBahan.dariTeks("Bahan lain"))
    }
}
