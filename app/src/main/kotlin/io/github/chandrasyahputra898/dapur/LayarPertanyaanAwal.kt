package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.ReportDrawn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.IsianUang
import io.github.chandrasyahputra898.dapur.inti.periksaUangBelanja
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

internal val SUDUT = RoundedCornerShape(16.dp)

/** 01-Pertanyaan-Awal dan 10-Uang-Salah: uang belanja sehari dan jumlah orang (AW-1 s.d. AW-4). */
@Composable
fun LayarPertanyaanAwal(onSelesai: (uangBelanja: Int, anggota: Int) -> Unit) {
    // Hanya angka, tanpa "Rp" dan titik; tampilannya diatur TampilanRupiah.
    var ketikan by rememberSaveable { mutableStateOf("") }
    var anggota by rememberSaveable { mutableIntStateOf(AngkaTetap.ANGGOTA_AWAL) }
    // Pesan salah baru muncul setelah tombol ditekan, dan hilang saat ibu mengubah isian.
    var salah by rememberSaveable { mutableStateOf<String?>(null) }
    // Mencegah jawaban terkirim dua kali karena tombol ditekan beruntun. Sengaja tidak ikut disimpan
    // saat layar dibuat ulang: kalau penyimpanan terputus, ibu tetap bisa menekan lagi.
    var terkirim by remember { mutableStateOf(false) }
    val pesanKecil = stringResource(R.string.uang_terlalu_kecil, tulisRupiah(AngkaTetap.UANG_BELANJA_MIN))
    val pesanBesar = stringResource(R.string.uang_terlalu_besar, tulisRupiah(AngkaTetap.UANG_BELANJA_MAKS))
    // MT-2: pembukaan dingin diukur sampai layar ini tampil.
    ReportDrawn()

    Column(modifier = Modifier.fillMaxSize().background(WarnaDapur.LatarLayar)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painter = painterResource(R.drawable.logo_dapur), contentDescription = null, modifier = Modifier.size(66.dp, 72.dp))
                Image(
                    painter = painterResource(R.drawable.nama_aplikasi),
                    contentDescription = stringResource(R.string.nama_aplikasi),
                    modifier = Modifier.size(190.dp, 27.dp),
                )
            }
            Text(
                text = stringResource(R.string.judul_pertanyaan_awal),
                style = HurufDapur.judulLayar.copy(fontSize = 27.sp, lineHeight = 32.sp),
                color = WarnaDapur.ArangLogo,
                modifier = Modifier.semantics { heading() },
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                JudulPertanyaan(stringResource(R.string.tanya_uang_belanja))
                IsianUangBelanja(
                    ketikan = ketikan,
                    salah = salah,
                    onUbah = { baru ->
                        ketikan = baru
                        salah = null
                    },
                )
                Text(text = stringResource(R.string.acuan_harga), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                JudulPertanyaan(stringResource(R.string.tanya_anggota), Modifier.weight(1f))
                PenghitungOrang(anggota = anggota, onUbah = { anggota = it })
            }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        Button(
            onClick = {
                when (val hasil = periksaUangBelanja(ketikan)) {
                    is IsianUang.Sah -> if (!terkirim) {
                        terkirim = true
                        onSelesai(hasil.rupiah, anggota)
                    }
                    IsianUang.TerlaluKecil -> salah = pesanKecil
                    IsianUang.TerlaluBesar -> salah = pesanBesar
                }
            },
            shape = SUDUT,
            colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.PutihTetap),
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) {
            Text(text = stringResource(R.string.lihat_menu_hari_ini), style = HurufDapur.tombol)
        }
    }
}

@Composable
private fun JudulPertanyaan(teks: String, modifier: Modifier = Modifier) {
    Text(text = teks, style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo, modifier = modifier.semantics { heading() })
}

/** Kurang dan tambah orang, 1 sampai 15 (AW-3). */
@Composable
internal fun PenghitungOrang(anggota: Int, onUbah: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .border(BorderStroke(2.dp, WarnaDapur.GarisTegas), SUDUT)
            .background(WarnaDapur.Putih, SUDUT)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = { onUbah(anggota - 1) }, enabled = anggota > AngkaTetap.ANGGOTA_MIN, modifier = Modifier.size(48.dp)) {
            Icon(painter = painterResource(R.drawable.ikon_kurang), contentDescription = stringResource(R.string.kurangi_orang))
        }
        val keterangan = pluralStringResource(R.plurals.jumlah_orang, anggota, anggota)
        Text(
            text = anggota.toString(),
            style = HurufDapur.judulLayar,
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = 34.dp)
                .semantics { contentDescription = keterangan; liveRegion = LiveRegionMode.Polite },
        )
        IconButton(onClick = { onUbah(anggota + 1) }, enabled = anggota < AngkaTetap.ANGGOTA_MAKS, modifier = Modifier.size(48.dp)) {
            Icon(painter = painterResource(R.drawable.ikon_tambah), contentDescription = stringResource(R.string.tambah_orang))
        }
    }
}

/** Menampilkan angka ketikan sebagai "Rp32.300" tanpa mengubah isinya. */
internal object TampilanRupiah : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val angka = text.text
        if (angka.isEmpty()) return TransformedText(text, OffsetMapping.Identity)
        val hasil = StringBuilder("Rp")
        // keTampil[i] = letak angka ke-i di teks tampil; keTampil[panjang] = ujung teks.
        val keTampil = IntArray(angka.length + 1)
        angka.forEachIndexed { i, c ->
            if (i > 0 && (angka.length - i) % 3 == 0) hasil.append('.')
            keTampil[i] = hasil.length
            hasil.append(c)
        }
        keTampil[angka.length] = hasil.length
        return TransformedText(
            AnnotatedString(hasil.toString()),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = keTampil[offset.coerceIn(0, angka.length)]

                override fun transformedToOriginal(offset: Int): Int =
                    keTampil.indexOfFirst { it >= offset }.takeIf { it >= 0 } ?: angka.length
            },
        )
    }
}
