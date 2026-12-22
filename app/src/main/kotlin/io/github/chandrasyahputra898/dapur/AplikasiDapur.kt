package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.data.HasilSimpan
import io.github.chandrasyahputra898.dapur.data.KontenBawaan
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.ambilTautan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Empat tab utama di navigasi bawah (PRD 3). */
enum class TabUtama(@param:StringRes val label: Int, @param:StringRes val judul: Int, @param:DrawableRes val ikon: Int) {
    HARI_INI(R.string.tab_hari_ini, R.string.judul_hari_ini, R.drawable.ikon_hari_ini),
    RESEP(R.string.tab_resep, R.string.judul_resep, R.drawable.ikon_resep),
    SIMPANAN(R.string.tab_simpanan, R.string.judul_simpanan, R.drawable.ikon_simpanan),
    PENGATURAN(R.string.tab_pengaturan, R.string.judul_pengaturan, R.drawable.ikon_pengaturan),
}

/**
 * Layar Pembuka selama data dimuat, lalu Pertanyaan Awal (sekali saja) atau empat tab utama.
 * Teks [dibagikan] dari menu bagikan Android membuka lembar simpan di atas tahap mana pun,
 * termasuk sebelum Pertanyaan Awal selesai (T-SM-4); [onDibagikanDiterima] dipanggil sekali.
 */
@Composable
fun AplikasiDapur(gudang: GudangDapur, dibagikan: TautanDibagikan? = null, onDibagikanDiterima: () -> Unit = {}) {
    var tahap by remember { mutableStateOf<Tahap>(Tahap.Memuat) }
    val lingkup = rememberCoroutineScope()
    val kabar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableStateOf(TabUtama.HARI_INI) }
    var lembar by rememberSaveable(stateSaver = SimpanDibagikan) { mutableStateOf(null) }
    val tidakAdaTautan = stringResource(R.string.tidak_ada_tautan)
    val tersimpan = stringResource(R.string.tersimpan_di_simpanan)
    val sudahAda = stringResource(R.string.sudah_ada_di_simpanan)
    LaunchedEffect(gudang) {
        val awal = withContext(Dispatchers.IO) { gudang.muat() }
        tahap = awal.pengaturan?.let { Tahap.Utama(awal.konten, it.uangBelanja, it.anggota) } ?: Tahap.Bertanya(awal.konten)
    }
    LaunchedEffect(dibagikan) {
        val d = dibagikan ?: return@LaunchedEffect
        // T-SM-2: tanpa tautan, tidak ada yang disimpan. Kabarnya di lingkup aplikasi, karena
        // onDibagikanDiterima mengosongkan dibagikan dan membatalkan efek ini.
        if (ambilTautan(d.teks) == null) lingkup.launch { kabar.showSnackbar(tidakAdaTautan) } else lembar = d
        onDibagikanDiterima()
    }
    when (val t = tahap) {
        Tahap.Memuat -> LayarPembuka()
        is Tahap.Bertanya -> Box(modifier = Modifier.fillMaxSize()) {
            LayarPertanyaanAwal(
                onSelesai = { uangBelanja, anggota ->
                    lingkup.launch {
                        withContext(Dispatchers.IO) { gudang.simpanJawaban(uangBelanja, anggota) }
                        tahap = Tahap.Utama(t.konten, uangBelanja, anggota)
                    }
                },
            )
            KabarDapur(kabar, Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing))
        }
        is Tahap.Utama -> KerangkaUtama(
            utama = t,
            gudang = gudang,
            kabar = kabar,
            tab = tab,
            ubahTab = { tab = it },
            onUangBerubah = { tahap = t.copy(uangBelanja = it) },
            onAnggotaBerubah = { tahap = t.copy(anggota = it) },
            // T-AT-2: kembali ke Pertanyaan Awal; masa gratis dan aktivasi tetap tersimpan. Tanpa kabar,
            // supaya tidak menutupi tombol Lihat menu di bawah layar.
            onDataDihapus = {
                kabar.currentSnackbarData?.dismiss()
                tab = TabUtama.HARI_INI
                tahap = Tahap.Bertanya(t.konten)
            },
        )
    }
    val d = lembar
    val tautan = d?.let { ambilTautan(it.teks) }
    if (d != null && tautan != null && tahap !is Tahap.Memuat) {
        LembarSimpanTautan(
            tautan = tautan,
            judulPengirim = d.judulPengirim,
            onTutup = { lembar = null },
            onSimpan = { judul ->
                // Lembar ditutup lebih dulu supaya ketukan kedua tidak menyimpan dua kali.
                lembar = null
                lingkup.launch {
                    val hasil = withContext(NonCancellable + Dispatchers.IO) { gudang.simpanTautan(tautan, judul, JamDapur.hariIni()) }
                    if (tahap is Tahap.Utama) tab = TabUtama.SIMPANAN
                    kabar.currentSnackbarData?.dismiss()
                    kabar.showSnackbar(if (hasil == HasilSimpan.SUDAH_ADA) sudahAda else tersimpan)
                }
            },
        )
    }
}

private sealed interface Tahap {
    data object Memuat : Tahap

    /** Pertanyaan Awal belum pernah dijawab (AW-1). */
    data class Bertanya(val konten: KontenBawaan) : Tahap

    data class Utama(val konten: KontenBawaan, val uangBelanja: Int, val anggota: Int) : Tahap
}

/** Lama tombol Batalkan tampil setelah menandai tidak doyan (SK-3). */
private const val LAMA_BATALKAN_MS = 5_000L

@Composable
private fun KerangkaUtama(
    utama: Tahap.Utama,
    gudang: GudangDapur,
    kabar: SnackbarHostState,
    tab: TabUtama,
    ubahTab: (TabUtama) -> Unit,
    onUangBerubah: (Int) -> Unit,
    onAnggotaBerubah: (Int) -> Unit,
    onDataDihapus: () -> Unit,
) {
    // Tombol kembali (termasuk gerakan kembali Android 13 ke atas) dari tab lain kembali ke Hari Ini;
    // dari Hari Ini, aplikasi ditutup seperti biasa.
    BackHandler(enabled = tab != TabUtama.HARI_INI) { ubahTab(TabUtama.HARI_INI) }
    val batalkan = stringResource(R.string.batalkan)
    val lingkup = rememberCoroutineScope()
    val beriKabar: (String) -> Unit = { pesan -> lingkup.launch { kabar.showSnackbar(pesan) } }
    // SK-3 dan SM-5: Batalkan hanya selama 5 detik.
    val beriKabarBatal: (String, suspend () -> Unit) -> Unit = { pesan, onBatal ->
        lingkup.launch {
            kabar.currentSnackbarData?.dismiss()
            val batas = launch {
                delay(LAMA_BATALKAN_MS)
                kabar.currentSnackbarData?.dismiss()
            }
            val hasil = kabar.showSnackbar(pesan, actionLabel = batalkan, duration = SnackbarDuration.Indefinite)
            batas.cancel()
            if (hasil == SnackbarResult.ActionPerformed) onBatal()
        }
    }
    var detail by rememberSaveable(stateSaver = SimpanDetail) { mutableStateOf(null) }
    var belanja by rememberSaveable(stateSaver = SimpanDetail) { mutableStateOf(null) }
    var adaBahan by rememberSaveable { mutableStateOf(false) }
    var selera by rememberSaveable { mutableStateOf(false) }
    var hargaBahan by rememberSaveable { mutableStateOf(false) }
    var resepTerbuka by rememberSaveable { mutableStateOf<String?>(null) }
    // PG-2: izin notifikasi ditolak saat menyalakan pengingat; petunjuknya tampil di Pengaturan.
    var izinDitolak by rememberSaveable { mutableStateOf(false) }
    var privasi by rememberSaveable { mutableStateOf(false) }
    // 53-Beli-Aktivasi, dibuka dari Sisa gratis, penawaran setelah masa gratis habis, dan resep terkunci.
    var beli by rememberSaveable { mutableStateOf(false) }
    // Perubahan Pengaturan yang menyusun ulang pilihan; Hari Ini menunggunya sebelum membaca pilihan.
    val simpananPengaturan = remember { Mutex() }
    // AT-2: menunggu perubahan Pengaturan yang masih berjalan, lalu menghapus; tetap selesai walaupun
    // layar berganti di tengah jalan. Selama menghapus, layar utama diganti layar pembuka supaya tidak
    // ada isian yang diubah lagi dan disimpan sesudah datanya terhapus.
    var menghapus by remember { mutableStateOf(false) }
    val hapusSemuaData: () -> Unit = hapus@{
        if (menghapus) return@hapus
        menghapus = true
        lingkup.launch(start = CoroutineStart.UNDISPATCHED) {
            withContext(NonCancellable) { simpananPengaturan.withLock { withContext(Dispatchers.IO) { gudang.hapusSemuaData() } } }
            onDataDihapus()
        }
    }

    // PRD 6.2: hak pakai dibaca sekali per tanggal untuk semua tab, supaya berpindah tab tidak menunggu.
    // Tanggal berganti: hak lama tetap dipakai sampai yang baru terbaca.
    val tanggalHak = ingatHariIni()
    var hak by remember { mutableStateOf<HakPakai?>(null) }
    // Dinaikkan setelah kode diterima, supaya hak pakai dibaca ulang dan semua tab langsung terbuka.
    var bacaUlangHak by remember { mutableIntStateOf(0) }
    LaunchedEffect(tanggalHak, bacaUlangHak) { hak = withContext(Dispatchers.IO) { gudang.hakPakai() } }
    val hakKini = hak
    if (menghapus || hakKini == null) {
        LayarPembuka()
        return
    }
    // Ada Bahan Apa, Daftar Belanja, dan Detail Menu menutupi layar utama; tombol kembali Android
    // kembali ke Hari Ini.
    if (selera) {
        LayarSeleraKeluarga(
            konten = utama.konten,
            gudang = gudang,
            onKembali = { selera = false },
            onLihatMenu = {
                selera = false
                ubahTab(TabUtama.HARI_INI)
            },
        )
        return
    }
    if (beli) {
        LayarBeliAktivasi(
            gudang = gudang,
            sudahAktif = hakKini == HakPakai.Aktif,
            onKembali = { beli = false },
            onAktif = { bacaUlangHak++ },
            onLihatMenu = {
                beli = false
                ubahTab(TabUtama.HARI_INI)
            },
        )
        return
    }
    resepTerbuka?.let { id ->
        LayarDetailResep(konten = utama.konten, gudang = gudang, masakan = MasakanId(id), anggota = utama.anggota, onKembali = { resepTerbuka = null })
        return
    }
    if (privasi) {
        LayarKebijakanPrivasi(onKembali = { privasi = false })
        return
    }
    if (hargaBahan) {
        LayarHargaBahan(konten = utama.konten, gudang = gudang, onKembali = { hargaBahan = false })
        return
    }
    if (adaBahan) {
        // Tombol kembali Android ditangani layarnya sendiri: menunggu centang tersimpan dulu.
        LayarAdaBahan(konten = utama.konten, gudang = gudang, onKembali = { adaBahan = false })
        return
    }
    belanja?.let { b ->
        BackHandler { belanja = null }
        LayarDaftarBelanja(detail = b, konten = utama.konten, gudang = gudang, onKembali = { belanja = null })
        return
    }
    detail?.let { d ->
        BackHandler { detail = null }
        LayarDetailMenu(
            detail = d,
            konten = utama.konten,
            anggota = utama.anggota,
            gudang = gudang,
            onKembali = { detail = null },
            // HI-22: setelah dicatat, langsung ke Daftar Belanja menu itu.
            onSudahDimasak = {
                belanja = d
                detail = null
            },
            bukaResep = { resepTerbuka = it.nilai },
        )
        return
    }

    Scaffold(
        containerColor = WarnaDapur.LatarLayar,
        snackbarHost = { KabarDapur(kabar) },
        bottomBar = {
            NavigationBar(containerColor = WarnaDapur.Putih) {
                TabUtama.entries.forEach { t ->
                    NavigationBarItem(
                        selected = t == tab,
                        onClick = { ubahTab(t) },
                        icon = { Icon(painter = painterResource(t.ikon), contentDescription = null) },
                        label = { Text(text = stringResource(t.label), style = HurufDapur.labelTab) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = WarnaDapur.CokelatTepiPanci,
                            selectedTextColor = WarnaDapur.CokelatTepiPanci,
                            indicatorColor = WarnaDapur.LatarTerpilih,
                            unselectedIconColor = WarnaDapur.TeksRedup,
                            unselectedTextColor = WarnaDapur.TeksRedup,
                        ),
                    )
                }
            }
        },
    ) { jarak ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(jarak)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Judul Hari Ini ditulis IsiHariIni karena berubah setelah menu dipilih (05-Menu-Sudah-Dipilih).
            if (tab != TabUtama.HARI_INI) KepalaTab(judul = stringResource(tab.judul))
            when (tab) {
                TabUtama.HARI_INI -> IsiHariIni(
                    konten = utama.konten,
                    uangBelanja = utama.uangBelanja,
                    anggota = utama.anggota,
                    gudang = gudang,
                    onUangBerubah = onUangBerubah,
                    beriKabar = beriKabar,
                    beriKabarBatal = beriKabarBatal,
                    bukaSeleraKeluarga = { selera = true },
                    bukaDetail = { detail = it },
                    bukaBelanja = { belanja = it },
                    bukaAdaBahan = { adaBahan = true },
                    bukaResep = { resepTerbuka = it.nilai },
                    onIzinDitolak = { izinDitolak = true },
                    simpananPengaturan = simpananPengaturan,
                    hak = hakKini,
                    bukaBeli = { beli = true },
                    bukaTab = ubahTab,
                )
                TabUtama.RESEP -> IsiResep(konten = utama.konten, gudang = gudang, hak = hakKini, bukaResep = { resepTerbuka = it.nilai }, bukaBeli = { beli = true })
                TabUtama.PENGATURAN -> IsiPengaturan(
                    konten = utama.konten,
                    gudang = gudang,
                    uangBelanja = utama.uangBelanja,
                    anggota = utama.anggota,
                    onUangBerubah = onUangBerubah,
                    onAnggotaBerubah = onAnggotaBerubah,
                    simpananPengaturan = simpananPengaturan,
                    beriKabar = beriKabar,
                    bukaSeleraKeluarga = { selera = true },
                    bukaHargaBahan = { hargaBahan = true },
                    bukaKebijakanPrivasi = { privasi = true },
                    izinDitolak = izinDitolak,
                    ubahIzinDitolak = { izinDitolak = it },
                    hapusSemuaData = hapusSemuaData,
                    hak = hakKini,
                    bukaBeli = { beli = true },
                )
                TabUtama.SIMPANAN -> IsiSimpanan(gudang = gudang, beriKabar = beriKabar, beriKabarBatal = beriKabarBatal)
            }
        }
    }
}

/** Kabar singkat di bawah layar dengan tombol aksi opsional (Batalkan), sama di semua tahap. */
@Composable
private fun KabarDapur(kabar: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(kabar, modifier = modifier) { data ->
        Snackbar(
            // Kabar singkat sama gelapnya di kedua mode, supaya Batalkan kuning tetap terbaca.
            containerColor = WarnaDapur.ArangTetap,
            contentColor = WarnaDapur.PutihTetap,
            shape = RoundedCornerShape(16.dp),
            action = data.visuals.actionLabel?.let { label ->
                {
                    TextButton(onClick = { data.performAction() }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(text = label, style = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), color = WarnaDapur.KuningTerang)
                    }
                }
            },
        ) {
            Text(text = data.visuals.message, style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}

/** Panci kiri atas dan judul layar, sama di empat tab utama (Panduan Gaya). */
@Composable
internal fun KepalaTab(judul: String) {
    Row(
        modifier = Modifier.heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.logo_dapur),
            contentDescription = stringResource(R.string.nama_aplikasi),
            modifier = Modifier.size(44.dp, 48.dp),
        )
        Text(
            text = judul,
            style = HurufDapur.judulLayar,
            color = WarnaDapur.ArangLogo,
            modifier = Modifier.semantics { heading() },
        )
    }
}
