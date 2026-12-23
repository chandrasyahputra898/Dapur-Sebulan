package io.github.chandrasyahputra898.dapur

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.data.Pengaturan
import io.github.chandrasyahputra898.dapur.data.SumberPengguna
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertTrue
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf
import java.time.Clock
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

internal val konteks: Context get() = ApplicationProvider.getApplicationContext()

/**
 * Aturan Compose untuk tes layar yang membuka aplikasi sendiri. Layar disusun dengan
 * StandardTestDispatcher supaya lanjutan sesudah `withContext(Dispatchers.IO)` kembali ke utas utama
 * seperti di HP. Aturan bawaan memakai UnconfinedTestDispatcher: lanjutannya tetap di utas IO dan
 * tes sesekali gagal dengan CalledFromWrongThreadException (UtasKomposisiTest).
 */
internal fun aturanCompose(): ComposeTestRule = createEmptyComposeRule(StandardTestDispatcher())

/** Seperti [aturanCompose], untuk tes yang menyusun layarnya sendiri di [A]. */
internal inline fun <reified A : ComponentActivity> aturanComposeDengan(): AndroidComposeTestRule<*, A> =
    createAndroidComposeRule<A>(StandardTestDispatcher())

internal fun teks(id: Int, vararg isian: Any): String = konteks.getString(id, *isian)

/** pengguna.db sungguhan milik aplikasi yang sedang diuji. */
internal fun <T> pakaiPengguna(blok: suspend (SumberPengguna) -> T): T =
    runBlocking { SumberPengguna.buka(konteks).use { blok(it) } }

/** Pertanyaan Awal sudah dijawab, seperti pada pembukaan kedua dan seterusnya. */
internal fun sudahDijawab() =
    pakaiPengguna { it.simpanPengaturan(Pengaturan(40_000, 4, pengingatAktif = false, jamPengingat = LocalTime.of(15, 0))) }

/** Jam tiruan pada [waktu] di zona HP; kembalikan dengan [jamAsli] setelah tes. */
internal fun aturJam(waktu: LocalDateTime) {
    JamDapur.jam = Clock.fixed(waktu.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault())
}

internal fun jamAsli() {
    JamDapur.jam = Clock.systemDefaultZone()
}

/** Aplikasi yang dibuka selama satu tes; ditutup oleh [TutupAplikasi] supaya tidak terbawa ke tes berikutnya. */
private val aplikasiTerbuka = mutableListOf<ActivityScenario<MainActivity>>()

internal fun bukaAplikasi(): ActivityScenario<MainActivity> =
    ActivityScenario.launch(MainActivity::class.java).also { aplikasiTerbuka += it }

/** Aplikasi dibuka dari menu bagikan Android dengan [teks] (SM-1). */
internal fun bukaDariBagikan(teks: String, judulPengirim: String? = null): ActivityScenario<MainActivity> {
    val niat = android.content.Intent(konteks, MainActivity::class.java)
        .setAction(android.content.Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(android.content.Intent.EXTRA_TEXT, teks)
    judulPengirim?.let { niat.putExtra(android.content.Intent.EXTRA_SUBJECT, it) }
    return ActivityScenario.launch<MainActivity>(niat).also { aplikasiTerbuka += it }
}

/**
 * Menutup setiap aplikasi yang masih terbuka setelah tes, termasuk pewaktu tengah malam dan kerja
 * latar belakangnya, supaya tidak berjalan terus ke tes lain di JVM yang sama.
 */
class TutupAplikasi : ExternalResource() {
    override fun after() {
        aplikasiTerbuka.filter { it.state != Lifecycle.State.DESTROYED }.forEach { it.close() }
        aplikasiTerbuka.clear()
        // checkActivities(true) dari satu tes tersimpan di luar tes; dikembalikan supaya tidak terbawa.
        shadowOf(konteks as Application).checkActivities(false)
    }
}

internal fun judul(id: Int): SemanticsMatcher = hasText(teks(id)) and isHeading()

internal fun tombol(teksTombol: String): SemanticsMatcher = hasText(teksTombol) and hasClickAction()

/** Data dimuat di luar utas utama, jadi tes menunggu tampilannya muncul. */
internal fun ComposeTestRule.tungguTampil(matcher: SemanticsMatcher) =
    waitUntil(10_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

/** MT-7: setiap teks yang tampil minimal 16sp dan setiap area sentuh minimal 48dp. */
internal fun ComposeTestRule.periksaMt7(tempat: String) {
    waitForIdle()
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes().map(::ukuranTeks)
        .forEach { (isi, ukuran) -> assertTrue("\"$isi\" ${ukuran}sp di $tempat", ukuran >= 16f) }
    val minimal = with(density) { 48f * density } - 0.5f
    onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
        // Tombol di bawah layar yang perlu digulir terpotong menjadi 0x0 di touchBoundsInRoot,
        // jadi ukuran aslinya (tanpa potongan) juga diterima.
        val b = node.touchBoundsInRoot
        val cukup = (b.width >= minimal && b.height >= minimal) || (node.size.width >= minimal && node.size.height >= minimal)
        assertTrue("area sentuh ${node.size.width}x${node.size.height}px \"${namaNode(node)}\" di $tempat", cukup)
    }
}

/**
 * MT-6: tidak ada tulisan yang terpotong, baik dipotong batas baris (elipsis) maupun keluar dari lebar
 * layar. Dipakai bersama huruf 200% dan layar 320dp.
 */
internal fun ComposeTestRule.periksaTidakTerpotong(tempat: String) {
    waitForIdle()
    val lebar = onAllNodes(isRoot()).fetchSemanticsNodes().maxOf { it.size.width }
    val temuan = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes().mapNotNull { node ->
            val hasil = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(hasil)
            val tata = hasil.singleOrNull() ?: return@mapNotNull null
            val isi = tata.layoutInput.text.text
            val b = node.boundsInRoot
            when {
                tata.multiParagraph.didExceedMaxLines || tata.didOverflowHeight -> "\"$isi\" terpotong batas baris"
                (0 until tata.lineCount).any { tata.isLineEllipsized(it) } -> "\"$isi\" diberi elipsis"
                (0 until tata.lineCount).any { lebarTerlihat(tata, it) > tata.size.width + 0.5f } -> "\"$isi\" lebih lebar dari tempatnya"
                b.width > 0f && (b.left < -1f || b.right > lebar + 1f) -> "\"$isi\" keluar dari lebar layar (${b.left}..${b.right} dari $lebar)"
                else -> null
            }
        }
    assertTrue("di $tempat: ${temuan.joinToString("; ")}", temuan.isEmpty())
}

/** MT-8: setiap yang bisa diketuk, dicentang, atau diisi punya nama yang dibacakan TalkBack. */
internal fun ComposeTestRule.periksaLabelTalkBack(tempat: String) {
    waitForIdle()
    val bisaDipakai = SemanticsMatcher("bisa diketuk, dicentang, atau diisi") {
        SemanticsActions.OnClick in it.config || SemanticsProperties.ToggleableState in it.config ||
            SemanticsActions.SetText in it.config
    }
    val tanpaNama = onAllNodes(bisaDipakai).fetchSemanticsNodes()
        .filter { namaNode(it).isBlank() }
        .map { n -> "${n.config.getOrNull(SemanticsProperties.Role) ?: "tanpa peran"} di ${n.boundsInRoot}" }
    assertTrue("tanpa nama TalkBack di $tempat: $tanpaNama", tanpaNama.isEmpty())
}

/**
 * Lebar huruf yang terlihat di baris [baris], tanpa spasi di ujung baris yang dipatahkan. Letak baris
 * dihitung dari lebar paragraf, jadi yang dipakai selisih kiri dan ujung huruf terakhir.
 */
private fun lebarTerlihat(tata: TextLayoutResult, baris: Int): Float {
    val ujung = tata.getLineEnd(baris, visibleEnd = true)
    if (ujung <= tata.getLineStart(baris)) return 0f
    return tata.getHorizontalPosition(ujung, usePrimaryDirection = true) - tata.getLineLeft(baris)
}

/** Teks atau keterangan gambar sebuah node, untuk pesan gagal dan pemeriksaan TalkBack. */
private fun namaNode(node: SemanticsNode): String =
    (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
        listOfNotNull(node.config.getOrNull(SemanticsProperties.EditableText)?.text))
        .filter { it.isNotBlank() }.joinToString(" ")

private fun ukuranTeks(node: SemanticsNode): Pair<String, Float> {
    val hasil = mutableListOf<TextLayoutResult>()
    node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(hasil)
    val tata = hasil.single()
    return tata.layoutInput.text.text to tata.layoutInput.style.fontSize.value
}
