package io.github.chandrasyahputra898.dapur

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.Masakan
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.TidakDoyan
import io.github.chandrasyahputra898.dapur.inti.cariMasakan
import io.github.chandrasyahputra898.dapur.inti.menolak
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Tanda setiap baris di daftar Resep, untuk tes. */
internal const val TAG_BARIS_RESEP = "baris_resep"

/** Tanda setiap baris bahan dan setiap langkah di Detail Resep, untuk tes. */
internal const val TAG_BAHAN_RESEP = "bahan_resep"
internal const val TAG_LANGKAH_RESEP = "langkah_resep"

/**
 * Isi tab Resep (40-Resep, 41-Cari-Resep, 42-Resep-Tidak-Ada): semua resep di konten.db per jenis,
 * dengan pencarian nama yang tidak membedakan huruf besar dan kecil (RS-1). Masakan tidak doyan,
 * termasuk yang memuat bahan tidak doyan, tetap tampil dengan tandanya (T-SK-3). Mengetuk satu
 * resep membuka Detail Resep; keadaan terkunci setelah masa gratis menyusul di tahap 4.
 */
@Composable
internal fun IsiResep(konten: KontenBawaan, gudang: GudangDapur, bukaResep: (MasakanId) -> Unit) {
    var cari by rememberSaveable { mutableStateOf("") }
    var tidakDoyan by remember { mutableStateOf<TidakDoyan?>(null) }
    LaunchedEffect(Unit) { tidakDoyan = withContext(Dispatchers.IO) { gudang.tidakDoyan(konten) } }

    KotakCari(cari = cari, label = stringResource(R.string.cari_nama_masakan), onUbah = { cari = it })
    // Baris tampil setelah tanda tidak doyan terbaca, supaya tandanya tidak muncul belakangan.
    val tanda = tidakDoyan ?: return
    val hasil = cariMasakan(konten.konten.masakan, cari)
    if (hasil.isEmpty()) {
        ResepTidakAda(onLihatSemua = { cari = "" })
        return
    }
    val namaJenis = stringArrayResource(R.array.jenis_masakan)
    val bentuk = RoundedCornerShape(18.dp)
    hasil.groupBy { it.jenis }.toSortedMap().forEach { (jenis, isi) ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = namaJenis[jenis.ordinal],
                style = HurufDapur.namaMasakan,
                color = WarnaDapur.ArangLogo,
                modifier = Modifier.semantics { heading() },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bentuk)
                    .background(WarnaDapur.Putih)
                    .border(1.dp, WarnaDapur.GarisLembut, bentuk),
            ) {
                isi.forEachIndexed { i, m ->
                    if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                    BarisResep(m, konten, tidakDoyan = tanda.menolak(m), onBuka = { bukaResep(m.id) })
                }
            }
        }
    }
}

/** Satu resep: foto, nama, lama masak dan tingkat pedas, dan tanda Tidak doyan kalau ada. */
@Composable
private fun BarisResep(masakan: Masakan, konten: KontenBawaan, tidakDoyan: Boolean, onBuka: () -> Unit) {
    val pedas = stringArrayResource(R.array.tingkat_pedas)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .testTag(TAG_BARIS_RESEP)
            .clickable(role = Role.Button, onClick = onBuka)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FotoMasakan(konten.foto[masakan.id], 58.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = masakan.nama, style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
            konten.info[masakan.id]?.let { info ->
                Text(
                    text = stringResource(
                        R.string.info_masakan,
                        pluralStringResource(R.plurals.menit_masak, info.waktuMenit, info.waktuMenit),
                        pedas[info.pedas.coerceIn(pedas.indices)],
                    ),
                    style = HurufDapur.keterangan,
                    color = WarnaDapur.TeksRedup,
                )
            }
            if (tidakDoyan) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ikon_tidak_doyan),
                        contentDescription = null,
                        tint = WarnaDapur.CokelatTepiPanci,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.tidak_doyan),
                        style = HurufDapur.keterangan.copy(fontWeight = FontWeight.Bold),
                        color = WarnaDapur.CokelatTepiPanci,
                    )
                }
            }
        }
    }
}

/** 42-Resep-Tidak-Ada: tidak ada nama yang cocok, dengan tombol untuk melihat semua resep lagi. */
@Composable
private fun ResepTidakAda(onLihatSemua: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(112.dp).background(WarnaDapur.LatarTerpilih, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painter = painterResource(R.drawable.ikon_cari), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci, modifier = Modifier.size(52.dp))
        }
        Text(
            text = stringResource(R.string.resep_belum_ada),
            style = HurufDapur.namaMasakan.copy(fontSize = 23.sp, lineHeight = 29.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(R.string.coba_nama_pendek), style = HurufDapur.isi, color = WarnaDapur.ArangLogo, textAlign = TextAlign.Center)
        TombolGaris(teks = stringResource(R.string.lihat_semua_resep), onClick = onLihatSemua, modifier = Modifier.fillMaxWidth())
    }
}
