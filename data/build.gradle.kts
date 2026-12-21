import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Modul data: konten.db (hanya dibaca) dan pengguna.db (milik ibu), PRD bagian 7.
plugins {
    alias(libs.plugins.android.library)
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
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":inti"))
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    testImplementation(libs.junit)
}
