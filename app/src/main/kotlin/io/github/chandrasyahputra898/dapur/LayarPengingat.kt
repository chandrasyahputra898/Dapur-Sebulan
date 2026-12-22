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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import java.time.LocalTime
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
    var pilihJam by rememberSaveable { mutableStateOf(false) }
    JudulBagianPengaturan(stringResource(R.string.judul_pengingat))
    KartuPengaturan {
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
                    checkedThumbColor = WarnaDapur.PutihTetap,
                    checkedTrackColor = WarnaDapur.HijauLogo,
                    checkedBorderColor = WarnaDapur.HijauLogo,
                    uncheckedThumbColor = WarnaDapur.PutihTetap,
                    uncheckedTrackColor = WarnaDapur.GarisTegas,
                    uncheckedBorderColor = WarnaDapur.GarisTegas,
                ),
            )
        }
        val sekarang = atur
        if (aktif && sekarang != null) {
            HorizontalDivider(color = WarnaDapur.GarisLembut)
            BarisJamPengingat(jam = sekarang.jamPengingat, onClick = { pilihJam = true })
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
    if (pilihJam) {
        atur?.let { a ->
            LembarJamPengingat(
                jam = a.jamPengingat,
                onTutup = { pilihJam = false },
                onPilih = { jam ->
                    pilihJam = false
                    atur = a.copy(jamPengingat = jam)
                    lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
                        kunci.withLock { withContext(NonCancellable + Dispatchers.IO) { gudang.ubahJamPengingat(jam) } }
                    }
                },
            )
        }
    }
}

/** Jam pengingat di bawah sakelar, hanya selama pengingat menyala (60-Pengaturan). */
@Composable
private fun BarisJamPengingat(jam: LocalTime, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 52.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.jam_pengingat),
            style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.weight(1f),
        )
        Text(text = jam.format(FORMAT_JAM), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
    }
}

/** Pilihan jam pengingat: satu ketukan memilih dan menutup lembar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarJamPengingat(jam: LocalTime, onTutup: () -> Unit, onPilih: (LocalTime) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarnaDapur.LatarLayar,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.jam_pengingat),
                    style = HurufDapur.judulLayar,
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PILIHAN_JAM.forEach { pilihan ->
                    val terpilih = pilihan == jam
                    val bentuk = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(bentuk)
                            .background(if (terpilih) WarnaDapur.LatarTerpilih else WarnaDapur.Putih)
                            .border(if (terpilih) 2.dp else 1.dp, if (terpilih) WarnaDapur.CokelatTepiPanci else WarnaDapur.GarisLembut, bentuk)
                            .selectable(selected = terpilih, role = Role.RadioButton, onClick = { onPilih(pilihan) })
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = terpilih, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = WarnaDapur.CokelatTepiPanci))
                        Text(text = pilihan.format(FORMAT_JAM), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
                    }
                }
            }
        }
    }
}

/** Jam yang bisa dipilih: siang sampai sore, tiap jam (awalnya 15.00, PG-3). */
private val PILIHAN_JAM: List<LocalTime> = (12..18).map { LocalTime.of(it, 0) }
