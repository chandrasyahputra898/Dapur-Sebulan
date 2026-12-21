import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Modul aturan hitung. Murni Kotlin/JVM: tidak ada android.jar di classpath,
// jadi impor android.* tidak bisa dikompilasi di sini (PRD 9, AT-3).
plugins {
    alias(libs.plugins.kotlin.jvm)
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
}
