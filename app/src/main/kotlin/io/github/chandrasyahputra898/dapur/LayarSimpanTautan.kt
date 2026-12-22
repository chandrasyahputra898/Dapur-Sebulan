package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.inti.judulSimpanan
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

/** Tanda setiap baris di tab Simpanan, untuk tes. */
internal const val TAG_BARIS_SIMPANAN = "baris_simpanan"

/** Teks yang dibagikan aplikasi lain ke Dapur Sebulan dan judul dari aplikasi pengirimnya (SM-1). */
data class TautanDibagikan(val teks: String, val judulPengirim: String?)

/** Supaya lembar simpan tetap terbuka setelah layar diputar. */
internal val SimpanDibagikan: Saver<TautanDibagikan?, Any> = listSaver(
    save = { d -> if (d == null) emptyList() else listOf(d.teks, d.judulPengirim.orEmpty()) },
    restore = { l -> if (l.isEmpty()) null else TautanDibagikan(l[0], l[1].ifEmpty { null }) },
)

/**
 * 45-Simpan-Tautan: "Simpan resep ini?" untuk [tautan]. Judul terisi dari aplikasi pengirim kalau
 * ada (kecuali isinya tautan itu sendiri) dan boleh diubah atau dikosongkan (SM-3); nama situsnya
 * tampil di bawah. [onSimpan] menerima judul akhir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LembarSimpanTautan(tautan: String, judulPengirim: String?, onTutup: () -> Unit, onSimpan: (String) -> Unit) {
    val situs = judulSimpanan(null, null, tautan)
    var ketikan by rememberSaveable(tautan) {
        mutableStateOf(judulPengirim?.trim()?.takeIf { it.isNotEmpty() && !it.contains(tautan, ignoreCase = true) }.orEmpty())
    }
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = WarnaDapur.LatarLayar,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.simpan_resep_ini),
                    style = HurufDapur.judulLayar.copy(fontSize = 23.sp, lineHeight = 29.sp),
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            val label = stringResource(R.string.beri_judul)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = label, style = HurufDapur.isi.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
                OutlinedTextField(
                    value = ketikan,
                    onValueChange = { ketikan = it.take(PANJANG_JUDUL_MAKS) },
                    singleLine = true,
                    textStyle = HurufDapur.isi.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = WarnaDapur.ArangLogo),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    shape = SUDUT,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = WarnaDapur.Putih,
                        focusedContainerColor = WarnaDapur.Putih,
                        unfocusedBorderColor = WarnaDapur.GarisTegas,
                        focusedBorderColor = WarnaDapur.ArangLogo,
                        cursorColor = WarnaDapur.ArangLogo,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = label },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painter = painterResource(R.drawable.ikon_bagikan), contentDescription = null, tint = WarnaDapur.TeksRedup, modifier = Modifier.size(22.dp))
                Text(text = situs, style = HurufDapur.isi.copy(fontWeight = FontWeight.SemiBold), color = WarnaDapur.TeksRedup)
            }
            TombolUtama(
                teks = stringResource(R.string.simpan),
                ikon = R.drawable.ikon_simpanan,
                onClick = { onSimpan(judulSimpanan(ketikan, judulPengirim, tautan)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(text = stringResource(R.string.hanya_tautan), style = HurufDapur.keterangan, color = WarnaDapur.TeksRedup)
        }
    }
}

/** Judul simpanan cukup satu baris pendek. */
private const val PANJANG_JUDUL_MAKS = 120
