package io.github.chandrasyahputra898.dapur

import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.KontenBesar
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * MT-3 di HP: menyusun pilihan Hari Ini dengan 90 resep paling lama 500 milidetik. Dijalankan di
 * emulator CI, dan oleh pemilik di HP RAM 2 GB (docs/panduan-ukur-kinerja.md).
 */
@RunWith(AndroidJUnit4::class)
class KecepatanPilihanTest {
    @Test
    fun mt3SusunPilihanDengan90ResepPalingLama500Milidetik() {
        // Konten dibuat lebih dulu (di aplikasi konten dibaca dari konten.db, bukan bagian dari menyusun).
        // Skenario pertama diukur tanpa pemanasan, seperti saat aplikasi baru dibuka.
        check(KontenBesar.konten.masakan.size == 90)
        val waktu = (0 until KontenBesar.JUMLAH_SKENARIO).map { i ->
            val mulai = SystemClock.elapsedRealtimeNanos()
            val hasil = KontenBesar.susun(i)
            val ms = (SystemClock.elapsedRealtimeNanos() - mulai) / 1_000_000.0
            assertTrue("skenario $i tanpa hasil", hasil !is HasilPilihan.Habis)
            ms
        }
        val urut = waktu.sorted()
        Log.i("DapurKinerja", "MT-3: pertama %.1f ms, nilai tengah %.1f ms, paling lama %.1f ms".format(waktu.first(), urut[urut.size / 2], urut.last()))
        assertTrue("paling lama ${urut.last()} ms", urut.last() <= KontenBesar.BATAS_MS)
    }
}
