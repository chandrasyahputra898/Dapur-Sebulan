package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val SUDUT_TANDA = RoundedCornerShape(25.dp)

/**
 * Selera Keluarga (26-Selera-Keluarga). Masakan yang ditandai dari kartu bisa dibatalkan, dan bahan
 * apa pun, termasuk bumbu dapur, bisa ditandai atau dilepas dengan satu ketukan (SK-2, HI-7). Setiap
 * perubahan langsung disimpan dan pilihan Hari Ini disusun ulang (HI-19).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LayarSeleraKeluarga(konten: KontenBawaan, gudang: GudangDapur, onKembali: () -> Unit, onLihatMenu: () -> Unit) {
    val tanggal = ingatHariIni()
    var tanda by remember { mutableStateOf<TidakDoyan?>(null) }
    // Urutan tombol bahan ditetapkan sekali saat dibuka: yang sudah ditandai di depan, supaya tombol
    // tidak berpindah tempat saat diketuk.
    var urutanBahan by remember { mutableStateOf<List<Bahan>>(emptyList()) }
    LaunchedEffect(Unit) {
        val t = withContext(Dispatchers.IO) { gudang.tidakDoyan(konten) }
        urutanBahan = konten.konten.bahan.sortedByDescending { it.id in t.bahan }
        tanda = t
    }
    val lingkup = rememberCoroutineScope()
    // Simpanan dijalankan berurutan dan tetap selesai walaupun layar sudah ditutup.
    val kunci = remember { Mutex() }

    fun simpan(blok: suspend () -> Unit) {
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { kunci.withLock { withContext(Dispatchers.IO) { blok() } } }
        }
    }

    // Kembali setelah semua perubahan tersimpan, supaya Hari Ini membaca susunan yang baru.
    fun selesai(lanjut: () -> Unit) {
        lingkup.launch {
            kunci.withLock { }
            lanjut()
        }
    }
    BackHandler { selesai(onKembali) }

    Column(modifier = Modifier.fillMaxSize().background(WarnaDapur.LatarLayar)) {
        KepalaKembali(judul = stringResource(R.string.selera_keluarga), onKembali = { selesai(onKembali) })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(text = stringResource(R.string.selera_keterangan), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
            val t = tanda
            if (t != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Judul(stringResource(R.string.masakan_tidak_doyan))
                    val masakan = konten.konten.masakan.filter { it.id in t.masakan }
                    if (masakan.isEmpty()) {
                        Text(text = stringResource(R.string.belum_ada_masakan_ditandai), style = HurufDapur.isi, color = WarnaDapur.TeksRedup)
                    } else {
                        val bentuk = RoundedCornerShape(18.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(bentuk)
                                .background(WarnaDapur.Putih)
                                .border(1.dp, WarnaDapur.GarisLembut, bentuk),
                        ) {
                            masakan.forEachIndexed { i, m ->
                                if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                                BarisMasakanDitandai(id = m.id, konten = konten) {
                                    tanda = t.copy(masakan = t.masakan - m.id)
                                    simpan { gudang.tandaiTidakDoyan(tanggal, konten, m.id, tandai = false) }
                                }
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Judul(stringResource(R.string.bahan_tidak_doyan))
                    Text(text = stringResource(R.string.bahan_tidak_doyan_keterangan), style = HurufDapur.isi, color = WarnaDapur.TeksRedup)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        urutanBahan.forEach { b ->
                            TandaBahan(nama = b.nama, ditandai = b.id in t.bahan) { tandai ->
                                val sekarang = tanda ?: return@TandaBahan
                                tanda = sekarang.copy(bahan = if (tandai) sekarang.bahan + b.id else sekarang.bahan - b.id)
                                simpan { gudang.tandaiBahanTidakDoyan(tanggal, konten, b.id, tandai) }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)) {
            TombolUtama(teks = stringResource(R.string.lihat_menu_hari_ini), ikon = null, onClick = { selesai(onLihatMenu) })
        }
    }
}

@Composable
private fun Judul(teks: String) {
    Text(text = teks, style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo, modifier = Modifier.semantics { heading() })
}

/** Satu masakan yang ditandai: foto, nama, dan tombol Batalkan. */
@Composable
private fun BarisMasakanDitandai(id: MasakanId, konten: KontenBawaan, onBatalkan: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FotoMasakan(konten.foto[id], 46.dp)
        Text(text = konten.nama(id), style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onBatalkan)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.batalkan), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
        }
    }
}

/** Satu bahan sebagai tombol pilihan: satu ketukan menandai atau melepas. */
@Composable
private fun TandaBahan(nama: String, ditandai: Boolean, onUbah: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 50.dp)
            .testTag(TAG_BAHAN_TIDAK_DOYAN)
            .clip(SUDUT_TANDA)
            .background(if (ditandai) WarnaDapur.LatarTerpilih else WarnaDapur.Putih)
            .border(2.dp, if (ditandai) WarnaDapur.CokelatTepiPanci else WarnaDapur.GarisPilihan, SUDUT_TANDA)
            .toggleable(value = ditandai, role = Role.Checkbox, onValueChange = onUbah)
            .padding(horizontal = 15.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (ditandai) {
            Icon(painter = painterResource(R.drawable.ikon_tidak_doyan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci, modifier = Modifier.size(20.dp))
        }
        Text(
            text = nama,
            style = HurufDapur.tombol.copy(fontSize = 18.sp, lineHeight = 22.sp),
            color = if (ditandai) WarnaDapur.CokelatTepiPanci else WarnaDapur.ArangLogo,
        )
    }
}

/**
 * Isi tab Pengaturan sementara: baris Selera keluarga dengan jumlah tanda (60-Pengaturan). Isian
 * lainnya menyusul di tugas 78.
 */
@Composable
internal fun IsiPengaturan(konten: KontenBawaan, gudang: GudangDapur, bukaSeleraKeluarga: () -> Unit) {
    var jumlah by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        jumlah = withContext(Dispatchers.IO) { gudang.tidakDoyan(konten) }.let { it.masakan.size + it.bahan.size }
    }
    val bentuk = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(WarnaDapur.Putih)
            .border(1.dp, WarnaDapur.GarisLembut, bentuk),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 66.dp)
                .clickable(role = Role.Button, onClick = bukaSeleraKeluarga)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painter = painterResource(R.drawable.ikon_tidak_doyan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.selera_keluarga), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
                jumlah?.let { n ->
                    Text(
                        text = if (n == 0) stringResource(R.string.belum_ada_ditandai) else pluralStringResource(R.plurals.jumlah_ditandai, n, n),
                        style = HurufDapur.keterangan,
                        color = WarnaDapur.TeksRedup,
                    )
                }
            }
            Icon(painter = painterResource(R.drawable.ikon_lanjut), contentDescription = null, tint = WarnaDapur.TeksRedup)
        }
    }
    Text(text = stringResource(R.string.isi_tab_menyusul), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
}

/** Tanda setiap tombol pilihan bahan di Selera Keluarga, untuk tes. */
internal const val TAG_BAHAN_TIDAK_DOYAN = "bahan_tidak_doyan"

/** Tanda setiap baris bahan di Harga Bahan, untuk tes. */
internal const val TAG_BARIS_HARGA = "baris_harga"
