package io.github.chandrasyahputra898.dapur.inti

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tautan dan judul dari teks yang dibagikan ke Dapur Sebulan (SM-2, SM-3). */
class TautanSimpananTest {
    @Test
    fun `T-SM-1 tautan diambil dari tengah teks`() {
        assertEquals("https://contoh.id/abc", ambilTautan("Enak banget https://contoh.id/abc coba deh"))
    }

    @Test
    fun `SM-2 tautan pertama yang diambil, http juga boleh, huruf besar di skema tetap dikenali`() {
        assertEquals("http://satu.id/a", ambilTautan("http://satu.id/a lalu https://dua.id/b"))
        assertEquals("HTTPS://Contoh.id/Abc?x=1&y=2#langkah", ambilTautan("Lihat:HTTPS://Contoh.id/Abc?x=1&y=2#langkah"))
        assertEquals("https://contoh.id/abc", ambilTautan("ftp://lain.id/x dan https://contoh.id/abc"))
        assertEquals("https://contoh.id/abc", ambilTautan("baris satu\nhttps://contoh.id/abc\nbaris tiga"))
    }

    @Test
    fun `SM-2 tanda baca penutup kalimat tidak ikut, kurung yang berpasangan tetap ikut`() {
        assertEquals("https://contoh.id/abc", ambilTautan("Coba ini https://contoh.id/abc."))
        assertEquals("https://contoh.id/abc", ambilTautan("(https://contoh.id/abc), enak!"))
        assertEquals("https://contoh.id/abc", ambilTautan("\"https://contoh.id/abc\"?"))
        assertEquals("https://contoh.id/sayur_(asem)", ambilTautan("https://contoh.id/sayur_(asem)"))
    }

    @Test
    fun `T-SM-2 teks tanpa tautan yang bisa disimpan menghasilkan null`() {
        assertNull(ambilTautan("Enak banget, coba deh"))
        assertNull(ambilTautan(""))
        assertNull(ambilTautan("www.contoh.id/abc tanpa skema"))
        assertNull(ambilTautan("https:// kosong"))
        assertNull(ambilTautan("https://."))
        assertNull(ambilTautan("bukanhttps://contoh.id/abc"))
    }

    @Test
    fun `SM-3 judul dari isian ibu lebih dulu, dirapikan`() {
        assertEquals("Sayur asem ibu", judulSimpanan("  Sayur asem ibu  ", "Resep Sayur Asem", "https://www.youtube.com/watch?v=1"))
    }

    @Test
    fun `SM-3 isian kosong memakai judul dari aplikasi pengirim`() {
        assertEquals("Resep Sayur Asem", judulSimpanan("   ", " Resep Sayur Asem ", "https://www.youtube.com/watch?v=1"))
        assertEquals("Resep Sayur Asem", judulSimpanan(null, "Resep Sayur Asem", "https://www.youtube.com/watch?v=1"))
    }

    @Test
    fun `SM-3 judul pengganti nama situs tanpa www, m, port, atau nama pengguna`() {
        assertEquals("youtube.com", judulSimpanan(null, null, "https://www.youtube.com/watch?v=1"))
        assertEquals("youtube.com", judulSimpanan("", " ", "https://m.youtube.com/watch?v=1"))
        assertEquals("contoh.id", judulSimpanan(null, null, "HTTP://ibu@Contoh.ID:8080/resep"))
        assertEquals("youtu.be", judulSimpanan(null, null, "https://youtu.be/abc"))
        assertEquals("contoh.id", judulSimpanan(null, null, "https://contoh.id"))
        // Judul pengirim yang isinya tautan itu sendiri bukan judul.
        assertEquals("contoh.id", judulSimpanan(null, "https://contoh.id/abc", "https://contoh.id/abc"))
        assertEquals("contoh.id", judulSimpanan(null, "Lihat https://contoh.id/abc", "https://contoh.id/abc"))
    }
}
