package io.github.chandrasyahputra898.dapur

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chandrasyahputra898.dapur.tema.HurufDapur
import io.github.chandrasyahputra898.dapur.tema.WarnaDapur

/** 00-Pembuka: logo lengkap dan kalimat pembuka selama konten dimuat. */
@Composable
fun LayarPembuka() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarnaDapur.LatarLayar)
            .safeDrawingPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painter = painterResource(R.drawable.logo_dapur), contentDescription = null, modifier = Modifier.size(202.dp, 220.dp))
        Image(
            painter = painterResource(R.drawable.nama_aplikasi),
            contentDescription = stringResource(R.string.nama_aplikasi),
            modifier = Modifier.size(268.dp, 38.dp),
        )
        Text(
            text = stringResource(R.string.kalimat_pembuka),
            style = HurufDapur.isi.copy(fontSize = 18.sp),
            color = WarnaDapur.TeksRedup,
            textAlign = TextAlign.Center,
        )
    }
}
