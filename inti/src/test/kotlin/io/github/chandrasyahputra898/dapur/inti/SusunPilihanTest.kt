package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.AYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.BAYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L4
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TELUR
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Skenario pemilihan menu PRD 4.6. */
class SusunPilihanTest {

    /** Masukan bawaan PRD 4.6: 4 anggota, tanpa centang, tanpa riwayat, seri menurut kode. */
    private fun susun(
        uangBelanja: Int,
        tersedia: BahanTersedia = BahanTersedia(),
        tidakDoyan: TidakDoyan = TidakDoyan(),
        riwayat: List<MenuDimasak> = emptyList(),
        laukSudahTampil: Set<MasakanId> = emptySet(),
    ): HasilPilihan = susunPilihan(
        tanggal = LampiranUji.TANGGAL,
        uangBelanja = uangBelanja,
        anggota = LampiranUji.ANGGOTA,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        tersedia = tersedia,
        tidakDoyan = tidakDoyan,
        riwayat = riwayat,
        laukSudahTampil = laukSudahTampil,
        urutan = LampiranUji.urutanMenurutKode,
    )

    /**
     * PRD hanya menyebut lauk yang dimasak. Sayurnya diisi masakan di luar konten supaya tidak ada
     * sayur lampiran yang ikut dijeda.
     */
    private fun laukDimasak(lauk: MasakanId, tanggal: LocalDate) = MenuDimasak(tanggal, lauk, MasakanId("S9"))

    private val hasilTHI7 = HasilPilihan.Lengkap(
        listOf(
            Pilihan(L3, S2, pelengkap = null, Biaya(17_000, 23_000), palingHemat = true),
            Pilihan(L1, S1, pelengkap = null, Biaya(31_000, 40_000), palingHemat = false),
            Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
        ),
    )

    private val hasilTHI1 = HasilPilihan.Lengkap(
        listOf(
            Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = true),
            Pilihan(L1, S2, pelengkap = P1, Biaya(31_000, 40_000), palingHemat = false),
            Pilihan(L3, S3, pelengkap = null, Biaya(19_000, 25_000), palingHemat = false),
        ),
    )

    @Test
    fun `T-HI-1 uang 40000 menghasilkan tiga pilihan lengkap`() {
        assertEquals(hasilTHI1, susun(uangBelanja = 40_000))
    }

    @Test
    fun `T-HI-2 kangkung dan telur di rumah mendahulukan telur bumbu merah`() {
        val hasil = susun(uangBelanja = 40_000, tersedia = BahanTersedia(diRumah = setOf(KANGKUNG, TELUR)))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L3, S1, pelengkap = null, Biaya(8_000, 12_000), palingHemat = true),
                    Pilihan(L1, S2, pelengkap = P1, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L2, S3, pelengkap = null, Biaya(16_000, 21_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun `T-HI-3 bayam dan ayam dijual memilih ayam kecap di pilihan kedua`() {
        val hasil = susun(uangBelanja = 40_000, tersedia = BahanTersedia(dijual = setOf(BAYAM, AYAM)))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = true),
                    Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
                    Pilihan(L1, S3, pelengkap = null, Biaya(29_000, 37_000), palingHemat = false),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun `T-HI-7 tempe orek tidak doyan`() {
        assertEquals(hasilTHI7, susun(uangBelanja = 40_000, tidakDoyan = TidakDoyan(masakan = setOf(L2))))
    }

    @Test
    fun `T-HI-8 tempe orek dimasak 9 hari lalu masih dijeda`() {
        val hasil = susun(uangBelanja = 40_000, riwayat = listOf(laukDimasak(L2, LocalDate.of(2027, 1, 23))))

        assertEquals(hasilTHI7, hasil)
    }

    @Test
    fun `T-HI-9 tempe orek dimasak 10 hari lalu tampil normal`() {
        val hasil = susun(uangBelanja = 40_000, riwayat = listOf(laukDimasak(L2, LocalDate.of(2027, 1, 22))))

        assertEquals(hasilTHI1, hasil)
    }

    @Test
    fun `T-HI-10 masakan dalam jeda tetap tampil kalau tidak ada pilihan lain`() {
        val hasil = susun(uangBelanja = 20_000, riwayat = listOf(laukDimasak(L2, LocalDate.of(2027, 1, 30))))

        assertEquals(
            HasilPilihan.Sebagian(listOf(Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = false))),
            hasil,
        )
    }

    @Test
    fun `T-HI-11 lauk yang sudah tampil turun ke kelompok 2 dan label di pilihan ketiga`() {
        val hasil = susun(uangBelanja = 40_000, laukSudahTampil = setOf(L1, L2, L3))

        assertEquals(
            HasilPilihan.Lengkap(
                listOf(
                    Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false),
                    Pilihan(L1, S1, pelengkap = null, Biaya(31_000, 40_000), palingHemat = false),
                    Pilihan(L2, S3, pelengkap = P1, Biaya(20_000, 26_000), palingHemat = true),
                ),
            ),
            hasil,
        )
    }

    private fun HasilPilihan.pasangan(): List<Pair<MasakanId, MasakanId>> = when (this) {
        is HasilPilihan.Lengkap -> pilihan.map { it.lauk to it.sayur }
        is HasilPilihan.Sebagian -> pilihan.map { it.lauk to it.sayur }
        else -> emptyList()
    }

    @Test
    fun `HI-14 kelompok 2 didahulukan daripada kelompok 3`() {
        val hasil = susun(
            uangBelanja = 40_000,
            riwayat = listOf(laukDimasak(L3, LocalDate.of(2027, 1, 30))),
            laukSudahTampil = setOf(L2),
        )

        assertEquals(listOf(L1 to S2, L4 to S2, L2 to S1), hasil.pasangan())
    }

    @Test
    fun `HI-15 sayur diulang di kelompok yang sama daripada pindah kelompok`() {
        // Pilihan kedua: L4 hanya cukup dengan S2 (sudah terpakai), tetapi tetap dipilih dari
        // kelompok 1 daripada L2 dengan sayur baru di kelompok 2.
        val hasil = susun(uangBelanja = 40_000, laukSudahTampil = setOf(L2, L3))

        assertEquals(listOf(L1 to S2, L4 to S2), hasil.pasangan().take(2))
    }

    @Test
    fun `HI-14 di kelompok 3 dahulukan yang paling lama dimasak`() {
        val hasil = susun(
            uangBelanja = 40_000,
            riwayat = listOf(
                laukDimasak(L1, LocalDate.of(2027, 1, 25)),
                laukDimasak(L2, LocalDate.of(2027, 1, 28)),
                laukDimasak(L3, LocalDate.of(2027, 1, 30)),
                laukDimasak(L4, LocalDate.of(2027, 1, 31)),
            ),
        )

        assertEquals(listOf(L1 to S2, L2 to S1, L3 to S3), hasil.pasangan())
    }

    @Test
    fun `HI-10 pelengkap yang kemarin dimasak tidak dijeda`() {
        // Lauk L4 tidak terpilih di T-HI-1 dan S9 sudah tidak ada di konten, jadi hanya P1 yang diuji.
        val kemarin = MenuDimasak(LocalDate.of(2027, 1, 31), L4, MasakanId("S9"), pelengkap = P1)

        assertEquals(hasilTHI1, susun(uangBelanja = 40_000, riwayat = listOf(kemarin)))
    }

    // PRD 4.5: SEBAGIAN dan KURANG

    @Test
    fun `T-HI-4 uang 20000 hanya satu pilihan tanpa label`() {
        assertEquals(
            HasilPilihan.Sebagian(listOf(Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = false))),
            susun(uangBelanja = 20_000),
        )
    }

    @Test
    fun `T-HI-5 uang kurang menampilkan menu termurah dan kekurangannya`() {
        assertEquals(
            HasilPilihan.Kurang(
                Pilihan(L2, S1, pelengkap = null, Biaya(14_000, 18_000), palingHemat = false),
                kekuranganRupiah = 8_000,
            ),
            susun(uangBelanja = 10_000),
        )
    }

    @Test
    fun `T-HI-6 cabai tidak doyan hanya menyisakan ayam kecap dan bening bayam`() {
        assertEquals(
            HasilPilihan.Sebagian(listOf(Pilihan(L4, S2, pelengkap = null, Biaya(33_500, 40_000), palingHemat = false))),
            susun(uangBelanja = 40_000, tidakDoyan = TidakDoyan(bahan = setOf(CABAI_MERAH))),
        )
    }

    @Test
    fun `KURANG mengabaikan masa jeda dan lauk yang sudah tampil`() {
        val hasil = susun(
            uangBelanja = 10_000,
            riwayat = listOf(laukDimasak(L2, LocalDate.of(2027, 1, 31))),
            laukSudahTampil = setOf(L2),
        )

        assertEquals(L2 to S1, (hasil as HasilPilihan.Kurang).menu.let { it.lauk to it.sayur })
    }

    @Test
    fun `KURANG seri batas atas diputus dengan nilai lebih tinggi`() {
        // L2+S1 dan L3+S1 sama-sama 12.000; L3+S1 memakai telur dan kangkung di rumah.
        val hasil = susun(uangBelanja = 10_000, tersedia = BahanTersedia(diRumah = setOf(KANGKUNG, TELUR)))

        assertEquals(
            HasilPilihan.Kurang(
                Pilihan(L3, S1, pelengkap = null, Biaya(8_000, 12_000), palingHemat = false),
                kekuranganRupiah = 2_000,
            ),
            hasil,
        )
    }

    @Test
    fun `KURANG kekurangan dihitung dari batas atas yang sudah dibulatkan`() {
        // Tempe dibetulkan ibu menjadi 6.200: L2+S1 batas atas asli 18.200, tampil 18.500.
        // Kekurangan = 18.500 - 10.000 = 8.500, bukan 8.200.
        val hasil = susunPilihan(
            tanggal = LampiranUji.TANGGAL,
            uangBelanja = 10_000,
            anggota = LampiranUji.ANGGOTA,
            konten = LampiranUji.konten,
            harga = LampiranUji.harga.denganHargaIbu(mapOf(LampiranUji.TEMPE to 6_200)),
            tersedia = BahanTersedia(),
            tidakDoyan = TidakDoyan(),
            riwayat = emptyList(),
            laukSudahTampil = emptySet(),
            urutan = LampiranUji.urutanMenurutKode,
        )

        assertEquals(8_500, (hasil as HasilPilihan.Kurang).kekuranganRupiah)
    }
}
