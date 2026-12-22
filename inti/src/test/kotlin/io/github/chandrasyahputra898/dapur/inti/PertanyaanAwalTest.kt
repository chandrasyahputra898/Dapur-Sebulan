package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Test

/** Uang belanja di Pertanyaan Awal (AW-2, T-AW-1, T-AW-2). */
class PertanyaanAwalTest {

    @Test
    fun `T-AW-1 diketik 32_300 tersimpan 32_000`() {
        assertEquals(IsianUang.Sah(32_000), periksaUangBelanja("32.300"))
        assertEquals(IsianUang.Sah(32_000), periksaUangBelanja("Rp32.300"))
        assertEquals(IsianUang.Sah(32_500), periksaUangBelanja("32500"))
    }

    @Test
    fun `T-AW-2 diketik 4_900 atau kosong ditolak`() {
        assertEquals(IsianUang.TerlaluKecil, periksaUangBelanja("4.900"))
        assertEquals(IsianUang.TerlaluKecil, periksaUangBelanja(""))
        assertEquals(IsianUang.TerlaluKecil, periksaUangBelanja("Rp"))
        assertEquals(IsianUang.TerlaluKecil, periksaUangBelanja("0"))
    }

    @Test
    fun `AW-2 batas Rp5_000 sampai Rp1_000_000 diperiksa pada angka yang diketik`() {
        assertEquals(IsianUang.Sah(5_000), periksaUangBelanja("5.000"))
        assertEquals(IsianUang.Sah(5_000), periksaUangBelanja("5.499"))
        assertEquals(IsianUang.Sah(1_000_000), periksaUangBelanja("1.000.000"))
        assertEquals(IsianUang.TerlaluBesar, periksaUangBelanja("1.000.001"))
        assertEquals(IsianUang.TerlaluBesar, periksaUangBelanja("99999999999999"))
    }

    @Test
    fun `AW-2 pilihan cepat semuanya sah dan tidak berubah`() {
        AngkaTetap.PILIHAN_CEPAT_UANG.forEach { assertEquals(IsianUang.Sah(it), periksaUangBelanja(it.toString())) }
    }
}
