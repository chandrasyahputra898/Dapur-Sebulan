package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MT-3: menyusun pilihan Hari Ini dengan 90 resep (45 lauk, 25 sayur, 20 pelengkap) paling lama
 * 500 milidetik. Di JVM ini jauh lebih cepat dari HP; ukuran di HP ada di tes instrumentasi
 * KecepatanPilihanTest dengan konten yang sama.
 */
class KecepatanSusunPilihanTest {
    @Test
    fun `konten besar berisi 45 lauk, 25 sayur, dan 20 pelengkap`() {
        val jumlah = KontenBesar.konten.masakan.groupingBy { it.jenis }.eachCount()
        assertEquals(mapOf(JenisMasakan.LAUK to 45, JenisMasakan.SAYUR to 25, JenisMasakan.PELENGKAP to 20), jumlah)
        // Setiap bahan resep ada di daftar bahan, dan setiap bahan berbayar punya harga.
        val bahan = KontenBesar.konten.bahan.associateBy { it.id }
        KontenBesar.konten.masakan.flatMap { it.bahan }.forEach { assertTrue(it.bahan.nilai, it.bahan in bahan) }
        bahan.values.filterNot { it.bumbuDapur }.forEach { assertTrue(it.id.nilai, it.id in KontenBesar.harga.harga) }
    }

    @Test
    fun `MT-3 susun pilihan dengan 90 resep paling lama 500 milidetik`() {
        // Pemanasan supaya waktu muat kelas JVM tidak ikut dihitung.
        repeat(KontenBesar.JUMLAH_SKENARIO) { KontenBesar.susun(it) }
        val waktu = (0 until KontenBesar.JUMLAH_SKENARIO).map { i ->
            val mulai = System.nanoTime()
            val hasil = KontenBesar.susun(i)
            val ms = (System.nanoTime() - mulai) / 1_000_000.0
            assertTrue("skenario $i tanpa hasil: $hasil", hasil !is HasilPilihan.Habis)
            ms
        }.sorted()
        println("MT-3: nilai tengah %.1f ms, paling lama %.1f ms dari %d skenario".format(waktu[waktu.size / 2], waktu.last(), waktu.size))
        assertTrue("paling lama ${waktu.last()} ms", waktu.last() <= KontenBesar.BATAS_MS)
    }
}
