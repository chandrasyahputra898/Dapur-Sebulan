import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Modul data: konten.db (hanya dibaca) dan pengguna.db (milik ibu), PRD bagian 7.
plugins {
    alias(libs.plugins.android.library)
    // Room membuat kode basis data dari anotasi lewat KSP.
    alias(libs.plugins.ksp)
    // Mengekspor skema pengguna.db ke data/schemas untuk migrasi dan tesnya nanti (PRD 7.2).
    alias(libs.plugins.androidx.room)
}

room {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "io.github.chandrasyahputra898.dapur.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }

    // Peringatan lint jadi galat. Peringatan lama dicatat di lint-baseline.xml; yang baru membuat merah.
    lint {
        warningsAsErrors = true
        abortOnError = true
        baseline = file("lint-baseline.xml")
        // Pemberitahuan versi baru berubah menurut waktu, bukan menurut kode; dinaikkan lewat tugas tersendiri.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    // Robolectric membaca konten.db dari aset, jadi tes unit perlu aset dan sumber daya Android.
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":inti"))
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    // Room (PRD 9): konten.db bawaan dan pengguna.db. Memakai SQLite bawaan Android, tanpa kode native.
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    // Pengingat sore (PG-3 sampai PG-5): WorkManager, tanpa izin alarm tepat waktu.
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
    // Room sungguhan di JVM (PRD 11): Robolectric menjalankan SQLite Android tanpa emulator.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.kotlinx.coroutines.core)
}

/**
 * Menyalin konten.db hasil :alatkonten:buatKontenDb (yang lulus pemeriksaan PRD 8) ke folder aset
 * buatan, supaya ikut sebagai berkas bawaan aplikasi (PRD 7.1).
 */
abstract class SalinKontenDb : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val kontenDb: RegularFileProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val folderFoto: DirectoryProperty

    @get:OutputDirectory
    abstract val folderAset: DirectoryProperty

    @TaskAction
    fun salin() {
        val tujuan = folderAset.get().asFile
        tujuan.deleteRecursively()
        tujuan.mkdirs()
        kontenDb.get().asFile.copyTo(File(tujuan, "konten.db"))
        folderFoto.get().asFile.copyRecursively(File(tujuan, "foto"))
    }
}

val salinKontenDb = tasks.register<SalinKontenDb>("salinKontenDb") {
    dependsOn(":alatkonten:buatKontenDb")
    kontenDb.set(rootProject.layout.projectDirectory.file("alatkonten/build/konten/konten.db"))
    folderFoto.set(rootProject.layout.projectDirectory.dir("alatkonten/build/konten/foto"))
}

androidComponents {
    onVariants { varian -> varian.sources.assets?.addGeneratedSourceDirectory(salinKontenDb, SalinKontenDb::folderAset) }
}
