package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.SatuanDasar
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.takaranKeluarga
import io.github.chandrasyahputra898.dapur.inti.tulisTakaranResep
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Detail Resep (06-Detail-Resep, 43-Resep-Alergi): foto dan sumbernya, lama masak, pedas, jumlah orang, asal
 * daerah, tanda alergen (SK-4), bahan dengan takaran untuk [anggota] orang (RS-2), bumbu dapur
 * secukupnya, pengganti, langkah minimal 20sp, dan Keluarga tidak doyan (SK-1). Layar HP tetap
 * menyala selama terbuka (RS-3), dan resepnya dicatat di resep_dibuka (RS-4).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LayarDetailResep(konten: KontenBawaan, gudang: GudangDapur, masakan: MasakanId, anggota: Int, onKembali: () -> Unit) {
    val m = konten.konten.masakan.firstOrNull { it.id == masakan }
    // Masakan yang sudah tidak ada di konten tidak bisa dibuka (T-DT-2): langsung kembali.
    if (m == null) {
        LaunchedEffect(Unit) { onKembali() }
        return
    }
    val tanggal = ingatHariIni()
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(masakan) { withContext(NonCancellable + Dispatchers.IO) { gudang.catatResepDibuka(masakan) } }
    var tanda by remember { mutableStateOf<TidakDoyan?>(null) }
    LaunchedEffect(Unit) { tanda = withContext(Dispatchers.IO) { gudang.tidakDoyan(konten) } }
    val lingkup = rememberCoroutineScope()
    val kunci = remember { Mutex() }

    fun tandai(ya: Boolean) {
        val t = tanda ?: return
        tanda = t.copy(masakan = if (ya) t.masakan + masakan else t.masakan - masakan)
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { kunci.withLock { withContext(Dispatchers.IO) { gudang.tandaiTidakDoyan(tanggal, konten, masakan, ya) } } }
        }
    }

    // Kembali setelah tanda tersimpan, supaya Hari Ini membaca pilihan yang sudah disusun ulang.
    fun selesai() {
        lingkup.launch {
            kunci.withLock { }
            onKembali()
        }
    }
    BackHandler { selesai() }

    val resep = konten.resep[masakan]
    val info = konten.info[masakan]
    val pedas = stringArrayResource(R.array.tingkat_pedas)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(236.dp).background(WarnaDapur.KremLogo)) {
            FotoMasakan(konten.foto[masakan], 196.dp, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
            IconButton(
                onClick = ::selesai,
                modifier = Modifier
                    .padding(start = 12.dp, top = 16.dp)
                    .size(48.dp)
                    .background(WarnaDapur.Putih, RoundedCornerShape(14.dp))
                    .border(1.dp, WarnaDapur.GarisLembut, RoundedCornerShape(14.dp)),
            ) {
                Icon(painter = painterResource(R.drawable.ikon_kembali), contentDescription = stringResource(R.string.kembali), tint = WarnaDapur.ArangLogo)
            }
        }
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = m.nama,
                    style = HurufDapur.judulLayar.copy(fontSize = 30.sp, lineHeight = 35.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.semantics { heading() },
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val gaya = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    info?.let {
                        Text(text = pluralStringResource(R.plurals.menit_masak, it.waktuMenit, it.waktuMenit), style = gaya, color = WarnaDapur.TeksRedup)
                        Text(text = pedas[it.pedas.coerceIn(pedas.indices)], style = gaya, color = WarnaDapur.TeksRedup)
                    }
                    Text(text = pluralStringResource(R.plurals.jumlah_orang, anggota, anggota), style = gaya, color = WarnaDapur.TeksRedup)
                }
                if (!resep?.asalDaerah.isNullOrBlank()) {
                    Text(text = stringResource(R.string.dari_daerah, resep.asalDaerah), style = HurufDapur.isi, color = WarnaDapur.TeksRedup)
                }
            }
            if (!resep?.alergen.isNullOrEmpty()) TandaAlergen(gabungDan(resep.alergen))
            BagianBahan(konten, masakan, anggota)
            resep?.let { BagianLangkah(it.langkah) }
            Text(text = stringResource(R.string.layar_tetap_menyala), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
            // Foto milik orang lain: nama pembuat, lisensi, dan alamatnya wajib disebut (CC BY, CC BY-SA).
            if (!resep?.sumberFoto.isNullOrBlank()) {
                Column {
                    Text(text = stringResource(R.string.sumber_foto, resep.sumberFoto), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
                    alamatLisensi(resep.sumberFoto)?.let { Text(text = it, style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup) }
                }
            }
            val t = tanda
            if (t != null) {
                if (masakan in t.masakan) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WarnaDapur.LatarTerpilih, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(text = stringResource(R.string.sudah_ditandai_tidak_doyan), style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold), color = WarnaDapur.ArangLogo)
                        TombolGaris(teks = stringResource(R.string.batalkan_tanda), onClick = { tandai(false) }, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    TombolGaris(
                        teks = stringResource(R.string.keluarga_tidak_doyan),
                        onClick = { tandai(true) },
                        ikon = R.drawable.ikon_tidak_doyan,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** SK-4: kotak kuning "Mengandung telur. Periksa lagi bahannya kalau ada keluarga yang alergi." */
@Composable
private fun TandaAlergen(alergen: String) {
    val tebal = stringResource(R.string.mengandung_alergen, alergen)
    val lanjut = stringResource(R.string.periksa_alergi)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KuningLembut, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_peringatan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(tebal) }
                append(" ")
                append(lanjut)
            },
            style = HurufDapur.isi,
            color = WarnaDapur.ArangLogo,
        )
    }
}

/** Bahan selain bumbu dapur dengan takaran keluarga, lalu bumbu dapur secukupnya dan penggantinya. */
@Composable
private fun BagianBahan(konten: KontenBawaan, masakan: MasakanId, anggota: Int) {
    val m = konten.konten.masakan.first { it.id == masakan }
    val semua = m.bahan.mapNotNull { br -> konten.konten.bahan.firstOrNull { it.id == br.bahan }?.let { it to br.jumlah } }
    val besar = HurufDapur.isi.copy(fontSize = 20.sp, lineHeight = 26.sp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        JudulBagian(stringResource(R.string.judul_bahan))
        semua.filter { !it.first.bumbuDapur }.forEach { (b, jumlah) ->
            val satuan = konten.satuanDasar[b.id] ?: SatuanDasar.GRAM
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(TAG_BAHAN_RESEP).semantics(mergeDescendants = true) {}.padding(top = 6.dp, bottom = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = b.nama, style = besar, color = WarnaDapur.ArangLogo, modifier = Modifier.weight(1f))
                    Text(
                        text = tulisTakaranResep(takaranKeluarga(jumlah, anggota, satuan), satuan),
                        style = besar.copy(fontWeight = FontWeight.Bold),
                        color = WarnaDapur.ArangLogo,
                    )
                }
                HorizontalDivider(color = WarnaDapur.GarisLembut)
            }
        }
        val bumbu = semua.filter { it.first.bumbuDapur }.mapIndexed { i, (b, _) -> if (i == 0) b.nama else b.nama.lowercase(Locale.ROOT) }
        if (bumbu.isNotEmpty()) {
            Text(text = stringResource(R.string.bumbu_secukupnya, bumbu.joinToString(", ")), style = besar, color = WarnaDapur.ArangLogo)
        }
        konten.resep[masakan]?.pengganti?.forEach { (bahan, pengganti) ->
            val nama = konten.konten.bahan.firstOrNull { it.id == bahan }?.nama ?: return@forEach
            Text(text = stringResource(R.string.bisa_diganti, nama, pengganti), style = HurufDapur.isi, color = WarnaDapur.TeksRedup)
        }
    }
}

/** Cara masak: nomor bulat kuning dan langkah 22sp (minimal 20sp). */
@Composable
private fun BagianLangkah(langkah: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        JudulBagian(stringResource(R.string.cara_masak))
        langkah.forEachIndexed { i, isi ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                // Paling kecil 40dp dan ikut membesar bersama huruf, supaya nomornya tidak terpotong (MT-6).
                Box(
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp).background(WarnaDapur.KuningLogo, CircleShape).padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "${i + 1}", style = HurufDapur.tombol.copy(fontSize = 21.sp), color = WarnaDapur.ArangTetap)
                }
                Text(
                    text = isi,
                    style = HurufDapur.langkahResep,
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).padding(top = 5.dp).testTag(TAG_LANGKAH_RESEP),
                )
            }
        }
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        text = teks,
        style = HurufDapur.namaMasakan.copy(fontSize = 23.sp, lineHeight = 29.sp),
        color = WarnaDapur.ArangLogo,
        modifier = Modifier.semantics { heading() },
    )
}
