package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionAmber
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionRed

@Composable
fun ActiveAlertBanner(
    activeAlert: Int?,
    onStopAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = activeAlert != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val (bgColor, title, desc, icon) = when (activeAlert) {
            1 -> Quadruple(
                ActionBlue,
                "LOCALIZAÇÃO ATIVA",
                "Transmitindo sinal e avisando contatos...",
                Icons.Default.LocationOn
            )
            2 -> Quadruple(
                ActionRed,
                "ALERTA MÁXIMO (SOS)",
                "Alerta disparado! Avisando contatos e sirene...",
                Icons.Default.Warning
            )
            3 -> Quadruple(
                ActionEmerald,
                "TRAVESSIA EM ANDAMENTO",
                "Emitindo alerta sonoro para veículos e pedestres...",
                Icons.Default.DirectionsWalk
            )
            4 -> Quadruple(
                ActionAmber,
                "GRAVANDO ÁUDIO DE EMERGÊNCIA",
                "Microfone ativo! Fale agora e toque em Parar para enviar...",
                Icons.Default.Mic
            )
            else -> Quadruple(
                ActionBlue,
                "ALERTA ATIVO",
                "Alerta ativado...",
                Icons.Default.Warning
            )
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(bgColor)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Icone Alerta",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )

                    Column {
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Button(
                    onClick = onStopAlert,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("stop_alert_button")
                ) {
                    Text(
                        text = "Parar / Enviar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
