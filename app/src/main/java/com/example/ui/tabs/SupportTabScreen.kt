package com.example.ui.tabs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pix
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manager.PixPayloadGenerator
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionEmeraldDark
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary

@Composable
fun SupportTabScreen(
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pixEmailKey = PixPayloadGenerator.DEFAULT_PIX_KEY

    var emailCopied by remember { mutableStateOf(false) }
    var brCodeCopied by remember { mutableStateOf(false) }
    var selectedAmount by remember { mutableStateOf<Double?>(null) }
    var qrCodeVisible by remember { mutableStateOf(false) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var generatedBrCode by remember { mutableStateOf("") }

    val amountOptions: List<Pair<Double?, String>> = listOf(
        null to "Valor Livre",
        5.0 to "R$ 5",
        10.0 to "R$ 10",
        25.0 to "R$ 25",
        50.0 to "R$ 50"
    )

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun buildAndShowQrCode(amount: Double?) {
        val brCode = PixPayloadGenerator.generatePixPayload(
            pixKey = pixEmailKey,
            merchantName = "GuiaAlerta",
            merchantCity = "Brasil",
            amount = amount
        )
        generatedBrCode = brCode
        qrBitmap = PixPayloadGenerator.generateQrCodeBitmap(brCode, sizePx = 560)
        qrCodeVisible = true
        brCodeCopied = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(IndigoDark, IndigoPrimary)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolunteerActivism,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Apoie o GuiaAlerta",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "Contribuição 100% Voluntária",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Text(
                        text = "Sua doação voluntária ajuda a custear a manutenção deste aplicativo de acessibilidade gratuito e impulsiona o desenvolvimento de novos projetos sociais e inclusivos.",
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.95f),
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Option 1: Copy & Paste PIX Key (E-mail)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, ActionEmerald.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Pix,
                        contentDescription = null,
                        tint = ActionEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "CHAVE PIX (E-MAIL)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = ActionEmeraldDark,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Copie o e-mail abaixo para colar no aplicativo do seu banco",
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )
                    }
                }

                // Selectable email box for manual copy/paste or one-tap copy
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ActionEmerald.copy(alpha = 0.08f))
                        .border(1.dp, ActionEmerald.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SelectionContainer {
                        Text(
                            text = pixEmailKey,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SlateTextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("text_pix_email_key")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            copyToClipboard("Chave Pix GuiaAlerta", pixEmailKey)
                            emailCopied = true
                            onNotify("Chave Pix ($pixEmailKey) copiada! Cole no app do seu banco.")
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (emailCopied) ActionEmeraldDark else ActionEmerald,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("btn_copy_pix_email")
                    ) {
                        Icon(
                            imageVector = if (emailCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                            contentDescription = "Copiar Chave Pix",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (emailCopied) "E-mail Copiado!" else "Copiar E-mail Pix",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Apoie a manutenção do app GuiaAlerta e novos projetos de acessibilidade! Chave Pix (E-mail): $pixEmailKey"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Chave Pix"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("btn_share_pix_key")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartilhar Chave Pix",
                            tint = IndigoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Option 2: Generate PIX QR Code
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, IndigoPrimary.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "GERAR QR CODE PIX",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = IndigoDark,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Escolha um valor sugerido (ou deixe livre) e gere o QR Code",
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )
                    }
                }

                // Amount Chips (2 neat rows)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    amountOptions.take(3).forEach { (amt, label) ->
                        FilterChip(
                            selected = selectedAmount == amt,
                            onClick = {
                                selectedAmount = amt
                                if (qrCodeVisible) {
                                    buildAndShowQrCode(amt)
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    amountOptions.drop(3).forEach { (amt, label) ->
                        FilterChip(
                            selected = selectedAmount == amt,
                            onClick = {
                                selectedAmount = amt
                                if (qrCodeVisible) {
                                    buildAndShowQrCode(amt)
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }

                Button(
                    onClick = {
                        buildAndShowQrCode(selectedAmount)
                        onNotify("QR Code Pix gerado para $pixEmailKey!")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndigoPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_generate_pix_qr")
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (qrCodeVisible) "Atualizar QR Code Pix" else "Gerar QR Code Pix",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(visible = qrCodeVisible && qrBitmap != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        qrBitmap?.let { bmp ->
                            Surface(
                                modifier = Modifier
                                    .size(220.dp)
                                    .testTag("img_pix_qrcode"),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(2.dp, IndigoPrimary.copy(alpha = 0.25f)),
                                shadowElevation = 3.dp
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "QR Code Pix para $pixEmailKey",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp)
                                )
                            }
                        }

                        Text(
                            text = if (selectedAmount == null) {
                                "Escaneie no aplicativo do banco (Valor Livre)"
                            } else {
                                "Escaneie no app do banco • R$ ${"%.2f".format(selectedAmount).replace('.', ',')}"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IndigoDark,
                            textAlign = TextAlign.Center
                        )

                        OutlinedButton(
                            onClick = {
                                copyToClipboard("Pix Copia e Cola GuiaAlerta", generatedBrCode)
                                brCodeCopied = true
                                onNotify("Código Pix Copia e Cola copiado!")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_copy_pix_brcode")
                        ) {
                            Icon(
                                imageVector = if (brCodeCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                                contentDescription = "Copiar Código Pix Copia e Cola",
                                tint = if (brCodeCopied) ActionEmerald else ActionBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (brCodeCopied) "Código Pix Copiado!" else "Copiar Pix Copia e Cola",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (brCodeCopied) ActionEmerald else ActionBlue
                            )
                        }
                    }
                }
            }
        }

        // Gratitude Footer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = IndigoLight.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = IndigoPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Muito obrigado pelo apoio! Cada contribuição fortalece a continuidade do GuiaAlerta e novas ferramentas gratuitas de inclusão.",
                    fontSize = 11.5.sp,
                    color = IndigoDark,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
