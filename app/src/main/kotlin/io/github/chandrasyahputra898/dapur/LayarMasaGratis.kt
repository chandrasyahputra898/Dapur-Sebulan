package io.github.chandrasyahputra898.dapur

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import io.github.chandrasyahputra898.dapur.inti.HasilKode
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Baris kuning lembut dengan ikon, satu kalimat, dan satu tombol teks: Sisa gratis (50-Sisa-Gratis)
 * dan Sebagian resep terkunci (52-Resep-Terkunci). Tidak menghalangi layar (BY-3).
 */
@Composable
internal fun BarisPemberitahuan(ikon: Int, teks: String, aksi: String, onAksi: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WarnaDapur.KuningLembut)
            .padding(start = 14.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painter = painterResource(ikon), contentDescription = null, tint = WarnaDapur.ArangLogo)
        Text(
            text = teks,
            style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
        )
        TextButton(onClick = onAksi, modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 52.dp)) {
            Text(text = aksi, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
        }
    }
}

/** BY-3 dan T-BY-11: sisa masa gratis 3 hari atau kurang; Lihat membuka Beli dan aktivasi. */
@Composable
internal fun BarisSisaGratis(sisaHari: Int, onLihat: () -> Unit) {
    BarisPemberitahuan(
        ikon = R.drawable.ikon_jam,
        teks = pluralStringResource(R.plurals.sisa_gratis, sisaHari, sisaHari),
        aksi = stringResource(R.string.lihat),
        onAksi = onLihat,
    )
}

/**
 * Harga, tombol Beli, dan keterangan harga (51-Gratis-Habis, 53-Beli-Aktivasi). Tulisan harga diambil
 * dari [InfoRilis] (BY-6). [onPunyaKode] kosong kalau kolom kode sudah ada di layar yang sama.
 * Beli membuka halaman lynk.id di browser tanpa pustaka pembayaran (BY-5); tanpa browser, alamatnya
 * ditampilkan dan bisa disalin (T-BY-10).
 */
@Composable
internal fun KartuBeli(onPunyaKode: (() -> Unit)?, lengkap: Boolean = false) {
    val onBeli = ingatBukaHalamanBeli()
    val bentuk = RoundedCornerShape(if (lengkap) 20.dp else 18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .then(
                if (lengkap) {
                    Modifier.background(WarnaDapur.KremLogo)
                } else {
                    Modifier.background(WarnaDapur.Putih).border(1.dp, WarnaDapur.GarisLembut, bentuk)
                },
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(if (lengkap) 14.dp else 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (lengkap) Image(painter = painterResource(R.drawable.logo_dapur), contentDescription = null, modifier = Modifier.size(78.dp, 85.dp))
            Column {
                Text(text = InfoRilis.HARGA, style = HurufDapur.judulLayar.copy(fontSize = 34.sp, lineHeight = 37.sp), color = WarnaDapur.ArangLogo)
                Text(text = stringResource(R.string.bayar_sekali), style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold), color = WarnaDapur.ArangLogo)
            }
        }
        if (lengkap) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                listOf(R.string.manfaat_tiga_pilihan, R.string.manfaat_semua_resep, R.string.manfaat_uang_kembali).forEach { manfaat ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(painter = painterResource(R.drawable.ikon_koin_centang), contentDescription = null, modifier = Modifier.size(28.dp))
                        Text(
                            text = stringResource(manfaat),
                            style = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                            color = WarnaDapur.ArangLogo,
                        )
                    }
                }
            }
        }
        TombolUtama(teks = stringResource(R.string.beli_di_lynk), ikon = R.drawable.ikon_buka_luar, onClick = onBeli)
        if (onPunyaKode != null) {
            TombolGaris(teks = stringResource(R.string.sudah_punya_kode), onClick = onPunyaKode, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
        }
        Text(text = stringResource(R.string.harga_di_halaman_beli), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
    }
}

/**
 * 51-Gratis-Habis: isi Hari Ini setelah masa gratis habis dan belum aktif (PRD 6.2). Tiga pilihan
 * diganti penawaran; yang tetap bisa dibuka ada di bawahnya. Daftar belanja terakhir hanya tampil
 * kalau pernah ada menu yang dipilih.
 */
@Composable
internal fun IsiGratisHabis(
    onPunyaKode: () -> Unit,
    onBelanjaTerakhir: (() -> Unit)?,
    onResepDibuka: () -> Unit,
    onSimpanan: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        KepalaTab(judul = stringResource(R.string.gratis_habis_judul))
        KartuBeli(onPunyaKode = onPunyaKode)
        Text(
            text = stringResource(R.string.tetap_bisa_dibuka),
            style = HurufDapur.namaMasakan,
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.padding(top = 6.dp).semantics { heading() },
        )
        val bentuk = RoundedCornerShape(18.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(bentuk)
                .background(WarnaDapur.Putih)
                .border(1.dp, WarnaDapur.GarisLembut, bentuk),
        ) {
            val baris = listOfNotNull(
                onBelanjaTerakhir?.let { Triple(R.drawable.ikon_belanja, R.string.belanja_terakhir, it) },
                Triple(R.drawable.ikon_resep, R.string.resep_pernah_dibuka, onResepDibuka),
                Triple(R.drawable.ikon_simpanan, R.string.judul_simpanan, onSimpanan),
            )
            baris.forEachIndexed { i, (ikon, teks, onKlik) ->
                if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                BarisTetapBisa(ikon = ikon, teks = stringResource(teks), onKlik = onKlik)
            }
        }
    }
}

@Composable
private fun BarisTetapBisa(ikon: Int, teks: String, onKlik: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(role = Role.Button, onClick = onKlik)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(ikon), contentDescription = null, tint = WarnaDapur.ArangLogo)
        Text(
            text = teks,
            style = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.weight(1f),
        )
        Icon(painter = painterResource(R.drawable.ikon_lanjut), contentDescription = null, tint = WarnaDapur.ArangLogo, modifier = Modifier.size(20.dp))
    }
}

/**
 * Layar Beli dan aktivasi: manfaat, tombol Beli, dan kolom kode (53-Beli-Aktivasi); pesan kode salah,
 * lewat masa, dan tanggal HP dengan tombol Hubungi bantuan (54, 55, 56); setelah aktif, terima kasih
 * dan Minta uang kembali (57-Sudah-Aktif, BY-14). [sudahAktif] dibaca dari hak pakai; [onAktif]
 * dipanggil setelah kode diterima supaya hak pakai dibaca ulang.
 */
@Composable
internal fun LayarBeliAktivasi(
    gudang: GudangDapur,
    sudahAktif: Boolean,
    onKembali: () -> Unit,
    onAktif: () -> Unit,
    onLihatMenu: () -> Unit,
) {
    BackHandler(onBack = onKembali)
    val konteks = LocalContext.current
    // AT-2: tanpa aplikasi email, alamatnya ditampilkan supaya bisa ditulis sendiri.
    var tanpaEmail by rememberSaveable { mutableStateOf(false) }
    val subjekBantuan = stringResource(R.string.subjek_bantuan, BuildConfig.VERSION_NAME)
    val subjekUangKembali = stringResource(R.string.subjek_uang_kembali, BuildConfig.VERSION_NAME)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        KepalaKembali(judul = stringResource(R.string.beli_dan_aktivasi), onKembali = onKembali)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (sudahAktif) {
                IsiSudahAktif(onLihatMenu = onLihatMenu, onMintaUangKembali = { tanpaEmail = !kirimEmailBantuan(konteks, subjekUangKembali) })
            } else {
                KartuBeli(onPunyaKode = null, lengkap = true)
                BagianKode(gudang = gudang, onAktif = onAktif, onHubungiBantuan = { tanpaEmail = !kirimEmailBantuan(konteks, subjekBantuan) })
            }
            if (tanpaEmail) {
                Text(
                    text = stringResource(R.string.tidak_ada_aplikasi_email, InfoRilis.KONTAK_BANTUAN),
                    style = HurufDapur.isi,
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
    }
}

/** Kolom kode, tombol Aktifkan, dan pesan kode yang tidak diterima (53 sampai 56). */
@Composable
private fun BagianKode(gudang: GudangDapur, onAktif: () -> Unit, onHubungiBantuan: () -> Unit) {
    val lingkup = rememberCoroutineScope()
    var masukan by rememberSaveable { mutableStateOf("") }
    var pesan by rememberSaveable { mutableStateOf<Int?>(null) }
    var memeriksa by remember { mutableStateOf(false) }
    val aktifkan: () -> Unit = aktifkan@{
        if (memeriksa) return@aktifkan
        memeriksa = true
        lingkup.launch {
            val hasil = withContext(Dispatchers.IO) { gudang.masukkanKode(masukan) }
            memeriksa = false
            pesan = pesanKode(hasil)
            if (hasil is HasilKode.Diterima) onAktif()
        }
    }
    val label = stringResource(R.string.tempel_kode)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = label, style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
        val garis = if (pesan != null) WarnaDapur.CokelatTepiPanci else WarnaDapur.GarisTegas
        OutlinedTextField(
            value = masukan,
            onValueChange = {
                masukan = it
                pesan = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .semantics { contentDescription = label },
            textStyle = HurufDapur.isi.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            placeholder = {
                Text(
                    text = stringResource(R.string.contoh_kode),
                    style = HurufDapur.isi.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = WarnaDapur.TeksRedup,
                )
            },
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { aktifkan() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WarnaDapur.ArangLogo,
                unfocusedTextColor = WarnaDapur.ArangLogo,
                focusedContainerColor = WarnaDapur.Putih,
                unfocusedContainerColor = WarnaDapur.Putih,
                focusedBorderColor = garis,
                unfocusedBorderColor = garis,
                cursorColor = WarnaDapur.ArangLogo,
            ),
        )
        pesan?.let { id ->
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(painter = painterResource(R.drawable.ikon_info), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci, modifier = Modifier.size(22.dp))
                Text(text = stringResource(id), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
            }
        }
        TombolGaris(teks = stringResource(R.string.aktifkan), onClick = aktifkan, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
        Text(text = stringResource(R.string.boleh_tempel_pesan), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
        if (pesan != null) {
            TombolGaris(teks = stringResource(R.string.hubungi_bantuan), onClick = onHubungiBantuan, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
        }
    }
}

/** 57-Sudah-Aktif: terima kasih, Lihat menu hari ini, bukti beli, dan Minta uang kembali (BY-14). */
@Composable
private fun IsiSudahAktif(onLihatMenu: () -> Unit, onMintaUangKembali: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 26.dp, end = 8.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(painter = painterResource(R.drawable.ikon_koin_centang), contentDescription = null, modifier = Modifier.size(108.dp))
        Text(
            text = stringResource(R.string.sudah_aktif_judul),
            style = HurufDapur.judulLayar.copy(fontSize = 25.sp, lineHeight = 31.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.sudah_aktif_isi),
            style = HurufDapur.isi.copy(fontSize = 18.sp, lineHeight = 25.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
        )
    }
    TombolUtama(teks = stringResource(R.string.lihat_menu_hari_ini), ikon = null, onClick = onLihatMenu)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WarnaDapur.KremLogo)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = stringResource(R.string.simpan_bukti_beli), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
        Text(text = stringResource(R.string.uang_kembali_30_hari), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
        TombolGaris(teks = stringResource(R.string.minta_uang_kembali), onClick = onMintaUangKembali, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
    }
}

/** AT-2 dan BY-14: email ke kontak bantuan dengan [subjek]; false kalau tidak ada aplikasi email. */
internal fun kirimEmailBantuan(konteks: Context, subjek: String): Boolean {
    val email = Intent(Intent.ACTION_SENDTO, "mailto:${InfoRilis.KONTAK_BANTUAN}".toUri()).putExtra(Intent.EXTRA_SUBJECT, subjek)
    return try {
        konteks.startActivity(email)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

/**
 * Aksi yang membuka [InfoRilis.TAUTAN_BELI] di browser (BY-5, PS-6); tanpa browser, alamatnya
 * ditampilkan dan bisa disalin (T-BY-10).
 */
@Composable
internal fun ingatBukaHalamanBeli(): () -> Unit {
    val konteks = LocalContext.current
    var tanpaBrowser by rememberSaveable { mutableStateOf(false) }
    if (tanpaBrowser) JendelaTanpaBrowser(onTutup = { tanpaBrowser = false })
    return { if (!bukaHalamanBeli(konteks)) tanpaBrowser = true }
}

/** BY-5: membuka [InfoRilis.TAUTAN_BELI] di browser; false kalau tidak ada yang bisa membukanya. */
private fun bukaHalamanBeli(konteks: Context): Boolean {
    val buka = Intent(Intent.ACTION_VIEW, InfoRilis.TAUTAN_BELI.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
    return try {
        konteks.startActivity(buka)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

/** T-BY-10: tanpa browser, alamat halaman beli ditampilkan dan bisa disalin. */
@Composable
private fun JendelaTanpaBrowser(onTutup: () -> Unit) {
    val konteks = LocalContext.current
    var disalin by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = WarnaDapur.Putih,
        title = {
            Text(text = stringResource(R.string.tanpa_browser_judul), style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = stringResource(R.string.tanpa_browser_isi), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
                SelectionContainer {
                    Text(
                        text = InfoRilis.TAUTAN_BELI,
                        style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold),
                        color = WarnaDapur.ArangLogo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarnaDapur.KremLogo)
                            .padding(12.dp),
                    )
                }
                if (disalin) {
                    Text(text = stringResource(R.string.alamat_disalin), style = HurufDapur.isi, color = WarnaDapur.HijauSebulan)
                }
            }
        },
        confirmButton = {
            TombolGaris(
                teks = stringResource(R.string.salin_alamat),
                onClick = {
                    val papan = konteks.getSystemService(ClipboardManager::class.java)
                    papan?.setPrimaryClip(ClipData.newPlainText(InfoRilis.TAUTAN_BELI, InfoRilis.TAUTAN_BELI))
                    disalin = true
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onTutup, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(text = stringResource(R.string.tutup), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
            }
        },
    )
}

/** PRD 3 dan 11: pesan untuk kode yang tidak diterima; null kalau kode diterima. */
@StringRes
internal fun pesanKode(hasil: HasilKode): Int? = when (hasil) {
    is HasilKode.Diterima -> null
    HasilKode.Salah -> R.string.kode_salah
    HasilKode.Lewat -> R.string.kode_lewat
    HasilKode.TanggalTerlaluAwal -> R.string.kode_tanggal_hp
}
