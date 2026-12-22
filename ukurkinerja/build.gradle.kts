// Macrobenchmark pembukaan dingin Dapur Sebulan (MT-2). Dijalankan pemilik di HP RAM 2 GB:
// ./gradlew :ukurkinerja:connectedBenchmarkAndroidTest (lihat docs/panduan-ukur-kinerja.md).
plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "io.github.chandrasyahputra898.dapur.ukurkinerja"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    targetProjectPath = ":app"
    experimentalProperties["android.experimental.self-instrumenting"] = true
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}

// Hanya varian benchmark yang dibangun; varian debug tidak punya aplikasi sasaran yang cocok.
androidComponents {
    beforeVariants(selector().all()) { it.enable = it.buildType == "benchmark" }
}
