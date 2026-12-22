package io.github.chandrasyahputra898.dapur

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import io.github.chandrasyahputra898.dapur.data.Simpanan
import io.github.chandrasyahputra898.dapur.inti.judulSimpanan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Isi tab Simpanan (44-Simpanan, 46-Simpanan-Kosong): tautan tersimpan, terbaru di atas. Mengetuk
 * satu simpanan membuka aplikasi atau browser yang sesuai (SM-4); hapus bisa dibatalkan selama 5
 * detik lewat [beriKabarBatal] (SM-5).
 */
@Composable
internal fun IsiSimpanan(gudang: GudangDapur, beriKabar: (String) -> Unit, beriKabarBatal: (String, suspend () -> Unit) -> Unit) {
    var daftar by remember { mutableStateOf<List<Simpanan>?>(null) }
    var cara by rememberSaveable { mutableStateOf(false) }
    val lingkup = rememberCoroutineScope()
    // Hapus dan pulihkan berurutan, supaya Batalkan yang cepat tidak didahului hapusnya.
    val kunci = remember { Mutex() }
    val konteks = LocalContext.current
    val tidakBisaDibuka = stringResource(R.string.tautan_tidak_bisa_dibuka)
    val dihapus = stringResource(R.string.simpanan_dihapus)
    LaunchedEffect(Unit) { daftar = withContext(Dispatchers.IO) { gudang.simpanan() } }

    fun buka(s: Simpanan) {
        // normalizeScheme: "HTTPS://" juga cocok dengan aplikasi yang mendaftarkan "https".
        val alamat = s.tautan.toUri().normalizeScheme()
        if (alamat.scheme !in SKEMA_BOLEH) {
            beriKabar(tidakBisaDibuka)
            return
        }
        try {
            konteks.startActivity(Intent(Intent.ACTION_VIEW, alamat).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            beriKabar(tidakBisaDibuka)
        } catch (_: SecurityException) {
            beriKabar(tidakBisaDibuka)
        }
    }

    fun hapus(s: Simpanan) {
        daftar = daftar?.minus(s)
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { kunci.withLock { withContext(Dispatchers.IO) { gudang.hapusSimpanan(s.id) } } }
        }
        beriKabarBatal(dihapus) {
            withContext(NonCancellable) { kunci.withLock { withContext(Dispatchers.IO) { gudang.pulihkanSimpanan(s) } } }
            daftar = withContext(Dispatchers.IO) { gudang.simpanan() }
        }
    }

    val d = daftar ?: return
    if (d.isEmpty()) {
        SimpananKosong()
    } else {
        val bentuk = RoundedCornerShape(18.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(bentuk)
                .background(WarnaDapur.Putih)
                .border(1.dp, WarnaDapur.GarisLembut, bentuk),
        ) {
            d.forEachIndexed { i, s ->
                if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                BarisSimpanan(s, onBuka = { buka(s) }, onHapus = { hapus(s) })
            }
        }
        TombolGaris(
            teks = stringResource(R.string.cara_menambah_simpanan),
            onClick = { cara = true },
            ikon = R.drawable.ikon_bagikan,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (cara) LembarCaraSimpan(onTutup = { cara = false })
}

private val SKEMA_BOLEH = setOf("http", "https")

@Composable
private fun BarisSimpanan(simpanan: Simpanan, onBuka: () -> Unit, onHapus: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .testTag(TAG_BARIS_SIMPANAN)
            .clickable(role = Role.Button, onClick = onBuka)
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_simpanan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = simpanan.judul,
                style = HurufDapur.namaMasakan,
                color = WarnaDapur.ArangLogo,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = judulSimpanan(null, null, simpanan.tautan), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
        }
        IconButton(onClick = onHapus, modifier = Modifier.size(48.dp)) {
            Icon(
                painter = painterResource(R.drawable.ikon_hapus),
                contentDescription = stringResource(R.string.hapus_simpanan, simpanan.judul),
                tint = WarnaDapur.TeksRedup,
            )
        }
    }
}

/** 46-Simpanan-Kosong. */
@Composable
private fun SimpananKosong() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(modifier = Modifier.size(112.dp).background(WarnaDapur.LatarTerpilih, CircleShape), contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(R.drawable.ikon_simpanan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci, modifier = Modifier.size(52.dp))
        }
        Text(
            text = stringResource(R.string.simpanan_kosong),
            style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.simpanan_kosong_keterangan),
            style = HurufDapur.isi,
            color = WarnaDapur.TeksRedup,
            textAlign = TextAlign.Center,
        )
        LangkahCaraSimpan()
    }
}

/** Tiga langkah menyimpan dari YouTube atau TikTok lewat tombol Bagikan. */
@Composable
private fun LangkahCaraSimpan() {
    val langkah = listOf(
        AnnotatedString(stringResource(R.string.cara_simpan_1)),
        teksTebal(R.string.cara_simpan_2, stringResource(R.string.kata_bagikan)),
        teksTebal(R.string.cara_simpan_3, stringResource(R.string.nama_aplikasi)),
    )
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        langkah.forEachIndexed { i, isi ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Paling kecil 36dp dan ikut membesar bersama huruf (MT-6).
                Box(
                    modifier = Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp).background(WarnaDapur.KuningLogo, CircleShape).padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "${i + 1}", style = HurufDapur.tombol.copy(fontSize = 19.sp), color = WarnaDapur.ArangTetap)
                }
                Text(text = isi, style = HurufDapur.isi.copy(fontSize = 18.sp, lineHeight = 24.sp), color = WarnaDapur.ArangLogo, modifier = Modifier.weight(1f))
            }
        }
    }
}

/** String [id] dengan satu isian %1$s yang ditulis tebal. */
@Composable
private fun teksTebal(id: Int, tebal: String): AnnotatedString {
    val penanda = "\u0000"
    val bagian = stringResource(id, penanda).split(penanda)
    return buildAnnotatedString {
        append(bagian.first())
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(tebal) }
        bagian.drop(1).forEach { append(it) }
    }
}

/** Lembar "Cara menambah simpanan" dari tombol di bawah daftar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarCaraSimpan(onTutup: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = WarnaDapur.LatarLayar,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.cara_menambah_simpanan),
                    style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            LangkahCaraSimpan()
            TombolUtama(teks = stringResource(R.string.mengerti), ikon = null, onClick = onTutup, modifier = Modifier.fillMaxWidth())
        }
    }
}
