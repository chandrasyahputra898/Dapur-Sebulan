package io.github.chandrasyahputra898.dapur.alatrilis

import com.android.apksig.ApkSigner
import com.android.apksig.KeyConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** T-PS-3: sidik sertifikat APK sama dengan rilis sebelumnya, dan nomor versinya lebih tinggi. */
class PeriksaPembaruanTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** Kunci uji sekali pakai, dibuat keytool di folder sementara. Bukan kunci rilis. */
    private fun kunciUji(nama: String): Pair<PrivateKey, X509Certificate> {
        val berkas = File(folder.root, "$nama.p12")
        val keytool = File(System.getProperty("java.home"), "bin/keytool").path
        val proses = ProcessBuilder(
            keytool, "-genkeypair", "-keystore", berkas.path, "-storetype", "PKCS12", "-storepass", "uji-saja",
            "-alias", "uji", "-keyalg", "RSA", "-keysize", "2048", "-validity", "2", "-dname", "CN=$nama",
        ).redirectErrorStream(true).start()
        val keluaran = proses.inputStream.readAllBytes().toString(Charsets.UTF_8)
        check(proses.waitFor() == 0) { keluaran }
        val ks = KeyStore.getInstance("PKCS12").apply { berkas.inputStream().use { load(it, "uji-saja".toCharArray()) } }
        return ks.getKey("uji", "uji-saja".toCharArray()) as PrivateKey to ks.getCertificate("uji") as X509Certificate
    }

    /** Manifest biner terkecil: satu elemen <manifest> tanpa atribut (format AXML, string UTF-16). */
    private fun manifestBiner(): ByteArray {
        fun le(n: Int, lebar: Int) = ByteArray(lebar) { (n shr (8 * it) and 0xff).toByte() }
        val teks = "manifest"
        val dataString = le(teks.length, 2) + teks.flatMap { le(it.code, 2).toList() }.toByteArray() + le(0, 2)
        val isiPool = le(0, 4) + dataString + ByteArray((4 - dataString.size % 4) % 4)
        val pool = le(0x0001, 2) + le(28, 2) + le(28 + isiPool.size, 4) + le(1, 4) + le(0, 4) + le(0, 4) + le(32, 4) + le(0, 4) + isiPool
        val mulai = le(0x0102, 2) + le(16, 2) + le(36, 4) + le(1, 4) + le(-1, 4) +
            le(-1, 4) + le(0, 4) + le(20, 2) + le(20, 2) + le(0, 2) + le(0, 2) + le(0, 2) + le(0, 2)
        val akhir = le(0x0103, 2) + le(16, 2) + le(24, 4) + le(1, 4) + le(-1, 4) + le(-1, 4) + le(0, 4)
        val isi = pool + mulai + akhir
        return le(0x0003, 2) + le(8, 2) + le(8 + isi.size, 4) + isi
    }

    private fun apkTanpaTanda(): File = File(folder.root, "polos-${System.nanoTime()}.apk").also { f ->
        ZipOutputStream(Files.newOutputStream(f.toPath())).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(manifestBiner())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("assets/konten.db"))
            zip.write("isi".toByteArray())
            zip.closeEntry()
        }
    }

    private fun apkBertanda(kunci: Pair<PrivateKey, X509Certificate>): File {
        val keluar = File(folder.root, "bertanda-${System.nanoTime()}.apk")
        val penanda = ApkSigner.SignerConfig.Builder("uji", KeyConfig.Jca(kunci.first), listOf(kunci.second)).build()
        ApkSigner.Builder(listOf(penanda)).setInputApk(apkTanpaTanda()).setOutputApk(keluar)
            .setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(false)
            .build().sign()
        return keluar
    }

    private fun sha256(sertifikat: X509Certificate) =
        MessageDigest.getInstance("SHA-256").digest(sertifikat.encoded).joinToString("") { "%02x".format(it) }

    @Test
    fun `sidik sertifikat APK dibaca dari tanda tangannya, APK tanpa tanda tangan ditolak`() {
        val kunci = kunciUji("Uji Satu")
        assertEquals(sha256(kunci.second), sidikSertifikatApk(apkBertanda(kunci).toPath()))
        assertTrue(runCatching { sidikSertifikatApk(apkTanpaTanda().toPath()) }.isFailure)
    }

    @Test
    fun `T-PS-3 kunci berbeda atau nomor versi tidak naik menggagalkan rilis`() {
        val lama = CatatanRilis("a".repeat(64), 10, "1.0")
        assertEquals(emptyList<String>(), periksaPembaruan(CatatanRilis("a".repeat(64), 11, "1.1"), lama))
        assertEquals(emptyList<String>(), periksaPembaruan(CatatanRilis("b".repeat(64), 1, "1.0"), null))
        val temuan = periksaPembaruan(CatatanRilis("b".repeat(64), 10, "1.0.1"), lama)
        assertEquals(2, temuan.size)
        assertTrue(temuan[0], temuan[0].startsWith("[T-PS-3]") && temuan[0].contains("kunci"))
        assertTrue(temuan[1], temuan[1].startsWith("[T-PS-3]") && temuan[1].contains("10"))
    }

    private fun infoRilis(kontak: String, tautan: String): File = File(folder.root, "InfoRilis-${System.nanoTime()}.kt").apply {
        writeText("internal object InfoRilis {\n    const val KONTAK_BANTUAN = \"$kontak\"\n    const val TAUTAN_BELI = \"$tautan\"\n}\n")
    }

    private fun rilis(
        apk: File,
        versiKode: Int,
        versi: String,
        sebelumnya: File,
        keluar: File,
        info: File = infoRilis("halo@dapursebulan.id", "https://lynk.id/dapursebulan/abc123"),
    ) = jalankanRilisBaru(
        listOf(
            "--apk", apk.path, "--versi-kode", "$versiKode", "--versi", versi, "--sebelumnya", sebelumnya.path,
            "--keluar", keluar.path, "--info-rilis", info.path,
        ),
    )

    @Test
    fun `BY-6 APK rilis tidak disusun selama kontak bantuan atau tautan beli masih contoh`() {
        val keluar = File(folder.root, "rilis-contoh")
        val hasil = rilis(
            apkBertanda(kunciUji("Pemilik Uji")), 1, "1.0", File(folder.root, "tidak-ada.properties"), keluar,
            info = infoRilis("bantuan@dapursebulan.example", "https://lynk.id/"),
        )
        assertEquals(hasil.temuan.toString(), 2, hasil.temuan.size)
        assertTrue(hasil.temuan.all { it.startsWith("[BY-6]") })
        assertTrue(!File(keluar, "dapur-sebulan-1.0.apk").exists())
    }

    @Test
    fun `T-PS-3 berjalan otomatis saat APK rilis disusun dan namanya memuat versi`() {
        val kunci = kunciUji("Pemilik Uji")
        val sebelumnya = File(folder.root, "rilis-sebelumnya.properties")
        val keluar = File(folder.root, "rilis")

        val pertama = rilis(apkBertanda(kunci), 1, "1.0", sebelumnya, keluar)
        assertEquals(emptyList<String>(), pertama.temuan)
        assertTrue(File(keluar, "dapur-sebulan-1.0.apk").isFile)
        assertEquals(CatatanRilis(sha256(kunci.second), 1, "1.0"), bacaCatatanRilis(File(keluar, "rilis.properties").toPath()))
        assertTrue(pertama.catatan, pertama.catatan.contains("rilis pertama"))

        File(keluar, "rilis.properties").copyTo(sebelumnya)
        assertEquals(emptyList<String>(), rilis(apkBertanda(kunci), 2, "1.1", sebelumnya, keluar).temuan)
        assertTrue(File(keluar, "dapur-sebulan-1.1.apk").isFile)

        val kunciLain = rilis(apkBertanda(kunciUji("Orang Lain")), 3, "1.2", sebelumnya, keluar)
        assertEquals(1, kunciLain.temuan.size)
        assertTrue(!File(keluar, "dapur-sebulan-1.2.apk").exists())

        val tanpaTanda = runCatching { rilis(apkTanpaTanda(), 3, "1.2", sebelumnya, keluar) }
        assertTrue(tanpaTanda.exceptionOrNull()?.message.orEmpty().contains("tidak bertanda tangan"))
    }

    @Test
    fun `catatan rilis ditulis lalu dibaca kembali, berkas yang tidak ada berarti rilis pertama`() {
        val berkas = folder.root.toPath().resolve("konten/rilis-sebelumnya.properties")
        assertEquals(null, bacaCatatanRilis(berkas))
        val catatan = CatatanRilis("c".repeat(64), 3, "1.2")
        tulisCatatanRilis(berkas, catatan)
        assertEquals(catatan, bacaCatatanRilis(berkas))
    }
}
