package com.example.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmergencyContact
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionEmeraldDark
import com.example.ui.theme.ActionRed
import com.example.ui.theme.ActionRedDark
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary

data class EmergencyServiceItem(
    val number: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

@Composable
fun EmergencyDialTabScreen(
    contacts: List<EmergencyContact>,
    guardianName: String,
    guardianPhone: String,
    onCallNumber: (String) -> Unit,
    onOpenSirenTool: () -> Unit,
    onOpenIdCard: () -> Unit,
    onShareGpsLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val publicServices = listOf(
        EmergencyServiceItem(
            number = "192",
            name = "SAMU - 192",
            description = "Ambulância e Emergência Médica Pré-Hospitalar",
            icon = Icons.Default.LocalHospital,
            gradient = listOf(ActionRed, ActionRedDark)
        ),
        EmergencyServiceItem(
            number = "190",
            name = "Polícia Militar - 190",
            description = "Segurança Pública, Socorro e Ocorrências",
            icon = Icons.Default.LocalPolice,
            gradient = listOf(ActionBlue, ActionBlueDark)
        ),
        EmergencyServiceItem(
            number = "193",
            name = "Corpo de Bombeiros - 193",
            description = "Resgate de Acidentes, Afogamento e Fogo",
            icon = Icons.Default.Warning,
            gradient = listOf(Color(0xFFEA580C), Color(0xFFC2410C))
        ),
        EmergencyServiceItem(
            number = "199",
            name = "Defesa Civil - 199",
            description = "Desastres Naturais, Alagamentos e Riscos",
            icon = Icons.Default.Shield,
            gradient = listOf(Color(0xFF0D9488), Color(0xFF0F766E))
        ),
        EmergencyServiceItem(
            number = "100",
            name = "Direitos Humanos - 100",
            description = "Apoio e Proteção à Pessoa com Deficiência",
            icon = Icons.Default.Security,
            gradient = listOf(IndigoPrimary, IndigoDark)
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Safety Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Siren Tool Quick Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenSirenTool() }
                        .testTag("dial_screen_siren_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ActionRed.copy(alpha = 0.12f)),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, ActionRed.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = ActionRed,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Sirene / Alarme",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionRedDark
                        )
                    }
                }

                // ID Card Quick Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenIdCard() }
                        .testTag("dial_screen_id_card_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IndigoLight),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, IndigoPrimary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = IndigoDark,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Crachá ICE",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoDark
                        )
                    }
                }

                // GPS Location Share Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onShareGpsLocation() }
                        .testTag("dial_screen_gps_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ActionEmerald.copy(alpha = 0.12f)),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, ActionEmerald.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ActionEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Enviar GPS",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionEmeraldDark
                        )
                    }
                }
            }
        }
        // Section: Personal Emergency Contacts
        item {
            Text(
                text = "SEUS CONTATOS DE CONFIANÇA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = IndigoDark,
                letterSpacing = 1.sp
            )
        }

        if (guardianPhone.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onCallNumber(guardianPhone) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ActionEmerald.copy(alpha = 0.12f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ActionEmerald)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ActionEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = if (guardianName.isNotBlank()) guardianName else "Responsável Principal",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = guardianPhone,
                                    fontSize = 13.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = { onCallNumber(guardianPhone) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionEmerald,
                                contentColor = Color.White
                            )
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Ligar",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Ligar", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        if (contacts.isNotEmpty()) {
            items(contacts) { contact ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCallNumber(contact.phone) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(IndigoLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = IndigoDark
                                )
                            }
                            Column {
                                Text(text = contact.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(text = contact.phone, fontSize = 12.sp, color = Color.Black)
                            }
                        }

                        Button(
                            onClick = { onCallNumber(contact.phone) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IndigoPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Ligar",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Ligar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Section: Public Emergency Services
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SERVIÇOS PÚBLICOS DE EMERGÊNCIA (BRASIL)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = IndigoDark,
                letterSpacing = 1.sp
            )
        }

        items(publicServices) { service ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCallNumber(service.number) }
                    .testTag("dial_${service.number}"),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(service.gradient))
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
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = service.icon,
                                    contentDescription = service.name,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = service.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = service.description,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Discar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateTextPrimary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
