package io.github.chandrasyahputra898.dapur

import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.chandrasyahputra898.dapur.data.FOLDER_FOTO
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.DaftarBelanja
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.HasilPilihan
import io.github.chandrasyahputra898.dapur.inti.IsianUang
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.Menu
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import io.github.chandrasyahputra898.dapur.inti.Pilihan
import io.github.chandrasyahputra898.dapur.inti.bahanDiRumahDipakai
import io.github.chandrasyahputra898.dapur.inti.bolehPilihMenu
import io.github.chandrasyahputra898.dapur.inti.periksaUangBelanja
import io.github.chandrasyahputra898.dapur.inti.tampilSisaGratis
import io.github.chandrasyahputra898.dapur.inti.tampilkanBiaya
import io.github.chandrasyahputra898.dapur.inti.tulisBulanTahun
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import java.time.Duration
import java.time.LocalDate
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Tanda setiap kartu menu di layar Hari Ini, untuk tes. */
internal const val TAG_KARTU_MENU = "kartu_menu"

/** Tombol Tutup baris harga lama di Hari Ini (34-Harga-Lama). */
internal const val TAG_HARGA_LAMA_TUTUP = "harga_lama_tutup"

/** Baris tawaran pengingat di Hari Ini (16-Tawaran-Pengingat). */
internal const val TAG_TAWARAN_PENGINGAT = "tawaran_pengingat"

/**
 * Isi tab Hari Ini di bawah judulnya (02-Hari-Ini): uang belanja dengan tombol Ubah (11-Ubah-Uang),
 * kartu menu untuk tanggal hari ini, dan tombol Ganti pilihan (15-Ganti-Pilihan). Keadaan SEBAGIAN,
 * KURANG, dan HABIS mengikuti PRD 4.5 dan layar 12, 13, dan 14. Tombol Ada bahan apa membuka
 * layar 20-Bahan-Kosong; Tidak doyan membuka 24-Pilih-Tidak-Doyan. Tiga hari terakhir masa gratis ada
 * baris Sisa gratis (50-Sisa-Gratis); setelah habis dan belum aktif, isinya penawaran (51-Gratis-Habis).
 */
@Composable
internal fun IsiHariIni(
    konten: KontenBawaan,
    uangBelanja: Int,
    anggota: Int,
    gudang: GudangDapur,
    onUangBerubah: (Int) -> Unit,
    beriKabar: (String) -> Unit,
    beriKabarBatal: (String, suspend () -> Unit) -> Unit,
    bukaSeleraKeluarga: () -> Unit,
    bukaDetail: (DetailTerbuka) -> Unit,
    bukaBelanja: (DetailTerbuka) -> Unit,
    bukaAdaBahan: () -> Unit,
    bukaResep: (MasakanId) -> Unit,
    onIzinDitolak: () -> Unit,
    simpananPengaturan: Mutex,
    hak: HakPakai,
    bukaBeli: () -> Unit,
    bukaTab: (TabUtama) -> Unit,
) {
    val tanggal = ingatHariIni()
    // 51-Gratis-Habis: menu terakhir yang dipilih, untuk Daftar belanja terakhir. Penawaran digambar
    // setelah terbaca, supaya barisnya tidak muncul belakangan.
    var terakhir by remember { mutableStateOf<MenuDimasak?>(null) }
    var terakhirTerbaca by remember { mutableStateOf(false) }
    var hasil by remember { mutableStateOf<HasilPilihan?>(null) }
    // HI-23: menu yang sudah dipilih hari ini; selama ada, pilihan tidak ditampilkan atau dihitung ulang.
    var dipilih by remember { mutableStateOf<Pilihan?>(null) }
    // Kemajuan belanja menu yang dipilih: isi daftar dan centang hari itu.
    var belanja by remember { mutableStateOf<Pair<DaftarBelanja, Set<BahanId>>?>(null) }
    // Bahan yang dicentang di rumah hari ini, untuk tulisan "Pakai ... di rumah" di kartu (BA-5).
    var diRumah by remember { mutableStateOf<Set<BahanId>>(emptySet()) }
    // Mencegah Ganti atau Simpan diproses dua kali karena ditekan beruntun.
    var sibuk by remember { mutableStateOf(false) }
    var ubahUang by rememberSaveable { mutableStateOf(false) }
    // Isi kartu yang lembar Mana yang tidak doyan-nya terbuka (24-Pilih-Tidak-Doyan).
    var lembarTidakDoyan by rememberSaveable { mutableStateOf<List<String>?>(null) }
    // PG-1: tawaran pengingat (16-Tawaran-Pengingat), hanya pada hari kedua.
    var tawaran by remember { mutableStateOf(false) }
    // PS-7: baris harga lama (34-Harga-Lama) kalau data harga berumur lebih dari 90 hari.
    var hargaLama by remember { mutableStateOf(false) }
    val lingkup = rememberCoroutineScope()
    // MT-2: pembukaan dingin diukur sampai isi Hari Ini (kartu, menu terpilih, atau Gratis Habis) siap.
    ReportDrawnWhen { hasil != null || dipilih != null || terakhirTerbaca }
    val kabarUlang = stringResource(R.string.kabar_ulang_dari_awal)
    LaunchedEffect(tanggal, hak) {
        if (!hak.bolehPilihMenu) {
            terakhir = withContext(Dispatchers.IO) { gudang.menuTerakhir(konten) }
            terakhirTerbaca = true
            withContext(Dispatchers.IO) { gudang.catatHariIniTampil() }
            return@LaunchedEffect
        }
        // Uang atau anggota yang baru diubah di Pengaturan disimpan dulu, baru pilihannya dibaca.
        simpananPengaturan.withLock { }
        val menu = withContext(Dispatchers.IO) { gudang.menuDipilih(tanggal, konten) }
        belanja = menu?.let { p ->
            withContext(Dispatchers.IO) {
                gudang.rincianBelanja(tanggal, konten, Menu(p.lauk, p.sayur, p.pelengkap)) to gudang.centangBelanja(tanggal, konten)
            }
        }
        dipilih = menu
        if (menu == null) {
            // Tawaran pengingat diputuskan bersama pilihan, supaya tidak muncul belakangan dan menggeser kartu.
            // Baris harga lama juga, supaya tidak muncul belakangan.
            val (h, rumah, tawarkan) = withContext(Dispatchers.IO) {
                Triple(gudang.pilihanHariIni(tanggal, konten), gudang.bahanTersedia(tanggal, konten).diRumah, gudang.tawarkanPengingat(tanggal))
            }
            hargaLama = withContext(Dispatchers.IO) { gudang.tampilkanHargaLama(tanggal, konten.tanggalHarga) }
            diRumah = rumah
            tawaran = tawarkan
            hasil = h
        }
        // AW-5: masa gratis dimulai saat Hari Ini pertama kali menampilkan hasil, apa pun statusnya.
        withContext(Dispatchers.IO) { gudang.catatHariIniTampil() }
    }
    val tanggalTerkini by rememberUpdatedState(tanggal)
    /** Menjalankan [blok] untuk tanggal saat ini; hasilnya dibuang kalau tanggal sudah berganti sebelum selesai. */
    fun kerjakan(blok: suspend (LocalDate) -> HasilPilihan) {
        if (sibuk) return
        sibuk = true
        val untuk = tanggal
        lingkup.launch {
            try {
                val baru = blok(untuk)
                if (untuk == tanggalTerkini) hasil = baru
            } finally {
                sibuk = false
            }
        }
    }
    if (!hak.bolehPilihMenu) {
        if (!terakhirTerbaca) return
        IsiGratisHabis(
            onPunyaKode = bukaBeli,
            onBelanjaTerakhir = terakhir?.let { m -> { bukaBelanja(DetailTerbuka(Menu(m.lauk, m.sayur, m.pelengkap), m.tanggal)) } },
            onResepDibuka = { bukaTab(TabUtama.RESEP) },
            onSimpanan = { bukaTab(TabUtama.SIMPANAN) },
        )
        return
    }
    val sisaGratis = (hak as? HakPakai.Gratis)?.takeIf { hak.tampilSisaGratis }?.sisaHari
    dipilih?.let { menu ->
        MenuSudahDipilih(
            pilihan = menu,
            sisaGratis = sisaGratis,
            onLihatSisa = bukaBeli,
            konten = konten,
            belanja = belanja,
            onBukaBelanja = { bukaBelanja(DetailTerbuka(Menu(menu.lauk, menu.sayur, menu.pelengkap), tanggal)) },
            bukaResep = bukaResep,
            onGantiMenu = {
                kerjakan { untuk ->
                    withContext(Dispatchers.IO) { gudang.gantiMenu(untuk) }
                    dipilih = null
                    withContext(Dispatchers.IO) { gudang.pilihanHariIni(untuk, konten) }
                }
            },
        )
        return
    }
    val kabarMenyala = stringResource(R.string.pengingat_menyala)
    val kabarDitolak = stringResource(R.string.izin_ditolak_kabar)
    // Jawaban tetap tersimpan walaupun ibu langsung pindah tab.
    fun simpanTetap(blok: suspend () -> Unit) {
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) { withContext(NonCancellable + Dispatchers.IO) { blok() } }
    }
    fun simpanTawaran(blok: suspend () -> Unit) {
        tawaran = false
        simpanTetap(blok)
    }
    val cekVersiBaru = ingatBukaHalamanBeli()
    val nyalakanPengingat = ingatMintaIzinNotifikasi { boleh ->
        if (boleh) {
            simpanTawaran { gudang.aturPengingat(true) }
            beriKabar(kabarMenyala)
        } else {
            // PG-2: izin ditolak, pengingat tetap mati; petunjuknya ada di Pengaturan.
            simpanTawaran { gudang.tutupTawaranPengingat() }
            onIzinDitolak()
            beriKabar(kabarDitolak)
        }
    }
    val kartu: @Composable (Pilihan) -> Unit = { p ->
        KartuMenu(p, konten, diRumah, onTidakDoyan = { lembarTidakDoyan = listOfNotNull(p.lauk, p.sayur, p.pelengkap).map { it.nilai } }, onPilih = { bukaDetail(DetailTerbuka(Menu(p.lauk, p.sayur, p.pelengkap), tanggal)) })
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        KepalaTab(judul = stringResource(R.string.judul_hari_ini))
        BarisUangBelanja(uangBelanja, anggota, onUbah = { ubahUang = true })
        sisaGratis?.let { BarisSisaGratis(it, onLihat = bukaBeli) }
        konten.tanggalHarga?.takeIf { hargaLama && hasil != null }?.let { harga ->
            BarisHargaLama(
                tanggalHarga = harga,
                onCek = cekVersiBaru,
                onTutup = {
                    hargaLama = false
                    simpanTetap { gudang.tutupHargaLama(tanggal) }
                },
            )
        }
        if (tawaran && hasil != null) {
            BarisTawaranPengingat(onMau = nyalakanPengingat, onTutup = { simpanTawaran { gudang.tutupTawaranPengingat() } })
        }
        when (val h = hasil) {
            is HasilPilihan.Lengkap -> h.pilihan.forEach { kartu(it) }
            is HasilPilihan.Sebagian -> {
                Text(
                    text = stringResource(R.string.pilihan_sedikit),
                    style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
                    color = WarnaDapur.ArangLogo,
                )
                h.pilihan.forEach { kartu(it) }
            }
            is HasilPilihan.Kurang -> {
                KotakUangKurang(h.kekuranganRupiah)
                kartu(h.menu)
            }
            is HasilPilihan.Habis -> SemuaTidakDoyan(h, bukaSeleraKeluarga)
            null -> Unit
        }
        // Ganti pilihan dan Ada bahan apa berdampingan (02-Hari-Ini). HABIS tidak diberi Ganti:
        // menyusun ulang tetap memberi HABIS (14-Semua-Tidak-Doyan).
        if (hasil != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (hasil !is HasilPilihan.Habis) {
                    TombolGaris(
                        teks = stringResource(R.string.ganti_pilihan),
                        ikon = R.drawable.ikon_ganti,
                        onClick = {
                            kerjakan { untuk ->
                                val g = withContext(Dispatchers.IO) { gudang.gantiPilihan(untuk, konten) }
                                if (g.diulang) beriKabar(kabarUlang)
                                g.hasil
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        rapat = true,
                    )
                }
                TombolGaris(
                    teks = stringResource(R.string.ada_bahan_apa),
                    ikon = R.drawable.ikon_bahan,
                    onClick = bukaAdaBahan,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    rapat = true,
                )
            }
        }
    }
    lembarTidakDoyan?.let { isi ->
        val sumber = LocalResources.current
        LembarTidakDoyan(
            masakan = isi.map(::MasakanId),
            konten = konten,
            onTutup = { lembarTidakDoyan = null },
            onPilih = { x ->
                lembarTidakDoyan = null
                kerjakan { untuk ->
                    val h = withContext(Dispatchers.IO) { gudang.tandaiTidakDoyan(untuk, konten, x, tandai = true) }
                    // SK-3: Batalkan mengembalikan tanda dan menyusun ulang lagi (T-SK-2). Dijalankan oleh
                    // kerangka, jadi tetap tersimpan walaupun ibu sudah pindah tab atau sedang menekan Ganti.
                    beriKabarBatal(sumber.getString(R.string.tidak_muncul_lagi, konten.nama(x))) {
                        val kembali = withContext(Dispatchers.IO) { gudang.tandaiTidakDoyan(untuk, konten, x, tandai = false) }
                        if (untuk == tanggalTerkini) hasil = kembali
                    }
                    h
                }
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
                    kerjakan { untuk ->
                        val h = withContext(Dispatchers.IO) { gudang.ubahUangBelanja(baru, untuk, konten) }
                        onUangBerubah(baru)
                        h
                    }
                }
            },
        )
    }
}

/** 11-Ubah-Uang: lembar dari bawah untuk mengganti uang belanja sehari (HI-21). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LembarUbahUang(uangSekarang: Int, onTutup: () -> Unit, onSimpan: (Int) -> Unit) {
    var ketikan by rememberSaveable { mutableStateOf(uangSekarang.toString()) }
    var salah by rememberSaveable { mutableStateOf<String?>(null) }
    val pesanKecil = stringResource(R.string.uang_terlalu_kecil, tulisRupiah(AngkaTetap.UANG_BELANJA_MIN))
    val pesanBesar = stringResource(R.string.uang_terlalu_besar, tulisRupiah(AngkaTetap.UANG_BELANJA_MAKS))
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
                    text = stringResource(R.string.uang_belanja_sehari),
                    style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ikon_tutup),
                        contentDescription = stringResource(R.string.tutup),
                        tint = WarnaDapur.ArangLogo,
                    )
                }
            }
            IsianUangBelanja(
                ketikan = ketikan,
                salah = salah,
                onUbah = { baru ->
                    ketikan = baru
                    salah = null
                },
            )
            Text(text = stringResource(R.string.uang_diingat), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
            Button(
                onClick = {
                    when (val periksa = periksaUangBelanja(ketikan)) {
                        is IsianUang.Sah -> onSimpan(periksa.rupiah)
                        IsianUang.TerlaluKecil -> salah = pesanKecil
                        IsianUang.TerlaluBesar -> salah = pesanBesar
                    }
                },
                shape = SUDUT,
                colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.PutihTetap),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(text = stringResource(R.string.simpan), style = HurufDapur.tombol)
            }
        }
    }
}

/** Tombol putih bergaris tegas (Ubah, Ganti pilihan) sesuai Panduan Gaya. */
@Composable
internal fun TombolGaris(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: Int? = null,
    keterangan: String? = null,
    rapat: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        shape = SUDUT,
        border = BorderStroke(2.dp, WarnaDapur.GarisTegas),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = WarnaDapur.Putih, contentColor = WarnaDapur.ArangLogo),
        // Dua tombol berdampingan memakai jarak dalam yang lebih rapat supaya tulisannya muat.
        contentPadding = PaddingValues(horizontal = if (rapat) 6.dp else 18.dp, vertical = 4.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (keterangan != null) Modifier.semantics { contentDescription = keterangan } else Modifier),
    ) {
        if (ikon != null) {
            Icon(painter = painterResource(ikon), contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = teks, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold))
    }
}

/** 05-Menu-Sudah-Dipilih: menu hari ini, perkiraan belanjanya, dan tombol Ganti menu (HI-23). */
@Composable
private fun MenuSudahDipilih(
    pilihan: Pilihan,
    sisaGratis: Int?,
    onLihatSisa: () -> Unit,
    konten: KontenBawaan,
    belanja: Pair<DaftarBelanja, Set<BahanId>>?,
    onBukaBelanja: () -> Unit,
    bukaResep: (MasakanId) -> Unit,
    onGantiMenu: () -> Unit,
) {
    val menu = Menu(pilihan.lauk, pilihan.sayur, pilihan.pelengkap)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        KepalaTab(judul = stringResource(R.string.judul_menu_siap))
        sisaGratis?.let { BarisSisaGratis(it, onLihat = onLihatSisa) }
        FotoBesarMenu(menu, konten)
        DaftarMasakanMenu(menu, konten, bukaResep = bukaResep) {
            HorizontalDivider(color = WarnaDapur.GarisLembut)
            // MT-6: dengan huruf besar di layar sempit, harga turun ke baris kedua, bukan memotong tulisan.
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val gaya = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold)
                Text(text = stringResource(R.string.perkiraan_belanja), style = gaya, color = WarnaDapur.TeksRedup, modifier = Modifier.padding(end = 8.dp))
                Text(text = tampilkanBiaya(pilihan.biaya), style = gaya, color = WarnaDapur.ArangLogo)
            }
            belanja?.let { (daftar, centang) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(painter = painterResource(R.drawable.ikon_terpilih), contentDescription = null, tint = Color.Unspecified)
                    Text(
                        text = teksMaju(daftar, centang),
                        style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
                        color = WarnaDapur.ArangLogo,
                    )
                }
            }
        }
        TombolUtama(teks = stringResource(R.string.buka_daftar_belanja), ikon = R.drawable.ikon_belanja, onClick = onBukaBelanja)
        TombolGaris(
            teks = stringResource(R.string.ganti_menu),
            ikon = R.drawable.ikon_ganti,
            onClick = onGantiMenu,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        )
    }
}

/** 13-Uang-Kurang: kekurangan dari menu termurah (PRD 4.5). */
@Composable
private fun KotakUangKurang(kekuranganRupiah: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KuningLembut, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.uang_kurang_judul, tulisRupiah(kekuranganRupiah)),
            style = HurufDapur.namaMasakan,
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(R.string.uang_kurang_isi), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
    }
}

/** 14-Semua-Tidak-Doyan: tidak ada lauk atau sayur tersisa setelah HI-7, dengan tombol ke Selera Keluarga. */
@Composable
private fun SemuaTidakDoyan(habis: HasilPilihan.Habis, bukaSeleraKeluarga: () -> Unit) {
    val judul = when {
        habis.laukHabis && habis.sayurHabis -> R.string.habis_lauk_sayur
        habis.laukHabis -> R.string.habis_lauk
        else -> R.string.habis_sayur
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 34.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(112.dp).background(WarnaDapur.LatarTerpilih, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ikon_tidak_doyan),
                contentDescription = null,
                tint = WarnaDapur.CokelatTepiPanci,
                modifier = Modifier.size(52.dp),
            )
        }
        Text(
            text = stringResource(judul),
            style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
            color = WarnaDapur.ArangLogo,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(R.string.habis_isi), style = HurufDapur.isi, color = WarnaDapur.ArangLogo, textAlign = TextAlign.Center)
        Button(
            onClick = bukaSeleraKeluarga,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarnaDapur.MerahLogo, contentColor = WarnaDapur.PutihTetap),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(text = stringResource(R.string.buka_selera_keluarga), style = HurufDapur.tombol)
        }
    }
}

/**
 * Tanggal hari ini menurut HP (HI-24): dibaca ulang setiap kali layar kembali dilihat, dan
 * berganti sendiri pukul 00.00 selama layar terbuka.
 */
@Composable
internal fun ingatHariIni(): LocalDate {
    var tanggal by remember { mutableStateOf(JamDapur.hariIni()) }
    LifecycleResumeEffect(Unit) {
        tanggal = JamDapur.hariIni()
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) {
        while (true) {
            val sisa = Duration.between(JamDapur.sekarang(), JamDapur.hariIni().plusDays(1).atStartOfDay())
            // Lewat satu detik dari tengah malam supaya tanggal pasti sudah berganti.
            delay(sisa.toMillis().coerceAtLeast(0) + SATU_DETIK_MS)
            tanggal = JamDapur.hariIni()
        }
    }
    return tanggal
}

private const val SATU_DETIK_MS = 1_000L

@Composable
private fun BarisUangBelanja(uangBelanja: Int, anggota: Int, onUbah: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarnaDapur.KremLogo, RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ikon_terpilih),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(34.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pluralStringResource(R.plurals.uang_belanja_orang, anggota, anggota),
                style = HurufDapur.keterangan.copy(fontWeight = FontWeight.SemiBold),
                color = WarnaDapur.TeksRedup,
            )
            Text(text = tulisRupiah(uangBelanja), style = HurufDapur.judulLayar, color = WarnaDapur.ArangLogo)
        }
        TombolGaris(teks = stringResource(R.string.ubah), keterangan = stringResource(R.string.ubah_uang_belanja), onClick = onUbah)
    }
}

/**
 * Satu kartu menu: foto, nama masakan, biaya, dan label "Paling hemat" (HI-6, HI-18). Bagian atas
 * dan tombol Pilih menu ini sama-sama membuka Detail Menu; Tidak doyan membuka 24-Pilih-Tidak-Doyan.
 */
@Composable
private fun KartuMenu(pilihan: Pilihan, konten: KontenBawaan, diRumah: Set<BahanId>, onTidakDoyan: () -> Unit, onPilih: () -> Unit) {
    val bentuk = RoundedCornerShape(20.dp)
    val labelPilih = stringResource(R.string.pilih_menu_ini)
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
                .testTag(TAG_KARTU_MENU)
                .clickable(onClickLabel = labelPilih, onClick = onPilih)
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FotoMenu(pilihan, konten)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                listOfNotNull(pilihan.lauk, pilihan.sayur, pilihan.pelengkap).forEach { id ->
                    Text(text = konten.nama(id), style = HurufDapur.namaMasakan, color = WarnaDapur.ArangLogo)
                }
                Text(
                    text = tampilkanBiaya(pilihan.biaya),
                    style = HurufDapur.isi.copy(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
                    color = WarnaDapur.TeksRedup,
                )
                if (pilihan.palingHemat) {
                    Text(
                        text = stringResource(R.string.paling_hemat),
                        style = HurufDapur.keterangan.copy(fontWeight = FontWeight.Bold, lineHeight = 20.sp),
                        color = WarnaDapur.ArangTetap,
                        modifier = Modifier
                            .background(WarnaDapur.KuningLogo, RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 2.dp),
                    )
                }
                val dipakai = remember(pilihan, diRumah) {
                    bahanDiRumahDipakai(listOfNotNull(pilihan.lauk, pilihan.sayur, pilihan.pelengkap), konten.konten, diRumah)
                        .map { it.nama.replaceFirstChar(Char::lowercase) }
                }
                if (dipakai.isNotEmpty()) PakaiDiRumah(gabungDan(dipakai))
            }
        }
        HorizontalDivider(color = WarnaDapur.GarisLembut)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            // SK-1: Tidak doyan di kiri bawah kartu (02-Hari-Ini).
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onTidakDoyan)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(painter = painterResource(R.drawable.ikon_tidak_doyan), contentDescription = null, tint = WarnaDapur.TeksRedup, modifier = Modifier.size(22.dp))
                Text(text = stringResource(R.string.tidak_doyan), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.TeksRedup)
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .background(WarnaDapur.LatarTerpilih)
                    .clickable(role = Role.Button, onClick = onPilih)
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = labelPilih, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
            }
        }
    }
}

/** 24-Pilih-Tidak-Doyan: masakan di satu kartu; satu ketukan menandainya tidak doyan (SK-1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarTidakDoyan(masakan: List<MasakanId>, konten: KontenBawaan, onTutup: () -> Unit, onPilih: (MasakanId) -> Unit) {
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
                    text = stringResource(R.string.mana_tidak_doyan),
                    style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            Text(text = stringResource(R.string.pilih_satu_tidak_doyan), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
            val bentuk = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bentuk)
                    .background(WarnaDapur.Putih)
                    .border(1.dp, WarnaDapur.GarisLembut, bentuk),
            ) {
                masakan.forEachIndexed { i, id ->
                    if (i > 0) HorizontalDivider(color = WarnaDapur.GarisLembut)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .testTag(TAG_PILIH_TIDAK_DOYAN)
                            .clickable(role = Role.Button, onClick = { onPilih(id) })
                            .padding(start = 12.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FotoMasakan(konten.foto[id], 54.dp)
                        Text(
                            text = konten.nama(id),
                            style = HurufDapur.tombol.copy(lineHeight = 24.sp),
                            color = WarnaDapur.ArangLogo,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(painter = painterResource(R.drawable.ikon_tidak_doyan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
                    }
                }
            }
            TombolGaris(teks = stringResource(R.string.tidak_jadi), onClick = onTutup, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
        }
    }
}

/** "Pakai telur dan kangkung di rumah" dengan ikon daun (23-Menu-Pakai-Bahan, BA-5). */
@Composable
private fun PakaiDiRumah(bahan: String) {
    Row(
        modifier = Modifier.padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(painter = painterResource(R.drawable.ikon_daun), contentDescription = null, tint = WarnaDapur.HijauSebulan, modifier = Modifier.size(18.dp))
        Text(
            text = stringResource(R.string.pakai_di_rumah, bahan),
            style = HurufDapur.keterangan.copy(fontWeight = FontWeight.Bold, lineHeight = 20.sp),
            color = WarnaDapur.HijauSebulan,
        )
    }
}

/** "a", "a dan b", atau "a, b, dan c". */
internal fun gabungDan(kata: List<String>): String = when (kata.size) {
    0 -> ""
    1 -> kata[0]
    2 -> "${kata[0]} dan ${kata[1]}"
    else -> kata.dropLast(1).joinToString(", ") + ", dan " + kata.last()
}

/** Foto lauk di kiri atas, sayur di kanan bawah, dan pelengkap di kiri bawah (02-Hari-Ini). */
@Composable
private fun FotoMenu(pilihan: Pilihan, konten: KontenBawaan) {
    Box(modifier = Modifier.size(92.dp, 90.dp)) {
        FotoMasakan(konten.foto[pilihan.lauk], 64.dp, Modifier.align(Alignment.TopStart))
        FotoMasakan(konten.foto[pilihan.sayur], 50.dp, Modifier.align(Alignment.BottomEnd))
        pilihan.pelengkap?.let { FotoMasakan(konten.foto[it], 36.dp, Modifier.align(Alignment.BottomStart).padding(start = 4.dp)) }
    }
}

@Composable
internal fun FotoMasakan(berkas: String?, ukuran: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sisiPx = with(LocalDensity.current) { ukuran.roundToPx() }
    val gambar by produceState<ImageBitmap?>(initialValue = null, berkas, sisiPx) {
        value = berkas?.let { withContext(Dispatchers.IO) { bacaFoto(context, it, sisiPx) } }
    }
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(WarnaDapur.KremLogo)
            .border(2.dp, WarnaDapur.Putih, CircleShape),
    ) {
        gambar?.let { Image(bitmap = it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

/**
 * Foto dari aset, diperkecil saat dibaca supaya sisi pendeknya kira-kira [sisiPx] (foto konten
 * berukuran sampai 800 px, padahal yang tampil hanya puluhan dp). Null kalau tidak terbaca;
 * keberadaan foto sudah diperiksa alat konten saat build (T-KN-2).
 */
private fun bacaFoto(context: Context, berkas: String, sisiPx: Int): ImageBitmap? = runCatching {
    val jalur = "$FOLDER_FOTO/$berkas"
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.assets.open(jalur).use { BitmapFactory.decodeStream(it, null, ukuran) }
    var skala = 1
    while (minOf(ukuran.outWidth, ukuran.outHeight) / (skala * 2) >= sisiPx) skala *= 2
    val pilihan = BitmapFactory.Options().apply { inSampleSize = skala }
    context.assets.open(jalur).use { BitmapFactory.decodeStream(it, null, pilihan) }?.asImageBitmap()
}.getOrNull()

internal fun KontenBawaan.nama(id: MasakanId): String = konten.masakan.first { it.id == id }.nama

/** Tanda setiap masakan di lembar Mana yang tidak doyan, untuk tes. */
internal const val TAG_PILIH_TIDAK_DOYAN = "pilih_tidak_doyan"

/** PS-7 (34-Harga-Lama): data harga sudah lama; Cek versi baru membuka lynk.id, Tutup menyembunyikan 30 hari. */
@Composable
private fun BarisHargaLama(tanggalHarga: LocalDate, onCek: () -> Unit, onTutup: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WarnaDapur.KuningLembut)
            .padding(start = 14.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ikon_label_harga),
            contentDescription = null,
            tint = WarnaDapur.ArangLogo,
            modifier = Modifier.padding(top = 12.dp),
        )
        Column(modifier = Modifier.weight(1f).padding(top = 10.dp)) {
            Text(
                text = stringResource(R.string.harga_terakhir_diperbarui, tulisBulanTahun(tanggalHarga)),
                style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold),
                color = WarnaDapur.ArangLogo,
            )
            TextButton(
                onClick = onCek,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).offset(x = (-8).dp),
            ) {
                Text(text = stringResource(R.string.cek_versi_baru), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
            }
        }
        IconButton(onClick = onTutup, modifier = Modifier.size(48.dp).testTag(TAG_HARGA_LAMA_TUTUP)) {
            Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
        }
    }
}
