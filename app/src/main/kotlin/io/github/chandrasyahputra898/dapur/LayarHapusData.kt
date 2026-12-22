package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

/**
 * 62-Hapus-Data: menanyakan sekali lagi sebelum menghapus semua data ibu (AT-2). Tombol yang aman
 * ("Tidak jadi") paling menonjol; "Ya, hapus semua" berupa tulisan supaya tidak terketuk tanpa sengaja.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LembarHapusData(onTutup: () -> Unit, onHapus: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarnaDapur.LatarLayar,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.hapus_semua_data_judul),
                    style = HurufDapur.judulLayar,
                    color = WarnaDapur.ArangLogo,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onTutup, modifier = Modifier.size(48.dp)) {
                    Icon(painter = painterResource(R.drawable.ikon_tutup), contentDescription = stringResource(R.string.tutup), tint = WarnaDapur.ArangLogo)
                }
            }
            Text(text = stringResource(R.string.hapus_data_hilang), style = HurufDapur.isi, color = WarnaDapur.ArangLogo)
            Text(text = stringResource(R.string.hapus_data_tetap), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold), color = WarnaDapur.ArangLogo)
            TombolGaris(teks = stringResource(R.string.tidak_jadi), onClick = onTutup, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp))
            TextButton(
                onClick = onHapus,
                colors = ButtonDefaults.textButtonColors(contentColor = WarnaDapur.CokelatTepiPanci),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Icon(painter = painterResource(R.drawable.ikon_hapus), contentDescription = null, modifier = Modifier.size(21.dp))
                Spacer(modifier = Modifier.width(7.dp))
                Text(text = stringResource(R.string.ya_hapus_semua), style = HurufDapur.isi.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
