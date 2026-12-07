package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.SlateTextPrimary

@Composable
fun HelpModalDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp)),
            color = Color.White
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ActionBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Help,
                                    contentDescription = null,
                                    tint = ActionBlue
                                )
                            }
                            Text(
                                text = "Como usar o GuiaAlerta",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateTextPrimary
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "1. Localização Atual (Volume +)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionBlue
                        )
                        Text(
                            text = "Informa sua posição geográfica atual por voz viva e envia mensagem automática com coordenadas para seus contatos de emergência via WhatsApp.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                item { HorizontalDivider() }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "2. Pedido de Socorro (Volume -)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                        Text(
                            text = "Dispara alarme visual intenso, vibração contínua de emergência, voz de socorro em alto volume e envia SOS com localização imediata para o WhatsApp dos contatos.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                item { HorizontalDivider() }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "3. Aviso de Travessia (Agitar / Power)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                        Text(
                            text = "Emite som e alerta falado alto para pedestres e veículos ao seu redor informando que você está atravessando a via.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                item { HorizontalDivider() }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "4. Instalação em Outro Celular (APK)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoDark
                        )
                        Text(
                            text = "Você pode compartilhar o instalador do aplicativo (arquivo APK) diretamente via WhatsApp, Quick Share ou Bluetooth através de Configurações ou da aba Ficha & Histórico, permitindo instalar o GuiaAlerta em qualquer outro aparelho Android sem precisar de loja de aplicativos.",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                item { HorizontalDivider() }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Atalhos Físicos: Você pode acionar as funções a qualquer momento pressionando os botões de Volume (+) para Localização, Volume (-) para Socorro, ou Agitando o celular / Botão Power para Travessia!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateTextPrimary
                        )
                    }
                }
            }
        }
    }
}
