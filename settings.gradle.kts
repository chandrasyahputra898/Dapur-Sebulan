pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DapurSebulan"

// :inti  aturan hitung murni Kotlin, tanpa Android (PRD 9, AT-3)
// :data  basis data dan penyimpanan
// :app   tampilan Jetpack Compose, satu Activity
// :alatkonten  alat pengembang: lembar kerja pemilik menjadi konten.db (PRD 8), tidak masuk APK
include(":inti")
include(":data")
include(":app")
include(":alatkonten")
