package io.github.chandrasyahputra898.dapur.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.R

/**
 * Warna yang ikut mode terang dan gelap (GL). Mode terang dari Panduan Gaya (Desain/Panduan Gaya.png),
 * mode gelap dari layar 63-Gelap-Hari-Ini, 64-Gelap-Belanja, dan 65-Gelap-Resep.
 */
@Immutable
data class PaletDapur(
    /** Tulisan. Arang logo di mode terang. */
    val teks: Color,
    val teksRedup: Color,
    /** Tautan, peringatan, tab terpilih. Cokelat tepi panci di mode terang. */
    val aksen: Color,
    /** Tulisan hijau. */
    val hijauTeks: Color,
    val latarLayar: Color,
    /** Kartu dan lembar. Putih di mode terang. */
    val kartu: Color,
    /** Latar bagian. Krem logo di mode terang. */
    val latarBagian: Color,
    val garisTegas: Color,
    val garisLembut: Color,
    /** Tepi tombol pilihan yang belum dipilih. */
    val garisPilihan: Color,
    val latarTerpilih: Color,
    val latarHijauTerpilih: Color,
    /** Latar kotak peringatan lembut, misalnya uang belanja kurang. */
    val latarPeringatan: Color,
) {
    companion object {
        val Terang = PaletDapur(
            teks = Color(0xFF2F3238),
            teksRedup = Color(0xFF5F5A52),
            aksen = Color(0xFF963F21),
            hijauTeks = Color(0xFF20512F),
            latarLayar = Color(0xFFFAF9F5),
            kartu = Color(0xFFFFFFFF),
            latarBagian = Color(0xFFF5EFE3),
            garisTegas = Color(0xFF8B8276),
            garisLembut = Color(0xFFEADBC6),
            garisPilihan = Color(0xFFDEBC99),
            latarTerpilih = Color(0xFFFBE6D6),
            latarHijauTerpilih = Color(0xFFE4F1E2),
            latarPeringatan = Color(0xFFFDF0D3),
        )

        /**
         * Warna dari layar 63 sampai 65. Hijau, pilihan, dan peringatan tidak ada di ketiga layar itu,
         * jadi dipilih sendiri dengan nada yang sama dan diperiksa kontrasnya oleh tes MT-7.
         */
        val Gelap = PaletDapur(
            teks = Color(0xFFF7F1E6),
            teksRedup = Color(0xFFCFC5B5),
            aksen = Color(0xFFFFA37D),
            hijauTeks = Color(0xFF9BD6A5),
            latarLayar = Color(0xFF1C1916),
            kartu = Color(0xFF2A2520),
            latarBagian = Color(0xFF322B25),
            garisTegas = Color(0xFF9C9183),
            garisLembut = Color(0xFF453D34),
            garisPilihan = Color(0xFF7A6550),
            latarTerpilih = Color(0xFF4A2C20),
            latarHijauTerpilih = Color(0xFF1F3524),
            latarPeringatan = Color(0xFF3E3322),
        )
    }
}

/** Palet yang sedang dipakai; diisi [TemaDapur]. */
val LocalPaletDapur = staticCompositionLocalOf { PaletDapur.Terang }

/**
 * Warna Panduan Gaya, diambil dari logo. Warna logo dan warna "tetap" sama di kedua mode; yang lain
 * dibaca dari [LocalPaletDapur], jadi namanya mengikuti mode terang.
 */
object WarnaDapur {
    /** Tombol utama. Tetap merah logo di kedua mode. */
    val MerahLogo = Color(0xFFD94A1E)

    /** Terpilih, menyala. */
    val HijauLogo = Color(0xFF2B8A3E)

    /** Koin, Paling hemat, nomor langkah. */
    val KuningLogo = Color(0xFFF5A623)

    /** Tombol di kabar singkat, misalnya Batalkan (25-Ditandai). */
    val KuningTerang = Color(0xFFFFC76B)

    /** Tulisan di atas merah logo dan ibu jari sakelar. */
    val PutihTetap = Color(0xFFFFFFFF)

    /** Tulisan di atas kuning logo dan latar kabar singkat. */
    val ArangTetap = Color(0xFF2F3238)

    val ArangLogo: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.teks
    val TeksRedup: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.teksRedup
    val CokelatTepiPanci: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.aksen
    val HijauSebulan: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.hijauTeks
    val LatarLayar: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.latarLayar
    val Putih: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.kartu
    val KremLogo: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.latarBagian
    val GarisTegas: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.garisTegas
    val GarisLembut: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.garisLembut
    val GarisPilihan: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.garisPilihan
    val LatarTerpilih: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.latarTerpilih
    val LatarHijauTerpilih: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.latarHijauTerpilih
    val KuningLembut: Color @Composable @ReadOnlyComposable get() = LocalPaletDapur.current.latarPeringatan
}

/**
 * Huruf Barlow (Panduan Gaya), tebal 500, 600, dan 700, disertakan di res/font dari google/fonts
 * dengan lisensi SIL Open Font License 1.1 (assets/lisensi/OFL-Barlow.txt).
 */
private val HurufBarlow = FontFamily(
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_bold, FontWeight.Bold),
)

/** Gaya teks Panduan Gaya. Semua minimal 16sp, langkah resep minimal 20sp (MT-7). */
object HurufDapur {
    val judulLayar = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 29.sp)
    val langkahResep = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 30.sp)
    val namaMasakan = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 23.sp)
    val isi = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 23.sp)
    val keterangan = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp)
    val tombol = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 24.sp)

    /** Desain memakai 15sp; dinaikkan ke 16sp supaya semua teks memenuhi MT-7. */
    val labelTab = TextStyle(fontFamily = HurufBarlow, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp)
}

/** Semua slot Material diisi dari gaya di atas, supaya komponen bawaan pun tidak memakai teks kecil. */
fun tipografiDapur(): Typography = with(HurufDapur) {
    Typography(
        displayLarge = judulLayar,
        displayMedium = judulLayar,
        displaySmall = judulLayar,
        headlineLarge = judulLayar,
        headlineMedium = judulLayar,
        headlineSmall = judulLayar,
        titleLarge = langkahResep,
        titleMedium = namaMasakan,
        titleSmall = isi.copy(fontWeight = FontWeight.Bold),
        bodyLarge = isi,
        bodyMedium = keterangan,
        bodySmall = keterangan,
        labelLarge = tombol,
        labelMedium = labelTab,
        labelSmall = labelTab,
    )
}

/** Pasangan warna teks dan latarnya. Teks besar (minimal 18sp, atau 14sp tebal) cukup 3:1 (MT-7). */
data class PasanganKontras(val nama: String, val teks: Color, val latar: Color, val teksBesar: Boolean)

/** Setiap pasangan teks dan latar yang dipakai tampilan dengan [palet], diperiksa tesnya terhadap MT-7. */
fun pasanganKontras(palet: PaletDapur = PaletDapur.Terang): List<PasanganKontras> = with(palet) {
    val merah = WarnaDapur.MerahLogo
    val kuning = WarnaDapur.KuningLogo
    val putihTetap = WarnaDapur.PutihTetap
    val arangTetap = WarnaDapur.ArangTetap
    listOf(
        PasanganKontras("tombol utama", putihTetap, merah, teksBesar = true),
        PasanganKontras("teks di latar layar", teks, latarLayar, teksBesar = false),
        PasanganKontras("teks di kartu", teks, kartu, teksBesar = false),
        PasanganKontras("teks di latar krem", teks, latarBagian, teksBesar = false),
        PasanganKontras("teks redup di latar layar", teksRedup, latarLayar, teksBesar = false),
        PasanganKontras("teks redup di kartu", teksRedup, kartu, teksBesar = false),
        PasanganKontras("teks redup di latar krem", teksRedup, latarBagian, teksBesar = false),
        PasanganKontras("Sudah ada di latar krem", hijauTeks, latarBagian, teksBesar = false),
        PasanganKontras("tab terpilih", aksen, latarTerpilih, teksBesar = false),
        PasanganKontras("tab biasa", teksRedup, kartu, teksBesar = false),
        PasanganKontras("tautan", aksen, kartu, teksBesar = false),
        PasanganKontras("tautan di latar layar", aksen, latarLayar, teksBesar = false),
        PasanganKontras("Paling hemat", arangTetap, kuning, teksBesar = false),
        PasanganKontras("pilihan terpilih", hijauTeks, latarHijauTerpilih, teksBesar = false),
        PasanganKontras("pesan isian salah", aksen, latarLayar, teksBesar = false),
        PasanganKontras("kotak uang kurang", teks, latarPeringatan, teksBesar = false),
        PasanganKontras("kabar singkat", putihTetap, arangTetap, teksBesar = false),
        PasanganKontras("Batalkan di kabar singkat", WarnaDapur.KuningTerang, arangTetap, teksBesar = false),
        PasanganKontras("tombol Pilih menu ini", aksen, latarTerpilih, teksBesar = false),
    )
}

/** Skema Material dari [palet], supaya komponen bawaan ikut mode terang atau gelap. */
private fun skemaWarna(palet: PaletDapur, gelap: Boolean): ColorScheme = with(palet) {
    val dasar = if (gelap) darkColorScheme() else lightColorScheme()
    dasar.copy(
        primary = WarnaDapur.MerahLogo,
        onPrimary = WarnaDapur.PutihTetap,
        primaryContainer = latarTerpilih,
        onPrimaryContainer = aksen,
        secondary = WarnaDapur.HijauLogo,
        onSecondary = WarnaDapur.PutihTetap,
        secondaryContainer = latarHijauTerpilih,
        onSecondaryContainer = hijauTeks,
        tertiary = WarnaDapur.KuningLogo,
        onTertiary = WarnaDapur.ArangTetap,
        background = latarLayar,
        onBackground = teks,
        surface = latarLayar,
        onSurface = teks,
        surfaceVariant = latarBagian,
        onSurfaceVariant = teksRedup,
        surfaceContainer = kartu,
        surfaceContainerLow = kartu,
        surfaceContainerHigh = kartu,
        outline = garisTegas,
        outlineVariant = garisLembut,
        error = aksen,
        onError = WarnaDapur.PutihTetap,
    )
}

/** Tema aplikasi: warna dan huruf Panduan Gaya, mengikuti mode gelap HP (GL). */
@Composable
fun TemaDapur(gelap: Boolean = isSystemInDarkTheme(), isi: @Composable () -> Unit) {
    val palet = if (gelap) PaletDapur.Gelap else PaletDapur.Terang
    CompositionLocalProvider(LocalPaletDapur provides palet) {
        MaterialTheme(colorScheme = skemaWarna(palet, gelap), typography = tipografiDapur(), content = isi)
    }
}
