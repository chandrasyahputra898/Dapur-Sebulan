package io.github.chandrasyahputra898.dapur

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import io.github.chandrasyahputra898.dapur.inti.HasilKode
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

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
internal fun KartuBeli(onPunyaKode: (() -> Unit)?) {
    val konteks = LocalContext.current
    var tanpaBrowser by rememberSaveable { mutableStateOf(false) }
    if (tanpaBrowser) JendelaTanpaBrowser(onTutup = { tanpaBrowser = false })
    val onBeli = { if (!bukaHalamanBeli(konteks)) tanpaBrowser = true }
    val bentuk = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(WarnaDapur.Putih)
            .border(1.dp, WarnaDapur.GarisLembut, bentuk)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(text = InfoRilis.HARGA, style = HurufDapur.judulLayar.copy(fontSize = 34.sp, lineHeight = 37.sp), color = WarnaDapur.ArangLogo)
            Text(text = stringResource(R.string.bayar_sekali), style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold), color = WarnaDapur.ArangLogo)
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
 * Layar Beli dan aktivasi (53-Beli-Aktivasi). Untuk sekarang berisi harga dan tombol Beli; manfaat,
 * kolom kode, dan semua keadaannya dibuat di tugas 91.
 */
@Composable
internal fun LayarBeliAktivasi(onKembali: () -> Unit) {
    BackHandler(onBack = onKembali)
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
            KartuBeli(onPunyaKode = null)
        }
    }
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
