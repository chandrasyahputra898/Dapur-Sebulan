import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Modul aturan hitung. Murni Kotlin/JVM: tidak ada android.jar di classpath,
// jadi impor android.* tidak bisa dikompilasi di sini (PRD 9, AT-3).
plugins {
    alias(libs.plugins.kotlin.jvm)
    // Konten 90 resep untuk uji kecepatan MT-3, dipakai tes :inti dan tes instrumentasi :app.
    `java-test-fixtures`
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

dependencies {
    testImplementation(libs.junit)
    // Uji sifat T-HI-P (PRD 11): generator acak, penyusutan contoh gagal, dan seed yang dicetak
    // supaya kegagalan bisa diulang. Dipakai langsung dari tes JUnit 4 tanpa mengganti runner.
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotlinx.coroutines.core)
}
