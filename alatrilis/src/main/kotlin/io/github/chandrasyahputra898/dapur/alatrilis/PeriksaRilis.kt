package io.github.chandrasyahputra898.dapur.alatrilis

/** Nama izin di `uses-permission` dan `uses-permission-sdk-23` pada manifest gabungan. */
fun izinDipakai(manifestXml: String): List<String> = TODO("tugas 80")

/**
 * T-AT-1 dan AT-3: setiap izin wajib dijelaskan tertulis di [tertulis], dan izin terlarang (internet,
 * kontak, lokasi, kamera, nomor telepon, penyimpanan) tetap gagal walaupun dijelaskan.
 */
fun periksaIzin(izin: List<String>, tertulis: Map<String, String>): List<String> = TODO("tugas 80")

/** AT-4: daftar pustaka (grup:nama) tidak boleh memuat SDK analitik, iklan, atau pelacak. */
fun periksaPustaka(modul: List<String>): List<String> = TODO("tugas 80")
