package com.example.ui.dialogs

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessible
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.UserProfile
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionRed
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary

data class BadgeThemeOption(
    val id: String,
    val label: String,
    val primaryColor: Color,
    val darkColor: Color,
    val lightColor: Color
)

data class BadgeSymbolOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIdCardModalDialog(
    userProfile: UserProfile?,
    onSaveIdCard: (
        name: String,
        condition: String,
        documentNumber: String,
        birthDate: String,
        cidCode: String,
        bloodType: String,
        allergies: String,
        medicalNotes: String,
        guardianName: String,
        guardianPhone: String,
        badgeTheme: String,
        badgeSymbol: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val initial = userProfile ?: UserProfile()

    var name by remember { mutableStateOf(initial.name) }
    var condition by remember { mutableStateOf(initial.condition) }
    var documentNumber by remember { mutableStateOf(initial.documentNumber) }
    var birthDate by remember { mutableStateOf(initial.birthDate) }
    var cidCode by remember { mutableStateOf(initial.cidCode) }
    var bloodType by remember { mutableStateOf(if (initial.bloodType.isNotBlank()) initial.bloodType else "O+") }
    var allergies by remember { mutableStateOf(initial.allergies) }
    var medicalNotes by remember { mutableStateOf(initial.medicalNotes) }
    var guardianName by remember { mutableStateOf(initial.guardianName) }
    var guardianPhone by remember { mutableStateOf(initial.guardianPhone) }
    var badgeTheme by remember { mutableStateOf(if (initial.badgeTheme.isNotBlank()) initial.badgeTheme else "indigo") }
    var badgeSymbol by remember { mutableStateOf(if (initial.badgeSymbol.isNotBlank()) initial.badgeSymbol else "accessibility") }

    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Não informado")
    var bloodTypeExpanded by remember { mutableStateOf(false) }

    val commonConditions = listOf(
        "Autismo (TEA)",
        "Deficiência Visual",
        "Baixa Visão",
        "Deficiência Oculta",
        "Surdocegueira",
        "Deficiência Auditiva",
        "Síndrome de Down",
        "Mobilidade Reduzida"
    )

    val badgeThemes = listOf(
        BadgeThemeOption("indigo", "Azul Real", Color(0xFF2563EB), Color(0xFF1E3A8A), Color(0xFFDBEAFE)),
        BadgeThemeOption("emerald", "Verde Inclusão", Color(0xFF059669), Color(0xFF064E3B), Color(0xFFD1FAE5)),
        BadgeThemeOption("purple", "Roxo Neurodiverso", Color(0xFF7C3AED), Color(0xFF4C1D95), Color(0xFFEDE9FE)),
        BadgeThemeOption("dark", "Alto Contraste", Color(0xFF0F172A), Color(0xFF020617), Color(0xFF334155)),
        BadgeThemeOption("amber", "Girassol Dourado", Color(0xFFD97706), Color(0xFF78350F), Color(0xFFFEF3C7)),
        BadgeThemeOption("rose", "Médico Alerta", Color(0xFFDC2626), Color(0xFF7F1D1D), Color(0xFFFEE2E2))
    )

    val badgeSymbols = listOf(
        BadgeSymbolOption("accessibility", "Acessibilidade", Icons.Default.Accessible),
        BadgeSymbolOption("sunflower", "Girassol", Icons.Default.WbSunny),
        BadgeSymbolOption("puzzle", "Autismo (TEA)", Icons.Default.Extension),
        BadgeSymbolOption("vision", "Baixa Visão", Icons.Default.Visibility),
        BadgeSymbolOption("medical", "Cruz Médica", Icons.Default.LocalHospital)
    )

    val currentThemeOption = badgeThemes.firstOrNull { it.id == badgeTheme } ?: badgeThemes.first()
    val currentSymbolOption = badgeSymbols.firstOrNull { it.id == badgeSymbol } ?: badgeSymbols.first()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(26.dp)),
            color = SlateBackground,
            shadowElevation = 18.dp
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(currentThemeOption.darkColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Configurar Crachá Digital",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "Identificação, Amparo Legal & Estilo",
                                fontSize = 11.sp,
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
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar", tint = SlateTextPrimary)
                    }
                }

                // ==========================================
                // PRÉ-VISUALIZAÇÃO DO CRACHÁ EM TEMPO REAL
                // ==========================================
                Text(
                    text = "PRÉ-VISUALIZAÇÃO AO VIVO DO CRACHÁ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentThemeOption.darkColor
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.5.dp, currentThemeOption.primaryColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Badge Header with theme
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(currentThemeOption.darkColor, currentThemeOption.primaryColor)
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = currentSymbolOption.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "DOCUMENTO DIGITAL ICE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        letterSpacing = 0.8.sp
                                    )
                                }

                                if (cidCode.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.White.copy(alpha = 0.25f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "CID: $cidCode",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // User Info Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(currentThemeOption.darkColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = currentSymbolOption.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name.ifBlank { "Nome do Usuário" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                                Text(
                                    text = condition.ifBlank { "Condição de Acessibilidade" },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentThemeOption.primaryColor
                                )
                                if (documentNumber.isNotBlank()) {
                                    Text(
                                        text = "DOC/CIPTEA: $documentNumber",
                                        fontSize = 10.sp,
                                        color = Color(0xFF475569),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Compact Info Badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ActionRed.copy(alpha = 0.1f))
                                    .padding(6.dp)
                            ) {
                                Column {
                                    Text("SANGUE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ActionRed)
                                    Text(bloodType, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .padding(6.dp)
                            ) {
                                Column {
                                    Text("ALERGIAS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                    Text(
                                        allergies.ifBlank { "Nenhuma" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        maxLines = 1
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ActionEmerald.copy(alpha = 0.12f))
                                    .padding(6.dp)
                            ) {
                                Column {
                                    Text("RESPONSÁVEL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = ActionEmerald)
                                    Text(
                                        guardianName.ifBlank { "Cadastrado" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // ==========================================
                // 1. TEMA DE CORES E SÍMBOLO
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "1. TEMA E COR DO CRACHÁ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        badgeThemes.take(3).forEach { theme ->
                            FilterChip(
                                selected = badgeTheme == theme.id,
                                onClick = { badgeTheme = theme.id },
                                label = { Text(theme.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        badgeThemes.drop(3).forEach { theme ->
                            FilterChip(
                                selected = badgeTheme == theme.id,
                                onClick = { badgeTheme = theme.id },
                                label = { Text(theme.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Símbolo do Crachá
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SÍMBOLO DE IDENTIFICAÇÃO",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        badgeSymbols.forEach { sym ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (badgeSymbol == sym.id) currentThemeOption.primaryColor else Color.White)
                                    .border(
                                        1.5.dp,
                                        if (badgeSymbol == sym.id) currentThemeOption.darkColor else Color(0xFFCBD5E1),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { badgeSymbol = sym.id }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = sym.icon,
                                        contentDescription = sym.label,
                                        tint = if (badgeSymbol == sym.id) Color.White else Color(0xFF334155),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = sym.label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (badgeSymbol == sym.id) Color.White else Color(0xFF334155),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // ==========================================
                // 2. DADOS PESSOAIS & DOCUMENTOS
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "2. DADOS PESSOAIS & DOCUMENTOS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Completo do Titular") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_name"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = documentNumber,
                            onValueChange = { documentNumber = it },
                            label = { Text("CPF / Cartão SUS / CIPTEA") },
                            placeholder = { Text("Ex: 123.456.789-00") },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("input_idcard_doc"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = birthDate,
                            onValueChange = { birthDate = it },
                            label = { Text("Nascimento") },
                            placeholder = { Text("dd/mm/aaaa") },
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("input_idcard_birth"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                HorizontalDivider()

                // ==========================================
                // 3. CONDIÇÃO & CÓDIGO CID
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Accessible, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "3. CONDIÇÃO DE ACESSIBILIDADE & CID",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    OutlinedTextField(
                        value = condition,
                        onValueChange = { condition = it },
                        label = { Text("Condição Principal / Diagnóstico") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_condition"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Quick Chips for Common Conditions
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Sugestões rápidas de condição:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            commonConditions.take(3).forEach { cond ->
                                FilterChip(
                                    selected = condition == cond,
                                    onClick = { condition = cond },
                                    label = { Text(cond, fontSize = 9.5.sp) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cidCode,
                        onValueChange = { cidCode = it },
                        label = { Text("Código CID / Número do Laudo (Opcional)") },
                        placeholder = { Text("Ex: F84.0 (TEA), H54.0 (Baixa Visão)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_cid"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                HorizontalDivider()

                // ==========================================
                // 4. SAÚDE, TIPO SANGUÍNEO & PROTOCOLO DE CRISE
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.LocalHospital, contentDescription = null, tint = ActionRed, modifier = Modifier.size(20.dp))
                        Text(
                            text = "4. INFORMAÇÕES MÉDICAS & PROTOCOLO DE CRISE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    // Blood Type Selector
                    ExposedDropdownMenuBox(
                        expanded = bloodTypeExpanded,
                        onExpandedChange = { bloodTypeExpanded = !bloodTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = bloodType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo Sanguíneo") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Bloodtype, contentDescription = null, tint = ActionRed)
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodTypeExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = bloodTypeExpanded,
                            onDismissRequest = { bloodTypeExpanded = false }
                        ) {
                            bloodTypes.forEach { bt ->
                                DropdownMenuItem(
                                    text = { Text(bt, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        bloodType = bt
                                        bloodTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it },
                        label = { Text("Alergias e Medicamentos de Uso Contínuo") },
                        placeholder = { Text("Ex: Dipirona, Penicilina, Insulina diária...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_allergies"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = medicalNotes,
                        onValueChange = { medicalNotes = it },
                        label = { Text("Instruções de Crise (Como me ajudar)") },
                        placeholder = { Text("Ex: Não me toque sem avisar, leve para local silencioso, me ofereça fone abafador...") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_notes"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                HorizontalDivider()

                // ==========================================
                // 5. CONTATO DO RESPONSÁVEL / ICE
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = ActionEmerald, modifier = Modifier.size(20.dp))
                        Text(
                            text = "5. RESPONSÁVEL / TUTOR DE EMERGÊNCIA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    OutlinedTextField(
                        value = guardianName,
                        onValueChange = { guardianName = it },
                        label = { Text("Nome do Responsável") },
                        placeholder = { Text("Ex: Carlos Silva (Pai/Tutor)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_guardian_name"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = guardianPhone,
                        onValueChange = { guardianPhone = it },
                        label = { Text("Telefone / WhatsApp de Emergência") },
                        placeholder = { Text("Ex: +55 11 99999-8888") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_idcard_guardian_phone"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                HorizontalDivider()

                // ==========================================
                // SAVE & ACTIONS
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveIdCard(
                                name,
                                condition,
                                documentNumber,
                                birthDate,
                                cidCode,
                                bloodType,
                                allergies,
                                medicalNotes,
                                guardianName,
                                guardianPhone,
                                badgeTheme,
                                badgeSymbol
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(52.dp)
                            .testTag("btn_save_id_card_config"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentThemeOption.primaryColor,
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White)
                            Text("Salvar Crachá", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.7f)
                            .height(52.dp)
                            .testTag("btn_cancel_id_card_config"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF64748B),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Cancelar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
