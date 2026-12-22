package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter

/** Jam pengingat seperti di desain: 15.00. */
private val FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm")

/** 16-Tawaran-Pengingat: baris di Hari Ini dengan tombol Mau dan Tutup (PG-1). */
@Composable
internal fun BarisTawaranPengingat(onMau: () -> Unit, onTutup: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TAG_TAWARAN_PENGINGAT)
            .clip(RoundedCornerShape(16.dp))
            .background(WarnaDapur.KuningLembut)
            .padding(start = 14.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_lonceng), contentDescription = null, tint = WarnaDapur.ArangLogo)
        Text(
            text = stringResource(R.string.tawaran_pengingat),
            style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
        )
        TextButton(onClick = onMau, modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 52.dp)) {
            Text(text = stringResource(R.string.mau), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
        }
        IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
            Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
        }
    }
}

/**
 * Bagian Pengingat di Pengaturan (60-Pengaturan, 61-Izin-Ditolak): sakelar Ingatkan tiap sore. Menyalakan
 * meminta izin notifikasi lebih dulu (PG-2); kalau ditolak, sakelar tetap mati dan ada petunjuk dengan
 * tombol Buka pengaturan HP. [izinDitolak] dipegang kerangka supaya petunjuk dari Hari Ini ikut tampil.
 */
@Composable
internal fun BagianPengingat(gudang: GudangDapur, izinDitolak: Boolean, ubahIzinDitolak: (Boolean) -> Unit) {
    val konteks = LocalContext.current
    var atur by remember { mutableStateOf<Pengaturan?>(null) }
    LaunchedEffect(Unit) { atur = withContext(Dispatchers.IO) { gudang.pengaturan() } }
    // Ibu bisa membuka izin di pengaturan HP lalu kembali: diperiksa lagi setiap layar tampil.
    var izinAda by remember { mutableStateOf(izinNotifikasiAda(konteks)) }
    LifecycleResumeEffect(konteks) {
        izinAda = izinNotifikasiAda(konteks)
        onPauseOrDispose { }
    }
    val lingkup = rememberCoroutineScope()
    // Ketukan beruntun disimpan berurutan, dan tetap tersimpan walaupun ibu langsung pindah tab.
    val kunci = remember { Mutex() }
    fun ubah(aktif: Boolean) {
        atur = atur?.copy(pengingatAktif = aktif)
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            kunci.withLock { withContext(NonCancellable + Dispatchers.IO) { gudang.aturPengingat(aktif) } }
        }
    }
    val nyalakan = ingatMintaIzinNotifikasi { boleh ->
        izinAda = izinNotifikasiAda(konteks)
        ubahIzinDitolak(!boleh)
        if (boleh) ubah(true)
    }
    val aktif = atur?.pengingatAktif == true
    Text(
        text = stringResource(R.string.judul_pengingat),
        style = HurufDapur.namaMasakan,
        color = WarnaDapur.ArangLogo,
        modifier = Modifier.semantics { heading() },
    )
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
                .heightIn(min = 70.dp)
                .toggleable(value = aktif, enabled = atur != null, role = Role.Switch, onValueChange = { if (it) nyalakan() else ubah(false) })
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Icon(painter = painterResource(R.drawable.ikon_lonceng), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.ingatkan_tiap_sore), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
                Text(
                    text = atur?.takeIf { aktif }?.let { stringResource(R.string.pengingat_setiap_hari, it.jamPengingat.format(FORMAT_JAM)) }
                        ?: stringResource(R.string.pengingat_mati),
                    style = HurufDapur.keterangan,
                    color = WarnaDapur.TeksRedup,
                )
            }
            Switch(
                checked = aktif,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WarnaDapur.Putih,
                    checkedTrackColor = WarnaDapur.HijauLogo,
                    checkedBorderColor = WarnaDapur.HijauLogo,
                    uncheckedThumbColor = WarnaDapur.Putih,
                    uncheckedTrackColor = WarnaDapur.GarisTegas,
                    uncheckedBorderColor = WarnaDapur.GarisTegas,
                ),
            )
        }
        if (!izinAda && (izinDitolak || aktif)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarnaDapur.KuningLembut)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = stringResource(R.string.izin_notifikasi_belum), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
                TombolGaris(
                    teks = stringResource(R.string.buka_pengaturan_hp),
                    ikon = R.drawable.ikon_hp,
                    onClick = { bukaPengaturanNotifikasi(konteks) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                )
            }
        }
    }
}
