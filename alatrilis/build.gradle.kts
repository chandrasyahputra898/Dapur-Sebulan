import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Alat pemeriksa rilis (T-AT-1, AT-3, AT-4): membaca manifest gabungan dan daftar pustaka APK rilis.
// Hanya berjalan di komputer pengembang dan CI, tidak masuk ke APK.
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
    mainClass.set("io.github.chandrasyahputra898.dapur.alatrilis.UtamaKt")
}

dependencies {
    implementation(libs.apksig)
    testImplementation(libs.junit)
}
