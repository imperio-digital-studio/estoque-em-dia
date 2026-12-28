package br.com.imperiodigital.estoqueemdia.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.imperiodigital.estoqueemdia.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

/** Campanha única de doação da Império Digital (a mesma em todos os apps). */
const val URL_DOACAO = "https://www.doativa.com/ajude-a-manter-o-orcamento-rapido-gratis-para-autonomos"

/** Logo do estúdio: coroa dourada + nome Império Digital. */
@Composable
fun LogoImperioDigital(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_estoqueemdia_mark),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Império Digital 👑", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Apps grátis para o Brasil",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Área fixa de doação: botão + QR Code da campanha única.
 * Doar é opcional e nunca trava nenhuma função do app.
 */
@Composable
fun ApoiarCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val qr = remember { qrBitmap(URL_DOACAO, 480) }
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Apoiar o app ❤️", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "O Estoque em Dia é grátis, sem mensalidade e sem propaganda. " +
                    "Se ele ajuda seu mercadinho, uma doação de R$ 5, R$ 10, R$ 15 ou outro valor " +
                    "na campanha única da Império Digital mantém todos os apps grátis. " +
                    "Doar nunca trava nenhuma função.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    bitmap = qr.asImageBitmap(),
                    contentDescription = "QR Code da campanha única da Império Digital",
                    modifier = Modifier
                        .size(112.dp)
                        .background(Color.White)
                        .padding(6.dp)
                        .semantics { contentDescription = "QR Code de doação" },
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Aponte a câmera de outro celular para o QR Code ou toque no botão:",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_DOACAO)))
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text("Doar na Doativa") }
                }
            }
        }
    }
}

private fun qrBitmap(text: String, size: Int): Bitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    return bitmap
}
