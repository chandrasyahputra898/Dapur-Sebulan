package io.github.chandrasyahputra898.dapur.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.R

/** Warna Panduan Gaya (Desain/Panduan Gaya.png), diambil dari logo. */
object WarnaDapur {
    /** Tombol utama. Tetap merah logo. */
    val MerahLogo = Color(0xFFD94A1E)

    /** Terpilih, menyala. */
    val HijauLogo = Color(0xFF2B8A3E)

    /** Koin, Paling hemat. */
    val KuningLogo = Color(0xFFF5A623)

    /** Tulisan. */
    val ArangLogo = Color(0xFF2F3238)

    /** Tautan, peringatan, tab terpilih. */
    val CokelatTepiPanci = Color(0xFF963F21)

    /** Tulisan hijau. */
    val HijauSebulan = Color(0xFF20512F)

    /** Latar bagian. */
    val KremLogo = Color(0xFFF5EFE3)

    val LatarLayar = Color(0xFFFAF9F5)
    val Putih = Color(0xFFFFFFFF)
    val TeksRedup = Color(0xFF5F5A52)
    val GarisTegas = Color(0xFF8B8276)
    val GarisLembut = Color(0xFFEADBC6)

    /** Latar kotak peringatan lembut, misalnya uang belanja kurang. */
    val KuningLembut = Color(0xFFFDF0D3)

    /** Tombol di kabar singkat gelap, misalnya Batalkan (25-Ditandai). */
    val KuningTerang = Color(0xFFFFC76B)

    /** Tepi tombol pilihan yang belum dipilih. */
    val GarisPilihan = Color(0xFFDEBC99)
    val LatarTerpilih = Color(0xFFFBE6D6)
    val LatarHijauTerpilih = Color(0xFFE4F1E2)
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

/** Setiap pasangan teks dan latar yang dipakai tampilan, diperiksa tesnya terhadap MT-7. */
fun pasanganKontras(): List<PasanganKontras> = with(WarnaDapur) {
    listOf(
        PasanganKontras("tombol utama", Putih, MerahLogo, teksBesar = true),
        PasanganKontras("teks di latar layar", ArangLogo, LatarLayar, teksBesar = false),
        PasanganKontras("teks di kartu", ArangLogo, Putih, teksBesar = false),
        PasanganKontras("teks di latar krem", ArangLogo, KremLogo, teksBesar = false),
        PasanganKontras("teks redup di latar layar", TeksRedup, LatarLayar, teksBesar = false),
        PasanganKontras("teks redup di kartu", TeksRedup, Putih, teksBesar = false),
        PasanganKontras("teks redup di latar krem", TeksRedup, KremLogo, teksBesar = false),
        PasanganKontras("Sudah ada di latar krem", HijauSebulan, KremLogo, teksBesar = false),
        PasanganKontras("tab terpilih", CokelatTepiPanci, LatarTerpilih, teksBesar = false),
        PasanganKontras("tab biasa", TeksRedup, Putih, teksBesar = false),
        PasanganKontras("tautan", CokelatTepiPanci, Putih, teksBesar = false),
        PasanganKontras("Paling hemat", ArangLogo, KuningLogo, teksBesar = false),
        PasanganKontras("pilihan terpilih", HijauSebulan, LatarHijauTerpilih, teksBesar = false),
        PasanganKontras("pesan isian salah", CokelatTepiPanci, LatarLayar, teksBesar = false),
        PasanganKontras("kotak uang kurang", ArangLogo, KuningLembut, teksBesar = false),
        PasanganKontras("kabar singkat", Putih, ArangLogo, teksBesar = false),
        PasanganKontras("Batalkan di kabar singkat", KuningTerang, ArangLogo, teksBesar = false),
        PasanganKontras("tombol Pilih menu ini", CokelatTepiPanci, LatarTerpilih, teksBesar = false),
    )
}

private val warnaDapur = with(WarnaDapur) {
    lightColorScheme(
        primary = MerahLogo,
        onPrimary = Putih,
        primaryContainer = LatarTerpilih,
        onPrimaryContainer = CokelatTepiPanci,
        secondary = HijauLogo,
        onSecondary = Putih,
        secondaryContainer = LatarHijauTerpilih,
        onSecondaryContainer = HijauSebulan,
        tertiary = KuningLogo,
        onTertiary = ArangLogo,
        background = LatarLayar,
        onBackground = ArangLogo,
        surface = LatarLayar,
        onSurface = ArangLogo,
        surfaceVariant = KremLogo,
        onSurfaceVariant = TeksRedup,
        surfaceContainer = Putih,
        outline = GarisTegas,
        outlineVariant = GarisLembut,
        error = CokelatTepiPanci,
        onError = Putih,
    )
}

/** Tema aplikasi: warna dan huruf Panduan Gaya. */
@Composable
fun TemaDapur(isi: @Composable () -> Unit) {
    MaterialTheme(colorScheme = warnaDapur, typography = tipografiDapur(), content = isi)
}
