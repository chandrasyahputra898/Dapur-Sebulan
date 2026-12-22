package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.chandrasyahputra898.dapur.inti.AngkaTetap
import io.github.chandrasyahputra898.dapur.inti.tulisRupiah
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

/** Angka terpanjang yang bisa diketik: satu digit lebih dari batas atas, supaya pesan "paling banyak" bisa muncul. */
private val PANJANG_KETIKAN_MAKS = AngkaTetap.UANG_BELANJA_MAKS.toString().length + 1

/**
 * Isian uang belanja: pilihan cepat (AW-2), ketik sendiri, dan pesan isian salah (10-Uang-Salah).
 * Dipakai Pertanyaan Awal dan lembar Ubah uang (11-Ubah-Uang). [ketikan] hanya angka; [onUbah]
 * menerima ketikan yang sudah dibersihkan.
 */
@Composable
internal fun IsianUangBelanja(ketikan: String, salah: String?, onUbah: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AngkaTetap.PILIHAN_CEPAT_UANG.chunked(2).forEach { baris ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                baris.forEach { rupiah ->
                    PilihanCepat(
                        rupiah = rupiah,
                        terpilih = ketikan.toIntOrNull() == rupiah,
                        onPilih = { onUbah(rupiah.toString()) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        IsianUangSendiri(
            ketikan = ketikan,
            salah = salah != null,
            onUbah = { baru -> onUbah(baru.filter { it in '0'..'9' }.trimStart('0').take(PANJANG_KETIKAN_MAKS)) },
        )
        salah?.let { PesanSalah(it) }
    }
}

/** Tombol pilihan cepat uang belanja (AW-2); yang terpilih hijau dengan koin bercentang. */
@Composable
private fun PilihanCepat(rupiah: Int, terpilih: Boolean, onPilih: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = 54.dp)
            .border(BorderStroke(2.dp, if (terpilih) WarnaDapur.HijauLogo else WarnaDapur.GarisPilihan), SUDUT)
            .background(if (terpilih) WarnaDapur.LatarHijauTerpilih else WarnaDapur.Putih, SUDUT)
            .selectable(selected = terpilih, role = Role.RadioButton, onClick = onPilih)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (terpilih) Icon(painter = painterResource(R.drawable.ikon_terpilih), contentDescription = null, tint = Color.Unspecified)
        Text(
            text = tulisRupiah(rupiah),
            style = HurufDapur.tombol,
            color = if (terpilih) WarnaDapur.HijauSebulan else WarnaDapur.ArangLogo,
        )
    }
}

@Composable
private fun IsianUangSendiri(ketikan: String, salah: Boolean, onUbah: (String) -> Unit) {
    val label = stringResource(R.string.ketik_uang_sendiri)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold), color = WarnaDapur.ArangLogo)
        OutlinedTextField(
            value = ketikan,
            onValueChange = onUbah,
            singleLine = true,
            isError = salah,
            textStyle = HurufDapur.langkahResep.copy(fontWeight = FontWeight.Bold, color = WarnaDapur.ArangLogo),
            placeholder = { Text(text = "Rp", style = HurufDapur.langkahResep, color = WarnaDapur.TeksRedup) },
            visualTransformation = TampilanRupiah,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            shape = SUDUT,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = WarnaDapur.Putih,
                focusedContainerColor = WarnaDapur.Putih,
                errorContainerColor = WarnaDapur.Putih,
                unfocusedBorderColor = WarnaDapur.GarisTegas,
                focusedBorderColor = WarnaDapur.ArangLogo,
                errorBorderColor = WarnaDapur.CokelatTepiPanci,
                cursorColor = WarnaDapur.ArangLogo,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .semantics { contentDescription = label },
        )
    }
}

/** Pesan isian salah (10-Uang-Salah), dibacakan pembaca layar begitu muncul. */
@Composable
internal fun PesanSalah(pesan: String) {
    Row(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = painterResource(R.drawable.ikon_peringatan), contentDescription = null, tint = WarnaDapur.CokelatTepiPanci)
        Text(text = pesan, style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.CokelatTepiPanci)
    }
}
