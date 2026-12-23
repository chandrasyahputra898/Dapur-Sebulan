import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.time.LocalDate

// Alat konten (PRD 8, KN-5, KN-6): mengubah lembar kerja pemilik, yaitu Google Sheets yang
// diunduh sebagai .xlsx, menjadi konten.db. Hanya berjalan di komputer pengembang dan tidak
// masuk ke APK. Tidak mengambil data dari internet.
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

application {
    mainClass.set("io.github.chandrasyahputra898.dapur.alatkonten.UtamaKt")
}

dependencies {
    // T-KN-8 menghitung lauk yang cukup dengan aturan Hari Ini yang sama.
    implementation(project(":inti"))
    // BY-10: membaca daftar sidik kode aktivasi yang dibuat alat pembuat kode.
    implementation(project(":alatkode"))
    // Membaca .xlsx. Java murni dengan dua dependensi kecil (aalto-xml, commons-compress),
    // jauh lebih ringan daripada Apache POI.
    implementation(libs.fastexcel.reader)
    // Menulis berkas SQLite. Pustaka ini membawa kode native, tetapi hanya dipakai alat ini di
    // komputer pengembang dan tidak ikut ke APK, jadi batas halaman memori 16 KB (PRD 9) tidak kena.
    implementation(libs.sqlite.jdbc)
    testImplementation(libs.junit)
}

/** Lembar kerja data uji lampiran 15, diunduh dari Google Sheets sebagai .xlsx. */
val lembarUji: File = rootProject.file("konten/data-uji.xlsx")

/** Foto dan gambar masakan data uji; sumbernya di docs/sumber-foto.md. */
val fotoUji: File = rootProject.file("konten/foto")

tasks.test {
    inputs.file(lembarUji)
    inputs.dir(fotoUji)
    systemProperty("lembar.uji", lembarUji.absolutePath)
    systemProperty("foto.uji", fotoUji.absolutePath)
}

// Pemeriksaan konten PRD 8 berjalan di setiap build: check dan preBuild aplikasi bergantung pada
// periksaKonten. Lembar dan foto bawaan adalah data uji; -Plembar dan -Pfoto memakai yang lain.
// konten/id-rilis.txt (kalau ada) adalah id rilis sebelumnya untuk T-KN-1.
val lembar: Provider<File> = providers.gradleProperty("lembar").map { rootProject.file(it) }.orElse(lembarUji)
val foto: Provider<File> = providers.gradleProperty("foto").map { rootProject.file(it) }.orElse(fotoUji)
val idRilisSebelumnya: File = rootProject.file("konten/id-rilis.txt")

/** BY-10: daftar sidik kode aktivasi dari :alatkode; hanya sidik, kode aslinya tidak pernah ada di repositori. */
val sidikKode: File = rootProject.file("konten/sidik-kode.csv")

/** Alat konten dengan lembar, foto, dan id rilis sebelumnya, ditambah [tambahan]. */
fun JavaExec.jalankanAlatKonten(tambahan: () -> List<String>) {
    group = "konten"
    inputs.file(lembar)
    inputs.dir(foto)
    inputs.files(idRilisSebelumnya)
    inputs.files(sidikKode)
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set(application.mainClass)
    argumentProviders.add(CommandLineArgumentProvider {
        val idRilis = if (idRilisSebelumnya.isFile) listOf("--id-rilis", idRilisSebelumnya.absolutePath) else emptyList()
        val sidik = if (sidikKode.isFile) listOf("--sidik", sidikKode.absolutePath) else emptyList()
        listOf(lembar.get().absolutePath, "--foto", foto.get().absolutePath) + idRilis + sidik + tambahan()
    })
}

// ./gradlew :alatkonten:periksaKonten   T-KN-1 sampai T-KN-8; gagal dengan tab dan baris yang salah
val periksaKonten = tasks.register<JavaExec>("periksaKonten") {
    description = "Memeriksa konten T-KN-1 sampai T-KN-8 (PRD 8). Berjalan di setiap build."
    val tanda = layout.buildDirectory.file("konten/periksa-konten.txt")
    outputs.file(tanda)
    jalankanAlatKonten { emptyList() }
    doLast { tanda.get().asFile.writeText("Konten lulus T-KN-1 sampai T-KN-8.\n") }
}

// ./gradlew :alatkonten:periksaKontenRilis -PtanggalRilis=2027-03-01   ditambah T-KN-10
// Bawaannya hari ini. Tidak masuk check supaya tanggal data uji yang menua tidak menggagalkan CI;
// build rilis bertanda tangan (tugas 95) wajib bergantung pada tugas ini.
tasks.register<JavaExec>("periksaKontenRilis") {
    description = "Memeriksa konten T-KN-1 sampai T-KN-8 dan T-KN-10 untuk rilis, lalu mencatat id rilis."
    val tanggalRilis = providers.gradleProperty("tanggalRilis").orElse(LocalDate.now().toString())
    val catatanId = layout.buildDirectory.file("konten/id-rilis.txt")
    inputs.property("tanggalRilis", tanggalRilis)
    outputs.file(catatanId)
    jalankanAlatKonten {
        listOf("--tanggal-rilis", tanggalRilis.get(), "--catat-id-rilis", catatanId.get().asFile.absolutePath)
    }
}

tasks.named("check") { dependsOn(periksaKonten) }

// ./gradlew :alatkonten:buatKontenDb                     memakai konten/data-uji.xlsx
// ./gradlew :alatkonten:buatKontenDb -Plembar=jalur.xlsx memakai lembar kerja lain
tasks.register<JavaExec>("buatKontenDb") {
    description = "Membuat konten.db dari lembar kerja .xlsx kalau lulus pemeriksaan T-KN-1 sampai T-KN-8 (PRD 8)."
    val keluaran = layout.buildDirectory.file("konten/konten.db")
    // Foto masakan ikut disalin ke sebelah konten.db supaya :data memasukkannya ke aset APK.
    val keluaranFoto = layout.buildDirectory.dir("konten/foto")
    outputs.file(keluaran)
    outputs.dir(keluaranFoto)
    jalankanAlatKonten { listOf("--db", keluaran.get().asFile.absolutePath) }
    doLast {
        val tujuan = keluaranFoto.get().asFile
        tujuan.deleteRecursively()
        tujuan.mkdirs()
        // Hanya foto WebP (T-KN-6), supaya berkas lain di folder foto tidak ikut masuk APK.
        foto.get().listFiles { berkas -> berkas.isFile && berkas.extension == "webp" }.orEmpty()
            .forEach { it.copyTo(File(tujuan, it.name)) }
    }
}
