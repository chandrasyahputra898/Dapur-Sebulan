import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidx.room) apply false
}

// Peringatan kompilator Kotlin dianggap galat di semua modul (PRD 11): peringatan baru
// membuat build merah, bukan menumpuk diam-diam.
subprojects {
    tasks.withType<KotlinCompilationTask<*>>().configureEach {
        compilerOptions.allWarningsAsErrors.set(true)
    }
    // Pesan tes yang gagal dicetak lengkap di log, supaya penyebabnya terbaca langsung di CI.
    tasks.withType<Test>().configureEach {
        testLogging {
            events(org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED)
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}

// ---------------------------------------------------------------------------------------
// Pemeriksaan buatan sendiri (tugas 38). Ditulis sebagai tugas Gradle dalam Kotlin.
// ---------------------------------------------------------------------------------------

/** Batas ukuran APK rilis: 25 MB (PRD 9, MT-4). */
val batasUkuranApkByte: Long = 25L * 1024 * 1024

val sumberInti = fileTree("inti/src") { include("**/*.kt", "**/*.kts", "**/*.java") }

val periksaIntiTanpaAndroid = tasks.register("periksaIntiTanpaAndroid") {
    group = "verification"
    description = "Gagal kalau kode :inti menyebut paket android.*, androidx.* atau com.google.android.* (AT-3)."
    val berkas = sumberInti
    inputs.files(berkas)
    doLast {
        // Impor maupun nama lengkap (android.util.Log.d) sama-sama dilarang. Baris komentar dilewati.
        val pola = Regex("""(^|[^\w.])(androidx?|com\.google\.android)\.[a-z]""")
        val pelanggaran = berkas.files.sorted().flatMap { f ->
            f.readLines().mapIndexedNotNull { i, baris ->
                val isi = baris.trim()
                val komentar = isi.startsWith("//") || isi.startsWith("*") || isi.startsWith("/*")
                if (!komentar && pola.containsMatchIn(isi)) "${f.path}:${i + 1}: $isi" else null
            }
        }
        if (pelanggaran.isNotEmpty()) {
            throw GradleException(
                "Modul :inti harus bebas Android, tetapi menyebut paket Android di:\n" +
                    pelanggaran.joinToString("\n"),
            )
        }
    }
}

val periksaUkuranApk = tasks.register("periksaUkuranApk") {
    group = "verification"
    description = "Gagal kalau APK rilis 25 MB atau lebih (MT-4)."
    dependsOn(":app:assembleRelease")
    val folderApk = layout.projectDirectory.dir("app/build/outputs/apk/release").asFile
    val batas = batasUkuranApkByte
    doLast {
        val daftarApk = folderApk.listFiles { f -> f.extension == "apk" }.orEmpty().toList()
        if (daftarApk.isEmpty()) throw GradleException("Tidak ada APK rilis di $folderApk")
        daftarApk.forEach { apk ->
            val mb = "%.2f".format(apk.length() / 1024.0 / 1024.0)
            if (apk.length() >= batas) {
                throw GradleException("${apk.name} berukuran $mb MB, batasnya di bawah 25 MB.")
            }
            logger.lifecycle("${apk.name}: $mb MB (batas 25 MB)")
        }
    }
}

tasks.named("check") {
    dependsOn(periksaIntiTanpaAndroid, periksaUkuranApk)
}
