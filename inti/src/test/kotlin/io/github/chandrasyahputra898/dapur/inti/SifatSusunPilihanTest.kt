package io.github.chandrasyahputra898.dapur.inti

import io.kotest.property.Arb
import io.kotest.property.arbitrary.arbitrary
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.localDate
import io.kotest.property.arbitrary.orNull
import io.kotest.property.arbitrary.shuffle
import io.kotest.property.arbitrary.subsequence
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sifat yang harus selalu benar (PRD 4.6, T-HI-P1 sampai T-HI-P4), diuji dengan 1.000 masukan
 * acak dari data lampiran: uang, anggota, centang, tidak doyan, riwayat, lauk yang sudah tampil,
 * urutan pemutus seri, dan harga yang dibetulkan ibu. Kalau gagal, kotest mencetak seed-nya.
 */
class SifatSusunPilihanTest {

    private data class Masukan(
        val uangBelanja: Int,
        val anggota: Int,
        val tersedia: BahanTersedia,
        val tidakDoyan: TidakDoyan,
        val riwayat: List<MenuDimasak>,
        val laukSudahTampil: Set<MasakanId>,
        val urutan: PengurutSeri,
        val hargaIbu: Map<BahanId, Int>,
    )

    private val semuaBahan = LampiranUji.bahan.map { it.id }
    private val bahanBerbayar = LampiranUji.bahan.filterNot { it.bumbuDapur }.map { it.id }
    private val semuaMasakan = LampiranUji.masakan.map { it.id }
    private val semuaLauk = LampiranUji.masakan.filter { it.jenis == JenisMasakan.LAUK }.map { it.id }
    private val semuaSayur = LampiranUji.masakan.filter { it.jenis == JenisMasakan.SAYUR }.map { it.id }
    private val semuaPelengkap = LampiranUji.masakan.filter { it.jenis == JenisMasakan.PELENGKAP }.map { it.id }

    private val arbMenuDimasak = arbitrary {
        MenuDimasak(
            tanggal = Arb.localDate(LampiranUji.TANGGAL.minusDays(20), LampiranUji.TANGGAL).bind(),
            lauk = Arb.element(semuaLauk).bind(),
            sayur = Arb.element(semuaSayur).bind(),
            pelengkap = Arb.element(semuaPelengkap).orNull().bind(),
        )
    }

    private val arbMasukan = arbitrary {
        Masukan(
            uangBelanja = Arb.int(0..120_000).bind(),
            anggota = Arb.int(1..10).bind(),
            tersedia = BahanTersedia(
                diRumah = Arb.subsequence(semuaBahan).bind().toSet(),
                dijual = Arb.subsequence(semuaBahan).bind().toSet(),
            ),
            tidakDoyan = TidakDoyan(
                masakan = Arb.subsequence(semuaMasakan).bind().take(Arb.int(0..2).bind()).toSet(),
                bahan = Arb.subsequence(semuaBahan).bind().take(Arb.int(0..2).bind()).toSet(),
            ),
            riwayat = Arb.list(arbMenuDimasak, 0..6).bind(),
            laukSudahTampil = Arb.subsequence(semuaLauk).bind().toSet(),
            urutan = PengurutSeri(Arb.shuffle(semuaMasakan).bind()),
            hargaIbu = Arb.subsequence(bahanBerbayar).bind().associateWith { Arb.int(100..20_000).bind() },
        )
    }

    private fun susun(m: Masukan): HasilPilihan = susunPilihan(
        tanggal = LampiranUji.TANGGAL,
        uangBelanja = m.uangBelanja,
        anggota = m.anggota,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga.denganHargaIbu(m.hargaIbu),
        tersedia = m.tersedia,
        tidakDoyan = m.tidakDoyan,
        riwayat = m.riwayat,
        laukSudahTampil = m.laukSudahTampil,
        urutan = m.urutan,
    )

    private val HasilPilihan.kartu: List<Pilihan>
        get() = when (this) {
            is HasilPilihan.Lengkap -> pilihan
            is HasilPilihan.Sebagian -> pilihan
            is HasilPilihan.Kurang -> listOf(menu)
            is HasilPilihan.Habis -> emptyList()
        }

    private fun ujiSifat(sifat: (Masukan, HasilPilihan) -> Unit) {
        runBlocking {
            checkAll(JUMLAH_MASUKAN, arbMasukan) { m -> sifat(m, susun(m)) }
        }
    }

    @Test
    fun `T-HI-P1 batas atas yang ditampilkan tidak pernah melebihi uang belanja`() = ujiSifat { m, hasil ->
        if (hasil is HasilPilihan.Lengkap || hasil is HasilPilihan.Sebagian) {
            for (kartu in hasil.kartu) {
                assertTrue(
                    "batas atas tampil ${bulatkanAtasTampil(kartu.biaya.atas)} > uang ${m.uangBelanja}: $kartu",
                    bulatkanAtasTampil(kartu.biaya.atas) <= m.uangBelanja,
                )
            }
        }
    }

    @Test
    fun `T-HI-P2 tidak ada masakan atau bahan tidak doyan yang tampil`() = ujiSifat { m, hasil ->
        val tampil = hasil.kartu.flatMap { listOfNotNull(it.lauk, it.sayur, it.pelengkap) }
        for (id in tampil) {
            val masakan = LampiranUji.masakan.single { it.id == id }
            assertTrue("$id tidak doyan", id !in m.tidakDoyan.masakan)
            assertTrue("$id memuat bahan tidak doyan", masakan.bahan.none { it.bahan in m.tidakDoyan.bahan })
        }
    }

    @Test
    fun `T-HI-P3 lauk tidak pernah sama dalam satu tampilan`() = ujiSifat { _, hasil ->
        val lauk = hasil.kartu.map { it.lauk }
        assertEquals("lauk kembar: $lauk", lauk.size, lauk.toSet().size)
    }

    @Test
    fun `T-HI-P4 masukan yang sama selalu memberi hasil yang sama`() = ujiSifat { m, hasil ->
        // Salinan baru dengan urutan isi himpunan dan riwayat dibalik: isinya tetap sama.
        val salinan = m.copy(
            tersedia = BahanTersedia(m.tersedia.diRumah.reversed().toSet(), m.tersedia.dijual.reversed().toSet()),
            tidakDoyan = TidakDoyan(m.tidakDoyan.masakan.reversed().toSet(), m.tidakDoyan.bahan.reversed().toSet()),
            riwayat = m.riwayat.reversed(),
            laukSudahTampil = m.laukSudahTampil.reversed().toSet(),
            hargaIbu = m.hargaIbu.entries.reversed().associate { it.key to it.value },
        )

        assertEquals(hasil, susun(salinan))
    }

    @Test
    fun `T-HI-P semua status muncul dari masukan acak`() {
        // Menjaga supaya generator tidak diam-diam hanya menghasilkan satu jenis status.
        val status = mutableSetOf<String>()
        ujiSifat { _, hasil -> status += hasil::class.simpleName.orEmpty() }

        assertEquals(setOf("Lengkap", "Sebagian", "Kurang", "Habis"), status)
    }

    private companion object {
        /** PRD 4.6: sedikitnya 1.000 masukan acak. */
        const val JUMLAH_MASUKAN = 1_000
    }
}
