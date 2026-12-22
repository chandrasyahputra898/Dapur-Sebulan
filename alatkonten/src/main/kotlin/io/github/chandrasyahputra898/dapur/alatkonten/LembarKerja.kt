package io.github.chandrasyahputra898.dapur.alatkonten

/**
 * Satu baris data di lembar kerja. [nomor] sama dengan nomor baris di Google Sheets (judul kolom
 * di baris 1), supaya pesan kesalahan bisa langsung dicari pemilik. [sel] berisi teks setiap
 * kolom: angka ditulis tanpa ".0", centang menjadi TRUE atau FALSE.
 */
data class Baris(val nomor: Int, val sel: Map<String, String>)

/** Satu tab: judul kolom di baris 1 dan baris data yang tidak kosong. */
data class Tab(val judul: List<String>, val baris: List<Baris>)

/** Seluruh lembar kerja, menurut nama tab. */
data class LembarKerja(val tab: Map<String, Tab>)
