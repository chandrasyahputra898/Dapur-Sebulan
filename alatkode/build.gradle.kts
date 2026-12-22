import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Alat pembuat kode aktivasi (BY-7, BY-12): daftar kode per bulan untuk pemilik dan daftar sidik untuk
// aplikasi. Hanya berjalan di komputer pemilik, tidak masuk ke APK.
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
    mainClass.set("io.github.chandrasyahputra898.dapur.alatkode.UtamaKt")
}

// ./gradlew :alatkode:run --args="--mulai 2027-01 --bulan 36" dijalankan dari akar repositori.
tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

dependencies {
    implementation(project(":inti"))
    testImplementation(libs.junit)
}
