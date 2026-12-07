package com.example.ui.dialogs

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionEmeraldDark
import com.example.ui.theme.ActionRed
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import kotlinx.coroutines.delay

@Composable
fun CalmingGuideModalDialog(
    onDismiss: () -> Unit
) {
    var isBreathingActive by remember { mutableStateOf(true) }
    var breathPhase by remember { mutableStateOf("Inspire pelo nariz...") }
    var phaseColor by remember { mutableStateOf(ActionBlue) }
    var countdown by remember { mutableIntStateOf(4) }

    LaunchedEffect(isBreathingActive) {
        while (isBreathingActive) {
            // Inhale (4s)
            breathPhase = "Inspire suavemente..."
            phaseColor = ActionBlue
            for (i in 4 downTo 1) {
                countdown = i
                delay(1000)
            }

            // Hold (4s)
            breathPhase = "Segure o ar..."
            phaseColor = Color(0xFF8B5CF6)
            for (i in 4 downTo 1) {
                countdown = i
                delay(1000)
            }

            // Exhale (6s)
            breathPhase = "Solte devagar pela boca..."
            phaseColor = ActionEmerald
            for (i in 6 downTo 1) {
                countdown = i
                delay(1000)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "breath_scale")
    val scaleFactor by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_circle"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(26.dp)),
            color = SlateBackground,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ActionEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelfImprovement,
                                contentDescription = "Acalento e Socorro",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "GUIA DE ACALENTO",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = IndigoDark
                            )
                            Text(
                                text = "Regulação Sensorial & Primeiros Socorros",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = SlateTextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = SlateTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Breathing Visualizer Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, phaseColor.copy(alpha = 0.4f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "RESPIRAÇÃO GUIADA PARA ACALMAR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = phaseColor,
                            letterSpacing = 1.sp
                        )

                        // Animated Pulse Circle
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .scale(scaleFactor)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(phaseColor.copy(alpha = 0.25f), phaseColor.copy(alpha = 0.05f))
                                    )
                                )
                                .border(3.dp, phaseColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$countdown",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = phaseColor
                                )
                                Text(
                                    text = "segundos",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SlateTextSecondary
                                )
                            }
                        }

                        Text(
                            text = breathPhase,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // First Aid and Meltdown Sensory Guide Cards
                Text(
                    text = "DICAS RÁPIDAS PARA CRISE SENSORIAL / MELTDOWN",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoDark,
                    letterSpacing = 0.8.sp
                )

                CalmGuideItem(
                    icon = Icons.Default.Hearing,
                    title = "1. Reduzir Estímulos e Ruídos",
                    desc = "Vá para um local mais silencioso, use abafadores de ruído ou fones e diminua luzes fortes.",
                    color = ActionBlue
                )

                CalmGuideItem(
                    icon = Icons.Default.Visibility,
                    title = "2. Espaço Seguro & Sem Toque Brusco",
                    desc = "Não force contato físico nem pressione para conversar imediatamente. Dê tempo e espaço.",
                    color = Color(0xFF8B5CF6)
                )

                CalmGuideItem(
                    icon = Icons.Default.MedicalServices,
                    title = "3. Se Houver Crise Médica / Convulsão",
                    desc = "Deite a pessoa de lado para proteger a respiração, afaste objetos pontiagudos e ligue 192 (SAMU).",
                    color = ActionRed
                )

                CalmGuideItem(
                    icon = Icons.Default.CheckCircle,
                    title = "4. Hidratação & Contato Familiar",
                    desc = "Ofereça água em temperatura ambiente e contate o responsável listado no Crachá ICE.",
                    color = ActionEmerald
                )

                // Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_close_calming_guide"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoDark)
                ) {
                    Text(
                        text = "Entendido, Fechar Guia",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CalmGuideItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = desc,
                    fontSize = 11.5.sp,
                    color = SlateTextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
