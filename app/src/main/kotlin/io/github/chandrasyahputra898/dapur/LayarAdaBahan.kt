package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.BahanTersedia
import io.github.chandrasyahputra898.dapur.inti.KelompokBahan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Tanda setiap tombol pilihan bahan di layar Ada Bahan Apa, untuk tes. */
internal const val TAG_PILIHAN_BAHAN = "pilihan_bahan"

/** Urutan kelompok di layar (BA-2); bumbu segar ditampilkan bersama Lainnya. */
private val KELOMPOK_TAMPIL = listOf(KelompokBahan.SAYUR, KelompokBahan.LAUK, KelompokBahan.LAINNYA)

private fun Bahan.kelompokTampil(): KelompokBahan = if (kelompok == KelompokBahan.BUMBU_SEGAR) KelompokBahan.LAINNYA else kelompok

private val SUDUT_PILIHAN = RoundedCornerShape(25.dp)

/**
 * Ada Bahan Apa (20-Bahan-Kosong, 21-Bahan-Di-Rumah, 22-Bahan-Dijual). Dua bagian terpisah (BA-1),
 * bahan sebagai tombol pilihan per kelompok dengan pencarian nama (BA-2), tanpa bumbu dapur (HI-11).
 * Setiap ketukan langsung disimpan dan pilihan Hari Ini dihitung ulang; Lihat menu kembali ke Hari Ini.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LayarAdaBahan(konten: KontenBawaan, gudang: GudangDapur, onKembali: () -> Unit) {
    val tanggal = ingatHariIni()
    var diRumah by rememberSaveable { mutableStateOf(true) }
    var cari by rememberSaveable { mutableStateOf("") }
    var tersedia by remember(tanggal) { mutableStateOf<BahanTersedia?>(null) }
    LaunchedEffect(tanggal) { tersedia = withContext(Dispatchers.IO) { gudang.bahanTersedia(tanggal, konten) } }
    val pilihan = remember(konten) { konten.konten.bahan.filterNot { it.bumbuDapur } }
    val lingkup = rememberCoroutineScope()
    // Simpanan dijalankan berurutan, dan tetap selesai walaupun layar sudah ditutup.
    val kunci = remember { Mutex() }

    fun ubah(bahan: BahanId, dicentang: Boolean) {
        val t = tersedia ?: return
        val rumah = diRumah
        fun ganti(s: Set<BahanId>) = if (dicentang) s + bahan else s - bahan
        tersedia = if (rumah) t.copy(diRumah = ganti(t.diRumah)) else t.copy(dijual = ganti(t.dijual))
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) {
                kunci.withLock { withContext(Dispatchers.IO) { gudang.ubahTersedia(tanggal, konten, bahan, rumah, dicentang) } }
            }
        }
    }

    // Kembali ke Hari Ini setelah semua centang tersimpan, supaya Hari Ini membaca pilihan yang
    // sudah dihitung ulang (HI-19).
    fun selesai() {
        lingkup.launch {
            kunci.withLock { }
            onKembali()
        }
    }
    BackHandler { selesai() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            // Layar ini menutupi kerangka utama, jadi memberi ruang sendiri untuk status bar dan navigasi.
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        KepalaKembali(judul = stringResource(R.string.ada_bahan_apa), onKembali = ::selesai)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val t = tersedia
            PemilihBagian(diRumah = diRumah, tersedia = t, onPilih = { diRumah = it })
            Text(
                text = stringResource(if (diRumah) R.string.keterangan_di_rumah else R.string.keterangan_dijual),
                style = HurufDapur.isi,
                color = WarnaDapur.ArangLogo,
            )
            KotakCari(cari = cari, label = stringResource(R.string.cari_nama_bahan), onUbah = { cari = it })
            if (t != null) {
                val kata = cari.trim()
                val tampil = pilihan.filter { kata.isEmpty() || it.nama.contains(kata, ignoreCase = true) }
                val tercentang = if (diRumah) t.diRumah else t.dijual
                val namaKelompok = stringArrayResource(R.array.kelompok_bahan)
                if (tampil.isEmpty()) {
                    Text(
                        text = stringResource(R.string.bahan_tidak_ditemukan, kata),
                        style = HurufDapur.isi,
                        color = WarnaDapur.TeksRedup,
                    )
                }
                KELOMPOK_TAMPIL.forEach { k ->
                    val isi = tampil.filter { it.kelompokTampil() == k }
                    if (isi.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = namaKelompok[k.ordinal],
                                style = HurufDapur.namaMasakan,
                                color = WarnaDapur.ArangLogo,
                                modifier = Modifier.semantics { heading() },
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                isi.forEach { b ->
                                    PilihanBahan(nama = b.nama, dicentang = b.id in tercentang, onUbah = { ubah(b.id, it) })
                                }
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        val adaCentang = tersedia?.let { it.diRumah.isNotEmpty() || it.dijual.isNotEmpty() } == true
        Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)) {
            TombolUtama(
                teks = stringResource(if (adaCentang) R.string.lihat_menu_cocok else R.string.lihat_menu),
                ikon = null,
                onClick = ::selesai,
            )
        }
    }
}

/** Dua tombol bagian di kotak krem, masing-masing dengan jumlah centangnya (BA-1). */
@Composable
private fun PemilihBagian(diRumah: Boolean, tersedia: BahanTersedia?, onPilih: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WarnaDapur.KremLogo)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(true to R.string.bagian_di_rumah, false to R.string.bagian_dijual).forEach { (rumah, judul) ->
            val terpilih = rumah == diRumah
            val n = tersedia?.let { if (rumah) it.diRumah.size else it.dijual.size } ?: 0
            val bentuk = RoundedCornerShape(15.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .clip(bentuk)
                    .then(if (terpilih) Modifier.background(WarnaDapur.Putih).border(2.dp, WarnaDapur.CokelatTepiPanci, bentuk) else Modifier)
                    .selectable(selected = terpilih, role = Role.Tab, onClick = { onPilih(rumah) })
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val warna = if (terpilih) WarnaDapur.CokelatTepiPanci else WarnaDapur.TeksRedup
                Text(
                    text = stringResource(judul),
                    style = HurufDapur.tombol.copy(fontSize = 18.sp, lineHeight = 22.sp),
                    color = warna,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (n == 0) stringResource(R.string.belum_ada) else pluralStringResource(R.plurals.jumlah_dicentang, n, n),
                    style = HurufDapur.keterangan.copy(fontWeight = FontWeight.SemiBold),
                    color = warna,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Kotak pencarian berlabel [label], dengan tombol hapus saat terisi (BA-2, RS-1). */
@Composable
internal fun KotakCari(cari: String, label: String, onUbah: (String) -> Unit) {
    val bentuk = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(bentuk)
            .background(WarnaDapur.Putih)
            .border(2.dp, WarnaDapur.GarisTegas, bentuk)
            .padding(start = 14.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = painterResource(R.drawable.ikon_cari), contentDescription = null, tint = WarnaDapur.TeksRedup)
        Box(modifier = Modifier.weight(1f).padding(start = 10.dp), contentAlignment = Alignment.CenterStart) {
            if (cari.isEmpty()) Text(text = label, style = HurufDapur.isi.copy(fontSize = 18.sp), color = WarnaDapur.TeksRedup)
            BasicTextField(
                value = cari,
                onValueChange = onUbah,
                singleLine = true,
                textStyle = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = WarnaDapur.ArangLogo),
                cursorBrush = SolidColor(WarnaDapur.ArangLogo),
                // Area sentuh isian sendiri setinggi 48dp (MT-7), tulisannya di tengah.
                decorationBox = { isian ->
                    Box(modifier = Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) { isian() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = label },
            )
        }
        if (cari.isNotEmpty()) {
            IconButton(onClick = { onUbah("") }, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ikon_tutup),
                    contentDescription = stringResource(R.string.hapus_pencarian),
                    tint = WarnaDapur.ArangLogo,
                )
            }
        }
    }
}

/** Satu bahan sebagai tombol pilihan: satu ketukan mencentang atau melepas. */
@Composable
private fun PilihanBahan(nama: String, dicentang: Boolean, onUbah: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 50.dp)
            .testTag(TAG_PILIHAN_BAHAN)
            .clip(SUDUT_PILIHAN)
            .background(if (dicentang) WarnaDapur.LatarHijauTerpilih else WarnaDapur.Putih)
            .border(2.dp, if (dicentang) WarnaDapur.HijauLogo else WarnaDapur.GarisPilihan, SUDUT_PILIHAN)
            .toggleable(value = dicentang, role = Role.Checkbox, onValueChange = onUbah)
            .padding(horizontal = 15.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (dicentang) {
            Icon(painter = painterResource(R.drawable.ikon_terpilih), contentDescription = null, tint = WarnaDapur.HijauSebulan, modifier = Modifier.size(20.dp))
        }
        Text(
            text = nama,
            style = HurufDapur.tombol.copy(fontSize = 18.sp, lineHeight = 22.sp),
            color = if (dicentang) WarnaDapur.HijauSebulan else WarnaDapur.ArangLogo,
        )
    }
}
