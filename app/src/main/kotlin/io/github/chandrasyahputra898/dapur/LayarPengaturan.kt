package io.github.chandrasyahputra898.dapur

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.tulisBulanTahun
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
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
 * Isi tab Pengaturan (60-Pengaturan): keluarga dan belanja, pengingat, dan aplikasi. Semua isian bisa
 * diubah kapan saja (AT-1); uang dan anggota langsung menyusun ulang pilihan Hari Ini (HI-19). Beli dan
 * aktivasi membuka 53-Beli-Aktivasi. Hapus semua data saya bertanya dulu (62-Hapus-Data, AT-2).
 */
@Composable
internal fun IsiPengaturan(
    konten: KontenBawaan,
    gudang: GudangDapur,
    uangBelanja: Int,
    anggota: Int,
    onUangBerubah: (Int) -> Unit,
    onAnggotaBerubah: (Int) -> Unit,
    simpananPengaturan: Mutex,
    beriKabar: (String) -> Unit,
    bukaSeleraKeluarga: () -> Unit,
    bukaHargaBahan: () -> Unit,
    bukaKebijakanPrivasi: () -> Unit,
    izinDitolak: Boolean,
    ubahIzinDitolak: (Boolean) -> Unit,
    hapusSemuaData: () -> Unit,
    hak: HakPakai,
    bukaBeli: () -> Unit,
) {
    val konteks = LocalContext.current
    val tanggal = ingatHariIni()
    var jumlah by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        jumlah = withContext(Dispatchers.IO) { gudang.tidakDoyan(konten) }.let { it.masakan.size + it.bahan.size }
    }
    var ubahUang by rememberSaveable { mutableStateOf(false) }
    var tanyaHapus by rememberSaveable { mutableStateOf(false) }
    val lingkup = rememberCoroutineScope()
    // Perubahan disimpan berurutan dan tetap selesai walaupun ibu langsung pindah tab; Hari Ini menunggu
    // kunci yang sama sebelum membaca pilihan, jadi selalu melihat pilihan yang sudah disusun ulang.
    fun simpan(blok: suspend () -> Unit) {
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { simpananPengaturan.withLock { withContext(Dispatchers.IO) { blok() } } }
        }
    }

    JudulBagianPengaturan(stringResource(R.string.keluarga_dan_belanja))
    KartuPengaturan {
        BarisPengaturan(
            ikon = R.drawable.ikon_label_harga,
            judul = stringResource(R.string.uang_belanja_sehari),
            keterangan = tulisRupiah(uangBelanja),
            onClick = { ubahUang = true },
        )
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        BarisAnggota(anggota) { baru ->
            onAnggotaBerubah(baru)
            simpan { gudang.ubahAnggota(baru, tanggal, konten) }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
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
    JudulBagianPengaturan(stringResource(R.string.bagian_aplikasi))
    KartuPengaturan {
        // 60-Pengaturan: Beli dan aktivasi dengan sisa masa gratis atau keadaan aktivasinya.
        BarisPengaturan(
            ikon = R.drawable.ikon_kunci,
            judul = stringResource(R.string.beli_dan_aktivasi),
            keterangan = when (hak) {
                is HakPakai.Gratis -> pluralStringResource(R.plurals.sisa_gratis, hak.sisaHari, hak.sisaHari)
                HakPakai.Habis -> stringResource(R.string.masa_gratis_selesai)
                HakPakai.Aktif -> stringResource(R.string.sudah_aktif)
            },
            onClick = bukaBeli,
        )
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        // PS-6 (60-Pengaturan): versi, tanggal data harga, dan Cek versi baru yang membuka lynk.id.
        val cekVersiBaru = ingatBukaHalamanBeli()
        BarisPengaturan(
            ikon = R.drawable.ikon_versi,
            judul = stringResource(R.string.cek_versi_baru),
            keterangan = konten.tanggalHarga?.let { stringResource(R.string.versi_dan_harga, BuildConfig.VERSION_NAME, tulisBulanTahun(it)) }
                ?: stringResource(R.string.versi_saja, BuildConfig.VERSION_NAME),
            onClick = cekVersiBaru,
        )
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        BarisPengaturan(
            ikon = R.drawable.ikon_info,
            judul = stringResource(R.string.hubungi_bantuan),
            keterangan = InfoRilis.KONTAK_BANTUAN,
            onClick = { hubungiBantuan(konteks, beriKabar) },
        )
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        BarisPengaturan(ikon = R.drawable.ikon_resep, judul = stringResource(R.string.kebijakan_privasi), keterangan = null, onClick = bukaKebijakanPrivasi)
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        BarisPengaturan(
            ikon = R.drawable.ikon_hapus,
            judul = stringResource(R.string.hapus_semua_data_saya),
            keterangan = null,
            onClick = { tanyaHapus = true },
            warnaJudul = WarnaDapur.CokelatTepiPanci,
        )
    }
    if (tanyaHapus) {
        LembarHapusData(
            onTutup = { tanyaHapus = false },
            onHapus = {
                // Lembar ditutup lebih dulu supaya ketukan kedua tidak menghapus dua kali.
                tanyaHapus = false
                hapusSemuaData()
            },
        )
    }
    if (ubahUang) {
        LembarUbahUang(
            uangSekarang = uangBelanja,
            onTutup = { ubahUang = false },
            onSimpan = { baru ->
                ubahUang = false
                if (baru != uangBelanja) {
                    onUangBerubah(baru)
                    simpan { gudang.ubahUangBelanja(baru, tanggal, konten) }
                }
            },
        )
    }
}

/** AT-2: email ke kontak bantuan; tanpa aplikasi email, alamatnya ditampilkan supaya bisa ditulis sendiri. */
private fun hubungiBantuan(context: Context, beriKabar: (String) -> Unit) {
    if (!kirimEmailBantuan(context, context.getString(R.string.subjek_bantuan, BuildConfig.VERSION_NAME))) {
        beriKabar(context.getString(R.string.tidak_ada_aplikasi_email, InfoRilis.KONTAK_BANTUAN))
    }
}

/** Judul bagian Pengaturan, seperti "Keluarga dan belanja". */
@Composable
internal fun JudulBagianPengaturan(teks: String) {
    Text(
        text = teks,
        style = HurufDapur.namaMasakan,
        color = WarnaDapur.ArangLogo,
        modifier = Modifier.padding(top = 6.dp).semantics { heading() },
    )
}

/** Kartu putih bergaris tipis yang membungkus baris-baris satu bagian. */
@Composable
internal fun KartuPengaturan(isi: @Composable ColumnScope.() -> Unit) {
    val bentuk = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(WarnaDapur.Putih)
            .border(1.dp, WarnaDapur.GarisLembut, bentuk),
        content = isi,
    )
}

/** Masak untuk: kurang dan tambah orang langsung di barisnya (60-Pengaturan). */
@Composable
private fun BarisAnggota(anggota: Int, onUbah: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_orang), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Text(
            text = stringResource(R.string.masak_untuk),
            style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold),
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.weight(1f),
        )
        PenghitungOrang(anggota = anggota, onUbah = onUbah)
    }
}

/** Satu baris Pengaturan: ikon, judul, keterangan kecil, dan panah kalau bisa diketuk. */
@Composable
private fun BarisPengaturan(
    ikon: Int,
    judul: String,
    keterangan: String?,
    onClick: (() -> Unit)?,
    warnaJudul: Color = WarnaDapur.ArangLogo,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics(mergeDescendants = true) { })
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(ikon), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = judul, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = warnaJudul)
            keterangan?.let { Text(text = it, style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup) }
        }
        if (onClick != null) Icon(painter = painterResource(R.drawable.ikon_lanjut), contentDescription = null, tint = WarnaDapur.TeksRedup)
    }
}
