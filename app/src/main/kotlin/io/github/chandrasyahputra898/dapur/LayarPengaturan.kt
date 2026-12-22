package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.tulisBulanTahun
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Isi tab Pengaturan sementara (60-Pengaturan): baris Selera keluarga dengan jumlah tanda dan baris
 * Harga bahan dengan tanggal datanya, lalu bagian Pengingat (tugas 77). Isian lainnya menyusul di tugas 78.
 */
@Composable
internal fun IsiPengaturan(
    konten: KontenBawaan,
    gudang: GudangDapur,
    bukaSeleraKeluarga: () -> Unit,
    bukaHargaBahan: () -> Unit,
    izinDitolak: Boolean,
    ubahIzinDitolak: (Boolean) -> Unit,
) {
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
        BarisPengaturan(
            ikon = R.drawable.ikon_tidak_doyan,
            judul = stringResource(R.string.selera_keluarga),
            keterangan = jumlah?.let { n ->
                if (n == 0) stringResource(R.string.belum_ada_ditandai) else pluralStringResource(R.plurals.jumlah_ditandai, n, n)
            },
            onClick = bukaSeleraKeluarga,
        )
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        BarisPengaturan(
            ikon = R.drawable.ikon_belanja,
            judul = stringResource(R.string.harga_bahan),
            keterangan = konten.tanggalHarga?.let { stringResource(R.string.harga_wilayah, tulisBulanTahun(it)) },
            onClick = bukaHargaBahan,
        )
    }
    BagianPengingat(gudang = gudang, izinDitolak = izinDitolak, ubahIzinDitolak = ubahIzinDitolak)
    Text(text = stringResource(R.string.isi_tab_menyusul), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
}

/** Satu baris Pengaturan: ikon, judul, keterangan kecil, dan panah. */
@Composable
private fun BarisPengaturan(ikon: Int, judul: String, keterangan: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(ikon), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = judul, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
            keterangan?.let { Text(text = it, style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup) }
        }
        Icon(painter = painterResource(R.drawable.ikon_lanjut), contentDescription = null, tint = WarnaDapur.TeksRedup)
    }
}
