import com.android.build.api.artifact.SingleArtifact
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.chandrasyahputra898.dapur"
    compileSdk = 36

    defaultConfig {
        // Final (PRD 13): tidak boleh diubah setelah APK dibagikan.
        applicationId = "io.github.chandrasyahputra898.dapur"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        // Tes instrumentasi alur penuh (PRD 11) di emulator CI.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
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
        // LocalDate dan java.time lain di Android 7 (API 24-25), PRD 9.
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        compose = true
        // Nomor versi untuk Pengaturan dan email bantuan (AT-2).
        buildConfig = true
    }

    // Tes tampilan berjalan di JVM lewat Robolectric dan perlu sumber daya serta aset (konten.db).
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
    implementation(project(":data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)
    // Compose UI test di JVM (PRD 11): Robolectric menggantikan emulator untuk tes tampilan.
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.androidx.test.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Alur penuh di HP atau emulator sungguhan (PRD 11, MT-10).
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.intents)
}

// PRD 8: konten diperiksa di setiap build aplikasi, sebelum apa pun dikompilasi. T-KN-10 ada di
// :alatkonten:periksaKontenRilis, yang dipasang di build rilis bertanda tangan (tugas 95), bukan di
// preReleaseBuild, karena check juga membangun APK rilis untuk memeriksa ukurannya.
tasks.named("preBuild") { dependsOn(":alatkonten:periksaKonten") }

// T-AT-1, AT-3, AT-4: izin di manifest gabungan rilis harus dijelaskan di izin-rilis.properties,
// tanpa izin internet atau data pribadi, dan pustaka rilis bebas SDK analitik, iklan, dan pelacak.
// Pemeriksanya ada di :alatrilis, yang tidak ikut masuk APK.
val alatRilis: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

dependencies {
    alatRilis(project(":alatrilis"))
}

val berkasIzinRilis = file("izin-rilis.properties")

// T-BY-14: folder daftar kode pemilik: rahasia/kode-aktivasi (bawaan :alatkode, diabaikan git) dan
// folder di luar repositori. -PfolderKode atau DAPUR_FOLDER_KODE menambah folder lain (pisahkan dengan
// pemisah jalur sistem). Di CI foldernya tidak ada, jadi hanya nama berkas daftar kode yang diperiksa.
val folderKode: Provider<String> = providers.gradleProperty("folderKode")
    .orElse(providers.environmentVariable("DAPUR_FOLDER_KODE"))
    .orElse("")
    .map { tambahan ->
        (listOf(rootProject.file("rahasia/kode-aktivasi").path, File(System.getProperty("user.home"), "DapurSebulan-rahasia/kode-aktivasi").path) + tambahan)
            .filter { it.isNotBlank() }
            .joinToString(File.pathSeparator)
    }
val akarRepositori: File = rootDir

androidComponents {
    onVariants(selector().withBuildType("release")) { varian ->
        val manifest = varian.artifacts.get(SingleArtifact.MERGED_MANIFEST)
        val pustaka = configurations.named(varian.runtimeConfiguration.name)
        val periksa = tasks.register<JavaExec>("periksaRilis") {
            group = "verification"
            description = "Memeriksa izin dan pustaka APK rilis (T-AT-1, AT-3, AT-4)."
            classpath = alatRilis
            mainClass.set("io.github.chandrasyahputra898.dapur.alatrilis.UtamaKt")
            inputs.file(manifest)
            inputs.file(berkasIzinRilis)
            argumentProviders.add(CommandLineArgumentProvider {
                val modul = pustaka.get().incoming.resolutionResult.allComponents
                    .mapNotNull { (it.id as? ModuleComponentIdentifier)?.let { id -> "${id.group}:${id.module}" } }
                    .sorted()
                listOf("--manifest", manifest.get().asFile.absolutePath, "--izin", berkasIzinRilis.absolutePath, "--pustaka", modul.joinToString(","))
            })
        }
        tasks.named("check") { dependsOn(periksa) }
        val apk = varian.artifacts.get(SingleArtifact.APK)
        val bocor = tasks.register<JavaExec>("periksaKodeBocor") {
            group = "verification"
            description = "T-BY-14: kode aktivasi asli tidak ada di APK rilis maupun di repositori dan riwayatnya."
            classpath = alatRilis
            mainClass.set("io.github.chandrasyahputra898.dapur.alatrilis.KodeBocorKt")
            inputs.dir(apk)
            argumentProviders.add(CommandLineArgumentProvider {
                listOf("--apk", apk.get().asFile.absolutePath, "--akar", akarRepositori.absolutePath, "--kode", folderKode.get())
            })
        }
        tasks.named("check") { dependsOn(bocor) }
    }
}
