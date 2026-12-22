package io.github.chandrasyahputra898.dapur

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import java.util.Locale
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BarisBelanja
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.inti.teksKirim
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Tanda setiap baris bahan di Daftar Belanja, untuk tes. */
internal const val TAG_BARIS_DAFTAR = "baris_daftar"

/**
 * 04-Daftar-Belanja, 30-Belanja-Sebagian-Ada, dan 31-Belanja-Semua-Ada (PRD 5.5): bahan per
 * kelompok yang bisa dicentang saat dibeli (DB-4), Sudah ada dan Cek di rumah (DB-3), lalu
 * perkiraan dan Kirim ke menu bagikan Android (DB-5). Setiap bahan punya tombol Betulkan harga
 * (32-Betulkan-Harga, HG-2); setelah disimpan, daftar dan perkiraannya dihitung ulang.
 */
@Composable
internal fun LayarDaftarBelanja(
    detail: DetailTerbuka,
    konten: KontenBawaan,
    gudang: GudangDapur,
    onKembali: () -> Unit,
) {
    // Naik setiap kali harga dibetulkan, supaya daftar dan perkiraannya dihitung ulang.
    var versiHarga by remember(detail) { mutableIntStateOf(0) }
    val daftar by produceState<DaftarBelanja?>(initialValue = null, detail, versiHarga) {
        value = withContext(Dispatchers.IO) { gudang.rincianBelanja(detail.tanggal, konten, detail.menu) }
    }
    var dibetulkan by rememberSaveable { mutableStateOf<String?>(null) }
    var hargaIbu by remember(detail) { mutableStateOf<Map<BahanId, Int>>(emptyMap()) }
    LaunchedEffect(detail, versiHarga) { hargaIbu = withContext(Dispatchers.IO) { gudang.hargaIbu(konten) } }
    // null sampai dimuat: baris baru tampil setelah centang tersimpan terbaca, supaya ketukan pertama tidak tertimpa.
    var centang by remember(detail) { mutableStateOf<Set<BahanId>?>(null) }
    LaunchedEffect(detail) {
        centang = withContext(Dispatchers.IO) { gudang.centangBelanja(detail.tanggal, konten) }
    }
    val lingkup = rememberCoroutineScope()
    // Satu per satu, supaya ketukan cepat tersimpan dalam urutan yang sama dengan tampilannya. Penyimpanan
    // tetap diselesaikan walau ibu langsung menutup layar setelah mengetuk.
    val kunci = remember { Mutex() }
    val ubahCentang: (BahanId, Boolean) -> Unit = { bahan, dicentang ->
        val lama = centang.orEmpty()
        centang = if (dicentang) lama + bahan else lama - bahan
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) {
                kunci.withLock { withContext(Dispatchers.IO) { gudang.ubahCentang(detail.tanggal, bahan, dicentang) } }
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        KepalaKembali(judul = stringResource(R.string.daftar_belanja), onKembali = onKembali)
        val d = daftar ?: return@Column
        val sudah = centang ?: return@Column
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = d.menu.joinToString(" + "),
                    style = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = WarnaDapur.ArangLogo,
                )
                Text(
                    text = pluralStringResource(R.plurals.untuk_orang_maju, d.anggota, d.anggota, teksMaju(d, sudah)),
                    style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
                    color = WarnaDapur.TeksRedup,
                )
            }
            if (d.semuaSudahAda) SemuaSudahAda()
            KelompokBelanja(d.barang, sudah, ubahCentang, betulkan = { dibetulkan = it.nilai })
            BahanDiRumah(d)
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (d.semuaSudahAda) {
                // Resep disambung di tahap 3; sementara kembali ke menu hari ini.
                TombolUtama(teks = stringResource(R.string.buka_resepnya), ikon = R.drawable.ikon_resep, onClick = onKembali)
            } else {
                val tebal = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(TAG_PERKIRAAN).semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(text = stringResource(R.string.perkiraan), style = tebal, color = WarnaDapur.ArangLogo, modifier = Modifier.weight(1f))
                    Text(text = tampilkanBiaya(d.biaya), style = tebal, color = WarnaDapur.ArangLogo, softWrap = false)
                }
                val kirim = ingatKirimTeks(judul = stringResource(R.string.kirim_daftar_belanja))
                TombolUtama(teks = stringResource(R.string.kirim_daftar_belanja), ikon = R.drawable.ikon_bagikan, onClick = { kirim(d.teksKirim()) })
            }
        }
    }
    val b = dibetulkan?.let { id -> konten.konten.bahan.firstOrNull { it.id.nilai == id } }
    if (b != null) {
        fun ubah(harga: Int?) {
            dibetulkan = null
            hargaIbu = if (harga == null) hargaIbu - b.id else hargaIbu + (b.id to harga)
            lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
                withContext(NonCancellable) {
                    kunci.withLock { withContext(Dispatchers.IO) { gudang.ubahHargaIbu(detail.tanggal, konten, b.id, harga) } }
                }
                versiHarga++
            }
        }
        LembarBetulkanHarga(
            bahan = b,
            hargaAwal = konten.harga.harga[b.id],
            hargaIbu = hargaIbu[b.id],
            onTutup = { dibetulkan = null },
            onSimpan = { ubah(it) },
            onKembaliAwal = { ubah(null) },
        )
    }
}

/**
 * Kemajuan belanja: "3 bahan perlu dibeli", "1 dari 3 sudah dibeli", "Semua sudah dibeli", atau
 * "Semua bahan sudah ada". Dipakai di Daftar Belanja dan Menu Sudah Dipilih.
 */
@Composable
internal fun teksMaju(daftar: DaftarBelanja, centang: Set<BahanId>): String {
    val jumlah = daftar.barang.size
    val sudah = daftar.barang.count { it.bahan in centang }
    return when {
        jumlah == 0 -> stringResource(R.string.semua_bahan_sudah_ada)
        sudah == 0 -> pluralStringResource(R.plurals.bahan_perlu_dibeli, jumlah, jumlah)
        sudah == jumlah -> stringResource(R.string.semua_sudah_dibeli)
        else -> pluralStringResource(R.plurals.sudah_dibeli_dari, jumlah, sudah, jumlah)
    }
}

/**
 * DB-5: menu bagikan Android berisi teks biasa. Tidak menyebut paket apa pun, supaya ibu bisa
 * memilih WhatsApp, WhatsApp Business, atau aplikasi lain; tanpa WhatsApp pun menunya tetap
 * terbuka (T-DB-4).
 */
@Composable
private fun ingatKirimTeks(judul: String): (String) -> Unit {
    val konteks = LocalContext.current
    return { teks ->
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, teks)
        }
        try {
            konteks.startActivity(Intent.createChooser(kirim, judul))
        } catch (_: ActivityNotFoundException) {
            // HP tanpa aplikasi berbagi sama sekali: tidak ada yang bisa dibuka, aplikasi tetap jalan.
        }
    }
}

/** 31-Belanja-Semua-Ada: koin bercentang besar dan "Tinggal masak, Bu" (T-DB-3). */
@Composable
private fun SemuaSudahAda() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_terpilih), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(108.dp))
        Text(
            text = stringResource(R.string.semua_ada_tinggal_masak),
            style = HurufDapur.judulLayar.copy(fontSize = 23.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Bahan yang dibeli, dikelompokkan sayur, bumbu segar, lauk, dan lainnya (DB-1). */
@Composable
private fun KelompokBelanja(
    barang: List<BarisBelanja>,
    centang: Set<BahanId>,
    ubahCentang: (BahanId, Boolean) -> Unit,
    betulkan: (BahanId) -> Unit,
) {
    val namaKelompok = stringArrayResource(R.array.kelompok_bahan)
    val bentuk = RoundedCornerShape(18.dp)
    barang.groupBy { it.kelompok }.forEach { (kelompok, isi) ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = namaKelompok[kelompok.ordinal],
                style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold),
                color = WarnaDapur.TeksRedup,
                modifier = Modifier.semantics { heading() },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bentuk)
                    .background(WarnaDapur.Putih)
                    .border(1.dp, WarnaDapur.GarisLembut, bentuk),
            ) {
                isi.forEachIndexed { i, b ->
                    if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                    BarisDicentang(b, dibeli = b.bahan in centang, onUbah = { ubahCentang(b.bahan, it) }, onBetulkan = { betulkan(b.bahan) })
                }
            }
        }
    }
}

/**
 * Satu bahan: ketuk di mana saja pada barisnya untuk mencentang atau melepas (DB-4), atau pensil di
 * kanan untuk membetulkan harganya (HG-2).
 */
@Composable
private fun BarisDicentang(baris: BarisBelanja, dibeli: Boolean, onUbah: (Boolean) -> Unit, onBetulkan: () -> Unit) {
    val coret = if (dibeli) TextDecoration.LineThrough else TextDecoration.None
    val besar = HurufDapur.tombol.copy(textDecoration = coret)
    Row(verticalAlignment = Alignment.CenterVertically) {
        BagianDicentang(baris, dibeli, onUbah, besar, Modifier.weight(1f))
        IconButton(onClick = onBetulkan, modifier = Modifier.size(width = 52.dp, height = 56.dp)) {
            Icon(
                painter = painterResource(R.drawable.ikon_ubah),
                contentDescription = stringResource(R.string.betulkan_harga, baris.nama.lowercase(Locale.ROOT)),
                tint = WarnaDapur.TeksRedup,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun BagianDicentang(baris: BarisBelanja, dibeli: Boolean, onUbah: (Boolean) -> Unit, besar: TextStyle, modifier: Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(TAG_BARIS_DAFTAR)
            .toggleable(value = dibeli, role = Role.Checkbox, onValueChange = onUbah)
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(if (dibeli) R.drawable.ikon_terpilih else R.drawable.ikon_belum_dibeli),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(32.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = baris.nama, style = besar, color = WarnaDapur.ArangLogo, modifier = Modifier.weight(1f))
                Text(text = baris.takaran, style = besar, color = WarnaDapur.ArangLogo, softWrap = false)
            }
            Text(text = tampilkanBiaya(baris.biaya), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
        }
    }
}

/** Kotak krem: "Sudah ada: ..." (bahan di rumah) dan "Cek di rumah: ..." (bumbu dapur), DB-3. */
@Composable
private fun BahanDiRumah(daftar: DaftarBelanja) {
    if (daftar.sudahAda.isEmpty() && daftar.cekDiRumah.isEmpty()) return
    val labelAda = stringResource(R.string.sudah_ada_label)
    val labelCek = stringResource(R.string.cek_di_rumah_label)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KremLogo, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (daftar.sudahAda.isNotEmpty()) BarisLabel(labelAda, daftar.sudahAda, WarnaDapur.HijauSebulan)
        if (daftar.cekDiRumah.isNotEmpty()) BarisLabel(labelCek, daftar.cekDiRumah, WarnaDapur.ArangLogo)
    }
}

@Composable
private fun BarisLabel(label: String, isi: List<String>, warna: Color) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(label) }
            append(" ")
            append(isi.joinToString(", "))
        },
        style = HurufDapur.isi,
        color = warna,
    )
}
