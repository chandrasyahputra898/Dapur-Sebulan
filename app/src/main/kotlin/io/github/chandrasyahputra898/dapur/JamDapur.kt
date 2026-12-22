package io.github.chandrasyahputra898.dapur

import androidx.annotation.VisibleForTesting
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

/** Jam yang dipakai aplikasi: "hari ini" mengikuti tanggal di HP dan berganti pukul 00.00 (HI-24). */
object JamDapur {
    @Volatile
    @VisibleForTesting
    var jam: Clock = Clock.systemDefaultZone()

    fun hariIni(): LocalDate = LocalDate.now(jam)

    fun sekarang(): LocalDateTime = LocalDateTime.now(jam)
}
