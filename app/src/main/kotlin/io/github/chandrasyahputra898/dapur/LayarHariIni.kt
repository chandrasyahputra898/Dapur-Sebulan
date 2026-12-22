package io.github.chandrasyahputra898.dapur

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.chandrasyahputra898.dapur.data.FOLDER_FOTO
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate

/** Tanda setiap kartu menu di layar Hari Ini, untuk tes. */
internal const val TAG_KARTU_MENU = "kartu_menu"

/**
 * Isi tab Hari Ini di bawah judulnya (02-Hari-Ini): uang belanja dan kartu menu untuk tanggal hari
 * ini. Tombol Ubah, Ganti pilihan, Ada bahan apa, Pilih menu ini, dan Tidak doyan menyusul di tugas
 * 57, 58, 65, dan 67. Keadaan SEBAGIAN, KURANG, dan HABIS mengikuti PRD 4.5 dan layar 12, 13, dan 14.
 */
@Composable
internal fun IsiHariIni(
    konten: KontenBawaan,
    uangBelanja: Int,
    anggota: Int,
    muatPilihan: suspend (LocalDate) -> HasilPilihan,
    catatHariIniTampil: suspend () -> Unit,
    bukaSeleraKeluarga: () -> Unit,
) {
    val tanggal = ingatHariIni()
    var hasil by remember { mutableStateOf<HasilPilihan?>(null) }
    LaunchedEffect(tanggal) {
        hasil = muatPilihan(tanggal)
        // AW-5: masa gratis dimulai saat Hari Ini pertama kali menampilkan hasil, apa pun statusnya.
        catatHariIniTampil()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BarisUangBelanja(uangBelanja, anggota)
        when (val h = hasil) {
            is HasilPilihan.Lengkap -> h.pilihan.forEach { KartuMenu(it, konten) }
            is HasilPilihan.Sebagian -> {
                Text(
                    text = stringResource(R.string.pilihan_sedikit),
                    style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
                    color = WarnaDapur.ArangLogo,
                )
                h.pilihan.forEach { KartuMenu(it, konten) }
            }
            is HasilPilihan.Kurang -> {
                KotakUangKurang(h.kekuranganRupiah)
                KartuMenu(h.menu, konten)
            }
            is HasilPilihan.Habis -> SemuaTidakDoyan(h, bukaSeleraKeluarga)
            null -> Unit
        }
    }
}

/** 13-Uang-Kurang: kekurangan dari menu termurah (PRD 4.5). */
@Composable
private fun KotakUangKurang(kekuranganRupiah: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KuningLembut, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.uang_kurang_judul, tulisRupiah(kekuranganRupiah)),
            style = HurufDapur.namaMasakan,
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(R.string.uang_kurang_isi), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
    }
}

/** 14-Semua-Tidak-Doyan: tidak ada lauk atau sayur tersisa setelah HI-7, dengan tombol ke Selera Keluarga. */
@Composable
private fun SemuaTidakDoyan(habis: HasilPilihan.Habis, bukaSeleraKeluarga: () -> Unit) {
    val judul = when {
        habis.laukHabis && habis.sayurHabis -> R.string.habis_lauk_sayur
        habis.laukHabis -> R.string.habis_lauk
        else -> R.string.habis_sayur
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 34.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(112.dp).background(WarnaDapur.LatarTerpilih, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ikon_tidak_doyan),
                contentDescription = null,
                tint = WarnaDapur.CokelatTepiPanci,
                modifier = Modifier.size(52.dp),
            )
        }
        Text(
            text = stringResource(judul),
            style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(R.string.habis_isi), style = HurufDapur.isi, color = WarnaDapur.ArangLogo, textAlign = TextAlign.Center)
        Button(
            onClick = bukaSeleraKeluarga,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.Putih),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(text = stringResource(R.string.buka_selera_keluarga), style = HurufDapur.tombol)
        }
    }
}

/**
 * Tanggal hari ini menurut HP (HI-24): dibaca ulang setiap kali layar kembali dilihat, dan
 * berganti sendiri pukul 00.00 selama layar terbuka.
 */
@Composable
private fun ingatHariIni(): LocalDate {
    var tanggal by remember { mutableStateOf(JamDapur.hariIni()) }
    LifecycleResumeEffect(Unit) {
        tanggal = JamDapur.hariIni()
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) {
        while (true) {
            val sisa = Duration.between(JamDapur.sekarang(), JamDapur.hariIni().plusDays(1).atStartOfDay())
            // Lewat satu detik dari tengah malam supaya tanggal pasti sudah berganti.
            delay(sisa.toMillis().coerceAtLeast(0) + SATU_DETIK_MS)
            tanggal = JamDapur.hariIni()
        }
    }
    return tanggal
}

private const val SATU_DETIK_MS = 1_000L

@Composable
private fun BarisUangBelanja(uangBelanja: Int, anggota: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KremLogo, RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ikon_terpilih),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(34.dp),
        )
        Column {
            Text(
                text = pluralStringResource(R.plurals.uang_belanja_orang, anggota, anggota),
                style = HurufDapur.keterangan.copy(fontWeight = FontWeight.SemiBold),
                color = WarnaDapur.TeksRedup,
            )
            Text(text = tulisRupiah(uangBelanja), style = HurufDapur.judulLayar, color = WarnaDapur.ArangLogo)
        }
    }
}

/** Satu kartu menu: foto, nama masakan, biaya, dan label "Paling hemat" (HI-6, HI-18). */
@Composable
private fun KartuMenu(pilihan: Pilihan, konten: KontenBawaan) {
    val bentuk = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TAG_KARTU_MENU)
            .semantics(mergeDescendants = true) {}
            .background(WarnaDapur.Putih, bentuk)
            .border(1.dp, WarnaDapur.GarisLembut, bentuk)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FotoMenu(pilihan, konten)
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            listOfNotNull(pilihan.lauk, pilihan.sayur, pilihan.pelengkap).forEach { id ->
                Text(text = konten.nama(id), style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
            }
            Text(
                text = tampilkanBiaya(pilihan.biaya),
                style = HurufDapur.isi.copy(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
                color = WarnaDapur.TeksRedup,
            )
            if (pilihan.palingHemat) {
                Text(
                    text = stringResource(R.string.paling_hemat),
                    style = HurufDapur.keterangan.copy(fontWeight = FontWeight.Bold, lineHeight = 20.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier
                        .background(WarnaDapur.KuningLogo, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** Foto lauk di kiri atas, sayur di kanan bawah, dan pelengkap di kiri bawah (02-Hari-Ini). */
@Composable
private fun FotoMenu(pilihan: Pilihan, konten: KontenBawaan) {
    Box(modifier = Modifier.size(92.dp, 90.dp)) {
        FotoMasakan(konten.foto[pilihan.lauk], 64.dp, Modifier.align(Alignment.TopStart))
        FotoMasakan(konten.foto[pilihan.sayur], 50.dp, Modifier.align(Alignment.BottomEnd))
        pilihan.pelengkap?.let { FotoMasakan(konten.foto[it], 36.dp, Modifier.align(Alignment.BottomStart).padding(start = 4.dp)) }
    }
}

@Composable
private fun FotoMasakan(berkas: String?, ukuran: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sisiPx = with(LocalDensity.current) { ukuran.roundToPx() }
    val gambar by produceState<ImageBitmap?>(initialValue = null, berkas, sisiPx) {
        value = berkas?.let { withContext(Dispatchers.IO) { bacaFoto(context, it, sisiPx) } }
    }
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(WarnaDapur.KremLogo)
            .border(2.dp, WarnaDapur.Putih, CircleShape),
    ) {
        gambar?.let { Image(bitmap = it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

/**
 * Foto dari aset, diperkecil saat dibaca supaya sisi pendeknya kira-kira [sisiPx] (foto konten
 * berukuran sampai 800 px, padahal yang tampil hanya puluhan dp). Null kalau tidak terbaca;
 * keberadaan foto sudah diperiksa alat konten saat build (T-KN-2).
 */
private fun bacaFoto(context: Context, berkas: String, sisiPx: Int): ImageBitmap? = runCatching {
    val jalur = "$FOLDER_FOTO/$berkas"
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.assets.open(jalur).use { BitmapFactory.decodeStream(it, null, ukuran) }
    var skala = 1
    while (minOf(ukuran.outWidth, ukuran.outHeight) / (skala * 2) >= sisiPx) skala *= 2
    val pilihan = BitmapFactory.Options().apply { inSampleSize = skala }
    context.assets.open(jalur).use { BitmapFactory.decodeStream(it, null, pilihan) }?.asImageBitmap()
}.getOrNull()

private fun KontenBawaan.nama(id: MasakanId): String = konten.masakan.first { it.id == id }.nama
