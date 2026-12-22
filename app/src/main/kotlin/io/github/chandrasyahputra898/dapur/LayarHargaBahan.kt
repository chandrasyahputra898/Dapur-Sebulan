package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.Bahan
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.Biaya
import io.github.chandrasyahputra898.dapur.inti.Harga
import io.github.chandrasyahputra898.dapur.inti.hargaIbuSah
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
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
import java.util.Locale

/** Tanda setiap baris bahan di Harga Bahan, untuk tes. */
internal const val TAG_BARIS_HARGA = "baris_harga"

/** Angka terpanjang yang bisa diketik: satu digit lebih dari batas atas, supaya pesan "paling banyak" bisa muncul. */
private val PANJANG_HARGA_MAKS = AngkaTetap.HARGA_IBU_MAKS.toString().length + 1

/** Nama bahan di tengah kalimat: "Harga tempe", "Betulkan harga cabai merah". */
internal fun Bahan.namaKecil(): String = nama.lowercase(Locale.ROOT)

/**
 * Harga Bahan (33-Harga-Bahan) dari Pengaturan: perkiraan harga per satuan pasar untuk semua bahan
 * selain bumbu dapur (HG-1), dengan tanggal datanya (HG-5). Mengetuk satu bahan membuka lembar
 * Betulkan Harga (HG-2); harga dari ibu ditandai dan dipakai di pilihan Hari Ini (HG-4, HI-19).
 */
@Composable
internal fun LayarHargaBahan(konten: KontenBawaan, gudang: GudangDapur, onKembali: () -> Unit) {
    val tanggal = ingatHariIni()
    var hargaIbu by remember { mutableStateOf<Map<BahanId, Int>?>(null) }
    LaunchedEffect(Unit) { hargaIbu = withContext(Dispatchers.IO) { gudang.hargaIbu(konten) } }
    var dibetulkan by rememberSaveable { mutableStateOf<String?>(null) }
    val lingkup = rememberCoroutineScope()
    // Simpanan dijalankan berurutan dan tetap selesai walaupun layar sudah ditutup.
    val kunci = remember { Mutex() }

    fun ubah(bahan: BahanId, harga: Int?) {
        val lama = hargaIbu.orEmpty()
        hargaIbu = if (harga == null) lama - bahan else lama + (bahan to harga)
        dibetulkan = null
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { kunci.withLock { withContext(Dispatchers.IO) { gudang.ubahHargaIbu(tanggal, konten, bahan, harga) } } }
        }
    }

    // Kembali setelah semua perubahan tersimpan, supaya Hari Ini membaca pilihan yang sudah dihitung ulang.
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
        KepalaKembali(judul = stringResource(R.string.harga_bahan), onKembali = ::selesai)
        val ibu = hargaIbu ?: return@Column
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            konten.tanggalHarga?.let {
                Text(text = stringResource(R.string.harga_bahan_keterangan, tulisBulanTahun(it)), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
            }
            val namaKelompok = stringArrayResource(R.array.kelompok_bahan)
            val bentuk = RoundedCornerShape(18.dp)
            konten.konten.bahan.filter { !it.bumbuDapur }.sortedBy { it.kelompok.ordinal }.groupBy { it.kelompok }.forEach { (kelompok, isi) ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = namaKelompok[kelompok.ordinal],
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
                        isi.forEachIndexed { i, b ->
                            if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                            BarisHarga(b, konten.harga.harga[b.id], ibu[b.id]) { dibetulkan = b.id.nilai }
                        }
                    }
                }
            }
        }
    }

    val b = dibetulkan?.let { id -> konten.konten.bahan.firstOrNull { it.id.nilai == id } }
    if (b != null) {
        LembarBetulkanHarga(
            bahan = b,
            hargaAwal = konten.harga.harga[b.id],
            hargaIbu = hargaIbu?.get(b.id),
            onTutup = { dibetulkan = null },
            onSimpan = { ubah(b.id, it) },
            onKembaliAwal = { ubah(b.id, null) },
        )
    }
}

/** Satu bahan: nama, satuan pasar, dan harganya; harga dari ibu diberi keterangan hijau. */
@Composable
private fun BarisHarga(bahan: Bahan, hargaAwal: Harga?, hargaIbu: Int?, onBetulkan: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .testTag(TAG_BARIS_HARGA)
            .clickable(role = Role.Button, onClick = onBetulkan)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = bahan.nama, style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
            Text(text = stringResource(R.string.per_satuan, bahan.satuanPasar), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
        }
        Column(horizontalAlignment = Alignment.End) {
            val tebal = HurufDapur.isi.copy(fontWeight = FontWeight.Bold)
            when {
                hargaIbu != null -> {
                    Text(text = tulisRupiah(hargaIbu), style = tebal, color = WarnaDapur.ArangLogo, softWrap = false)
                    Text(text = stringResource(R.string.harga_dari_ibu), style = HurufDapur.keterangan.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.HijauSebulan)
                }
                hargaAwal != null -> Text(text = tampilkanBiaya(Biaya(hargaAwal.bawah, hargaAwal.atas)), style = tebal, color = WarnaDapur.ArangLogo, softWrap = false)
            }
        }
        Icon(painter = painterResource(R.drawable.ikon_lanjut), contentDescription = null, tint = WarnaDapur.TeksRedup)
    }
}

/**
 * 32-Betulkan-Harga: lembar dari bawah untuk satu bahan. Satu angka per satuan pasar, Rp100 sampai
 * Rp1.000.000 (HG-2, HG-3); Kembali ke harga awal hanya muncul kalau ada harga dari ibu (HG-4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LembarBetulkanHarga(
    bahan: Bahan,
    hargaAwal: Harga?,
    hargaIbu: Int?,
    onTutup: () -> Unit,
    onSimpan: (Int) -> Unit,
    onKembaliAwal: () -> Unit,
) {
    var ketikan by rememberSaveable(bahan.id.nilai) { mutableStateOf(hargaIbu?.toString().orEmpty()) }
    var salah by rememberSaveable(bahan.id.nilai) { mutableStateOf<String?>(null) }
    val pesanKecil = stringResource(R.string.uang_terlalu_kecil, tulisRupiah(AngkaTetap.HARGA_IBU_MIN))
    val pesanBesar = stringResource(R.string.uang_terlalu_besar, tulisRupiah(AngkaTetap.HARGA_IBU_MAKS))
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = WarnaDapur.LatarLayar,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.judul_harga, bahan.namaKecil()),
                    style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            hargaAwal?.let {
                val perkiraan = if (it.bawah == it.atas) tulisRupiah(it.bawah) else "${tulisRupiah(it.bawah)} - ${tulisRupiah(it.atas)}"
                Text(text = stringResource(R.string.perkiraan_kami, perkiraan, bahan.satuanPasar), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
            }
            val label = stringResource(R.string.harga_di_tempat_ibu, bahan.satuanPasar)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = label, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
                OutlinedTextField(
                    value = ketikan,
                    onValueChange = { baru ->
                        ketikan = baru.filter { it in '0'..'9' }.trimStart('0').take(PANJANG_HARGA_MAKS)
                        salah = null
                    },
                    singleLine = true,
                    isError = salah != null,
                    textStyle = HurufDapur.langkahResep.copy(fontWeight = FontWeight.Bold, color = WarnaDapur.ArangLogo),
                    placeholder = { Text(text = "Rp", style = HurufDapur.langkahResep, color = WarnaDapur.TeksRedup) },
                    visualTransformation = TampilanRupiah,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    shape = SUDUT,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = WarnaDapur.Putih,
                        focusedContainerColor = WarnaDapur.Putih,
                        errorContainerColor = WarnaDapur.Putih,
                        unfocusedBorderColor = WarnaDapur.GarisTegas,
                        focusedBorderColor = WarnaDapur.ArangLogo,
                        errorBorderColor = WarnaDapur.CokelatTepiPanci,
                        cursorColor = WarnaDapur.ArangLogo,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .semantics { contentDescription = label },
                )
                salah?.let { PesanSalah(it) }
            }
            Button(
                onClick = {
                    val rupiah = ketikan.toIntOrNull() ?: 0
                    when {
                        hargaIbuSah(rupiah) -> onSimpan(rupiah)
                        rupiah < AngkaTetap.HARGA_IBU_MIN -> salah = pesanKecil
                        else -> salah = pesanBesar
                    }
                },
                shape = SUDUT,
                colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.PutihTetap),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(text = stringResource(R.string.simpan_harga), style = HurufDapur.tombol)
            }
            if (hargaIbu != null) {
                TombolGaris(teks = stringResource(R.string.kembali_harga_awal), onClick = onKembaliAwal, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
