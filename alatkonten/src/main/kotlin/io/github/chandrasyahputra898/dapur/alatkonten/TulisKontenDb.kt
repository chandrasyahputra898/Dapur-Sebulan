package io.github.chandrasyahputra898.dapur.alatkonten

import java.nio.file.Path

/** Versi skema konten.db, disimpan di PRAGMA user_version untuk Room (tugas 51). */
const val VERSI_SKEMA_KONTEN = 1

/** Menulis [isi] ke [tujuan] sebagai konten.db baru. Berkas lama di [tujuan] diganti utuh. */
fun tulisKontenDb(isi: IsiKontenDb, tujuan: Path): Unit = TODO("Tulis konten.db belum dibuat (tugas 49)")
