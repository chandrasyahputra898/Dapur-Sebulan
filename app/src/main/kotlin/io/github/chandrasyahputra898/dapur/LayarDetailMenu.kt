package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Tanda setiap baris rincian belanja di Detail Menu, untuk tes. */
internal const val TAG_BARIS_BELANJA = "baris_belanja"

/** Tanda baris perkiraan total di Detail Menu, untuk tes. */
internal const val TAG_PERKIRAAN = "perkiraan"

/** Menu yang sedang dibuka di Detail Menu, untuk pilihan [tanggal]. */
internal data class DetailTerbuka(val menu: Menu, val tanggal: LocalDate)

/** Menyimpan [DetailTerbuka] saat layar dibuat ulang, misalnya HP diputar. */
internal val SimpanDetail = Saver<DetailTerbuka?, String>(
    save = { d -> d?.let { listOf(it.tanggal.toString(), it.menu.lauk.nilai, it.menu.sayur.nilai, it.menu.pelengkap?.nilai.orEmpty()).joinToString("|") } },
    restore = { s ->
        val bagian = s.split("|")
        DetailTerbuka(
            Menu(MasakanId(bagian[1]), MasakanId(bagian[2]), bagian[3].takeIf { it.isNotEmpty() }?.let(::MasakanId)),
            LocalDate.parse(bagian[0]),
        )
    },
)

internal val Menu.masakan: List<MasakanId> get() = listOfNotNull(lauk, sayur, pelengkap)

/**
 * 03-Detail-Menu: masakan dalam menu, rincian belanja dengan harga ibu dan bahan di rumah, dan
 * tombol Masak ini (HI-22). Takaran satuan pasar ditambahkan bersama daftar belanja (tugas 59) dan
 * tombol Resep disambung di tahap 3.
 */
@Composable
internal fun LayarDetailMenu(
    detail: DetailTerbuka,
    konten: KontenBawaan,
    anggota: Int,
    gudang: GudangDapur,
    onKembali: () -> Unit,
    onSudahDimasak: () -> Unit,
    bukaResep: (MasakanId) -> Unit,
) {
    val belanja by produceState<DaftarBelanja?>(initialValue = null, detail) {
        value = withContext(Dispatchers.IO) { gudang.rincianBelanja(detail.tanggal, konten, detail.menu) }
    }
    var sibuk by remember { mutableStateOf(false) }
    val lingkup = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        KepalaKembali(judul = stringResource(R.string.menu_pilihan_ibu), onKembali = onKembali)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FotoBesarMenu(detail.menu, konten)
            DaftarMasakanMenu(detail.menu, konten, bukaResep = bukaResep)
            belanja?.let { RincianBelanja(it, anggota) }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        TombolUtama(
            teks = stringResource(R.string.masak_ini),
            ikon = R.drawable.ikon_masak,
            onClick = {
                if (!sibuk) {
                    sibuk = true
                    lingkup.launch {
                        try {
                            withContext(Dispatchers.IO) { gudang.masakIni(detail.tanggal, detail.menu) }
                            onSudahDimasak()
                        } finally {
                            sibuk = false
                        }
                    }
                }
            },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        )
    }
}

/** Kepala layar lanjutan: tombol Kembali 48dp dan judul layar. */
@Composable
internal fun KepalaKembali(judul: String, onKembali: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 6.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = onKembali, modifier = Modifier.size(48.dp)) {
            Icon(
                painter = painterResource(R.drawable.ikon_kembali),
                contentDescription = stringResource(R.string.kembali),
                tint = WarnaDapur.ArangLogo,
            )
        }
        Text(text = judul, style = HurufDapur.judulLayar, color = WarnaDapur.ArangLogo, modifier = Modifier.semantics { heading() })
    }
}

/** Tombol merah utama selebar layar, 56dp, dengan ikon di kiri teksnya. */
@Composable
internal fun TombolUtama(teks: String, ikon: Int?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = SUDUT,
        colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.PutihTetap),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        if (ikon != null) {
            Icon(painter = painterResource(ikon), contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(text = teks, style = HurufDapur.tombol)
    }
}

/** Foto besar lauk, sayur, dan pelengkap di atas Detail Menu dan Menu Sudah Dipilih. */
@Composable
internal fun FotoBesarMenu(menu: Menu, konten: KontenBawaan) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(WarnaDapur.KremLogo),
    ) {
        FotoMasakan(konten.foto[menu.lauk], 128.dp, Modifier.align(Alignment.TopStart).offset(x = 34.dp, y = 10.dp))
        FotoMasakan(konten.foto[menu.sayur], 104.dp, Modifier.align(Alignment.TopEnd).offset(x = (-42).dp, y = 8.dp))
        menu.pelengkap?.let { FotoMasakan(konten.foto[it], 70.dp, Modifier.align(Alignment.BottomStart).offset(x = 146.dp, y = (-6).dp)) }
    }
}

/**
 * Masakan dalam menu: foto kecil, nama, lama memasak, dan tingkat pedas; [tambahan] di bawahnya.
 * Setiap baris adalah tombol yang membuka resepnya (03-Detail-Menu, 05-Menu-Sudah-Dipilih).
 */
@Composable
internal fun DaftarMasakanMenu(
    menu: Menu,
    konten: KontenBawaan,
    bukaResep: (MasakanId) -> Unit,
    tambahan: @Composable ColumnScope.() -> Unit = {},
) {
    val bentuk = RoundedCornerShape(18.dp)
    val pedas = stringArrayResource(R.array.tingkat_pedas)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(WarnaDapur.Putih)
            .border(1.dp, WarnaDapur.GarisLembut, bentuk),
    ) {
        menu.masakan.forEachIndexed { i, id ->
            if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
            val label = stringResource(R.string.buka_resep, konten.nama(id))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable(role = Role.Button, onClick = { bukaResep(id) })
                    .semantics { contentDescription = label }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FotoMasakan(konten.foto[id], 46.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = konten.nama(id), style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
                    konten.info[id]?.let { info ->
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
                }
                Text(
                    text = stringResource(R.string.tombol_resep),
                    style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold),
                    color = WarnaDapur.CokelatTepiPanci,
                )
            }
        }
        tambahan()
    }
}

/**
 * "Belanja untuk 4 orang": nama bahan dengan takaran satuan pasar dan biayanya, urut DB-1, lalu
 * perkiraan total (HI-5, HI-6, DB-2).
 */
@Composable
private fun RincianBelanja(belanja: DaftarBelanja, anggota: Int) {
    val baris = HurufDapur.isi.copy(fontSize = 18.sp, lineHeight = 24.sp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = pluralStringResource(R.plurals.belanja_untuk_orang, anggota, anggota),
            style = HurufDapur.namaMasakan,
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.semantics { heading() },
        )
        belanja.barang.forEach { b ->
            Row(
                modifier = Modifier.fillMaxWidth().testTag(TAG_BARIS_BELANJA).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${b.nama} ${b.takaran}",
                    style = baris.copy(fontWeight = FontWeight.SemiBold),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f),
                )
                Text(text = tampilkanBiaya(b.biaya), style = baris, color = WarnaDapur.ArangLogo, softWrap = false)
            }
        }
        HorizontalDivider(thickness = 2.dp, color = WarnaDapur.ArangLogo)
        // Di layar sempit dengan huruf besar, harga turun ke baris berikutnya supaya kata tidak terpotong (MT-6).
        FlowRow(
            modifier = Modifier.fillMaxWidth().testTag(TAG_PERKIRAAN).semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val tebal = HurufDapur.namaMasakan
            Text(text = stringResource(R.string.perkiraan), style = tebal, color = WarnaDapur.ArangLogo, modifier = Modifier.padding(end = 10.dp))
            Text(text = tampilkanBiaya(belanja.biaya), style = tebal, color = WarnaDapur.ArangLogo, softWrap = false)
        }
    }
}
