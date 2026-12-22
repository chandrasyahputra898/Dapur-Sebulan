import org.jetbrains.kotlin.gradle.dsl.JvmTarget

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

/** Foto contoh untuk data uji (bukan foto masakan). */
val fotoUji: File = rootProject.file("konten/foto")

tasks.test {
    inputs.file(lembarUji)
    inputs.dir(fotoUji)
    systemProperty("lembar.uji", lembarUji.absolutePath)
    systemProperty("foto.uji", fotoUji.absolutePath)
}

// ./gradlew :alatkonten:buatKontenDb                     memakai konten/data-uji.xlsx
// ./gradlew :alatkonten:buatKontenDb -Plembar=jalur.xlsx memakai lembar kerja lain
val buatKontenDb = tasks.register<JavaExec>("buatKontenDb") {
    group = "konten"
    description = "Membuat konten.db dari lembar kerja .xlsx dan menolak data yang salah (PRD 8)."
    val lembar = providers.gradleProperty("lembar").map { rootProject.file(it) }.orElse(lembarUji)
    val keluaran = layout.buildDirectory.file("konten/konten.db")
    inputs.file(lembar)
    outputs.file(keluaran)
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set(application.mainClass)
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(lembar.get().absolutePath, keluaran.get().asFile.absolutePath)
    })
}
