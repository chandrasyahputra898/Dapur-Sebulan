package io.github.chandrasyahputra898.dapur.ukurkinerja

import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * MT-2: pembukaan dingin 10 kali sampai isi Hari Ini tampil. Hasilnya timeToFullDisplayMs; nilai
 * tengahnya harus paling lama 3.000 ms di HP RAM 2 GB.
 */
@RunWith(AndroidJUnit4::class)
class BukaDinginBenchmark {
    @get:Rule
    val aturan = MacrobenchmarkRule()

    @Test
    fun bukaDinginSampaiHariIni() = aturan.measureRepeated(
        packageName = PAKET,
        metrics = listOf(StartupTimingMetric()),
        iterations = 10,
        startupMode = StartupMode.COLD,
        setupBlock = {
            // Sekali saja: kalau Pertanyaan Awal masih tampil, dijawab dengan pilihan bawaan supaya
            // yang diukur adalah pembukaan sehari-hari, yaitu langsung ke Hari Ini.
            pressHome()
            startActivityAndWait()
            device.wait(Until.findObject(By.text(LIHAT_MENU)), 3_000)?.let {
                it.click()
                device.wait(Until.hasObject(By.text(JUDUL_HARI_INI)), 10_000)
            }
            pressHome()
        },
    ) {
        startActivityAndWait()
    }

    private companion object {
        const val PAKET = "io.github.chandrasyahputra898.dapur"
        const val LIHAT_MENU = "Lihat menu hari ini"
        const val JUDUL_HARI_INI = "Hari ini masak apa, Bu?"
    }
}
