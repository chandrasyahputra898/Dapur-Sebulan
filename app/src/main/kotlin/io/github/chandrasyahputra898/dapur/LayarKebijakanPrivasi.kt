package io.github.chandrasyahputra898.dapur

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

/**
 * AT-2: kebijakan privasi singkat di dalam aplikasi, supaya bisa dibaca tanpa internet dan tanpa
 * situs sendiri. Isinya mengikuti AT-3, AT-4, DT-4, dan PG-2.
 */
@Composable
internal fun LayarKebijakanPrivasi(onKembali: () -> Unit) {
    BackHandler(onBack = onKembali)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        KepalaKembali(judul = stringResource(R.string.kebijakan_privasi), onKembali = onKembali)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            listOf(
                stringResource(R.string.privasi_tanpa_data_pribadi),
                stringResource(R.string.privasi_tanpa_internet),
                stringResource(R.string.privasi_tanpa_pelacak),
                stringResource(R.string.privasi_cadangan),
                stringResource(R.string.privasi_tautan),
                stringResource(R.string.privasi_notifikasi),
                stringResource(R.string.privasi_kontak, InfoRilis.KONTAK_BANTUAN),
            ).forEach { Text(text = it, style = HurufDapur.isi, color = WarnaDapur.ArangLogo) }
        }
    }
}
