package com.example.ui.dialogs

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserProfile
import com.example.ui.components.ActionButtonCard
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionRed
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigModalDialog(
    userProfile: UserProfile?,
    onSaveConfig: (
        condition: String,
        volume: Float,
        vibrationIntensity: String,
        highContrast: Boolean,
        flashlightEnabled: Boolean,
        sirenEnabled: Boolean,
        buttonSize: String,
        buttonModel: String,
        buttonShape: String
    ) -> Unit,
    onTestSpeech: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenEditIdCard: () -> Unit,
    onOpenShareApk: () -> Unit,
    connectedEmail: String = "",
    syncStatus: String = "",
    hasAccessPin: Boolean = false,
    onSaveAccessPin: (String) -> Unit = {},
    onSignOut: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val initialProfile = userProfile ?: UserProfile()

    var condition by remember { mutableStateOf(initialProfile.condition) }
    var volume by remember { mutableFloatStateOf(initialProfile.voiceVolume) }
    var vibrationIntensity by remember { mutableStateOf(initialProfile.vibrationIntensity) }
    var highContrast by remember { mutableStateOf(initialProfile.highContrast) }
    var flashlightEnabled by remember { mutableStateOf(initialProfile.flashlightAlertEnabled) }
    var sirenEnabled by remember { mutableStateOf(initialProfile.sirenSoundEnabled) }
    var buttonSize by remember { mutableStateOf(initialProfile.buttonSize) }
    var buttonModel by remember { mutableStateOf(initialProfile.buttonModel) }
    var buttonShape by remember { mutableStateOf(initialProfile.buttonShape) }
    var newPinInput by remember { mutableStateOf("") }

    val conditions = listOf(
        "Cego / Baixa Visão",
        "Surdo / Deficiência Auditiva",
        "Mudo / Dificuldade de Fala",
        "Mobilidade Reduzida / Cadeirante",
        "Autismo / Neurodivergente",
        "Idoso / Idosa",
        "Outro"
    )
    var conditionExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp)),
            color = Color.White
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = IndigoDark
                            )
                        }
                        Column {
                            Text(
                                text = "Configurações",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "Ajustes de Acessibilidade e Visual",
                                fontSize = 11.sp,
                                color = SlateTextSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fechar")
                    }
                }

                HorizontalDivider()

                // Condition Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PERFIL DE ACESSIBILIDADE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )
                    ExposedDropdownMenuBox(
                        expanded = conditionExpanded,
                        onExpandedChange = { conditionExpanded = !conditionExpanded }
                    ) {
                        OutlinedTextField(
                            value = condition,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = conditionExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = conditionExpanded,
                            onDismissRequest = { conditionExpanded = false }
                        ) {
                            conditions.forEach { cond ->
                                DropdownMenuItem(
                                    text = { Text(cond) },
                                    onClick = {
                                        condition = cond
                                        conditionExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Volume Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VOLUME DA VOZ ASSISTIVA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoDark
                        )
                        Text(
                            text = "${(volume * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoPrimary
                        )
                    }

                    Slider(
                        value = volume,
                        onValueChange = { volume = it },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.testTag("volume_slider")
                    )

                    OutlinedButton(
                        onClick = onTestSpeech,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(text = " Testar Voz e Volume", fontSize = 12.sp)
                    }
                }

                // Flashlight & Siren Toggles
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RECURSOS DE SINALIZAÇÃO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = IndigoPrimary)
                            Text(text = "Luz Estroboscópica no SOS / Travessia", fontSize = 13.sp)
                        }
                        Switch(
                            checked = flashlightEnabled,
                            onCheckedChange = { flashlightEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = IndigoPrimary)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Hearing, contentDescription = null, tint = ActionRed)
                            Text(text = "Sirene Sonora Acústica no SOS", fontSize = 13.sp)
                        }
                        Switch(
                            checked = sirenEnabled,
                            onCheckedChange = { sirenEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ActionRed)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = IndigoDark)
                            Text(text = "Modo Alto Contraste Geral", fontSize = 13.sp)
                        }
                        Switch(
                            checked = highContrast,
                            onCheckedChange = { highContrast = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = IndigoDark)
                        )
                    }
                }

                // Vibration Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "INTENSIDADE DA VIBRAÇÃO TÁTIL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "strong" to "Forte",
                            "medium" to "Média",
                            "light" to "Leve",
                            "off" to "Desligada"
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = vibrationIntensity == value,
                                onClick = { vibrationIntensity = value },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                HorizontalDivider()

                // ==========================================
                // CUSTOMIZAÇÃO DOS BOTÕES PRINCIPAIS
                // ==========================================
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = IndigoPrimary)
                        Text(
                            text = "ESTILO E TAMANHO DOS BOTÕES",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndigoDark
                        )
                    }

                    // 1. TAMANHO E DISPOSIÇÃO
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "1. TAMANHO & DISPOSIÇÃO EM TELA",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "grid" to "Grade 2x2",
                                "compact" to "Compacto",
                                "standard" to "Médio",
                                "large" to "Grande"
                            ).forEach { (value, label) ->
                                FilterChip(
                                    selected = buttonSize == value,
                                    onClick = { buttonSize = value },
                                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = when (buttonSize) {
                                "grid" -> "Formato 2x2: os 4 botões cabem juntos na tela sem rolar."
                                "compact" -> "Lista Compacta: botões menores (78dp) para economizar espaço."
                                "large" -> "Extra Grande: alvos de toque gigantes (132dp) e fontes aumentadas para baixa visão."
                                else -> "Lista Média: formato clássico e espaçoso com ícones destacados."
                            },
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )
                    }

                    // 2. MODELO VISUAL (ESTILO DO CARD)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "2. MODELO VISUAL DO BOTÃO",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "gradient" to "Gradiente",
                                "high_contrast" to "Alto Contraste",
                                "soft_card" to "Cartão Suave",
                                "bordered" to "Borda Marcada"
                            ).forEach { (value, label) ->
                                FilterChip(
                                    selected = buttonModel == value,
                                    onClick = { buttonModel = value },
                                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = when (buttonModel) {
                                "high_contrast" -> "Fundo escuro profundo com bordas grossas (3dp) nas cores de alerta para máxima legibilidade."
                                "soft_card" -> "Fundo branco com ícones em destaque e estilo minimalista."
                                "bordered" -> "Fundo escuro grafite com contorno colorido nas cores de ação."
                                else -> "Gradiente vibrante e moderno com alto relevo e contraste."
                            },
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )
                    }

                    // 3. FORMATO DOS CANTOS (SHAPE)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "3. FORMATO DOS CANTOS",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "rounded" to "Arredondado",
                                "pill" to "Pílula / Curvo",
                                "square" to "Reto / Quadrado"
                            ).forEach { (value, label) ->
                                FilterChip(
                                    selected = buttonShape == value,
                                    onClick = { buttonShape = value },
                                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 4. PRÉ-VISUALIZAÇÃO AO VIVO (LIVE PREVIEW)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "PRÉ-VISUALIZAÇÃO EM TEMPO REAL",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoDark
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(10.dp)
                        ) {
                            ActionButtonCard(
                                shortcutLabel = "Exemplo / Atalho",
                                title = "1. Botão de Exemplo",
                                subtitle = "Demonstração do modelo e tamanho",
                                badgeText = "Prévia",
                                icon = Icons.Default.LocationOn,
                                gradientColors = listOf(ActionBlue, ActionBlueDark),
                                onClick = {},
                                testTag = "btn_preview_sample",
                                buttonSize = buttonSize,
                                buttonModel = buttonModel,
                                buttonShape = buttonShape,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Crachá Digital Configuration Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CRACHÁ DIGITAL & IDENTIFICAÇÃO ICE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenEditIdCard()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_open_idcard_config_from_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = IndigoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Configurar Dados & Estilo do Crachá",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoPrimary
                        )
                    }
                }

                HorizontalDivider()

                // Backup & Restore Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CÓPIA DE SEGURANÇA E BACKUP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenBackup()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_open_backup_from_config")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = ActionEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Exportar / Restaurar Backup Completo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionEmerald
                        )
                    }
                }

                HorizontalDivider()

                // Share APK Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "INSTALAR EM OUTRO CELULAR (APK)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenShareApk()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_open_share_apk_from_config")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = IndigoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Compartilhar Aplicativo (APK)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoPrimary
                        )
                    }
                }

                HorizontalDivider()

                // Account & Multi-device Sync Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = IndigoLight.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = IndigoDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "CONTA & SINCRONIZAÇÃO NA NUVEM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IndigoDark
                            )
                        }

                        Text(
                            text = if (connectedEmail.isNotBlank()) {
                                "Conta conectada: $connectedEmail\nStatus: ${syncStatus.ifBlank { "Sincronizado" }}\nTodas as alterações são salvas automaticamente para outros celulares."
                            } else {
                                "Modo local ativo. Entre com sua conta Google para sincronizar automaticamente entre aparelhos."
                            },
                            fontSize = 11.5.sp,
                            color = SlateTextSecondary,
                            lineHeight = 16.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = IndigoPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (hasAccessPin) {
                                    "Senha de acesso das configurações: ATIVA"
                                } else {
                                    "Definir Senha de Acesso às Configurações (opcional)"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IndigoDark
                            )
                        }

                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { newPinInput = it },
                            label = {
                                Text(
                                    if (hasAccessPin) "Nova senha de acesso" else "Digite uma senha de acesso",
                                    fontSize = 12.sp
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_config_access_pin")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (newPinInput.isNotBlank()) {
                                        onSaveAccessPin(newPinInput)
                                        newPinInput = ""
                                    }
                                },
                                enabled = newPinInput.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IndigoDark,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_save_access_pin")
                            ) {
                                Text("Salvar Senha", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            if (hasAccessPin) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveAccessPin("")
                                        newPinInput = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("btn_clear_access_pin")
                                ) {
                                    Text(
                                        text = "Remover",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ActionRed
                                    )
                                }
                            }
                        }

                        if (connectedEmail.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onSignOut()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_sign_out_google")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = null,
                                    tint = ActionRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Sair / Trocar Conta Google",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ActionRed
                                )
                            }
                        }
                    }
                }

                // Save Button
                Button(
                    onClick = {
                        onSaveConfig(
                            condition,
                            volume,
                            vibrationIntensity,
                            highContrast,
                            flashlightEnabled,
                            sirenEnabled,
                            buttonSize,
                            buttonModel,
                            buttonShape
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndigoPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_config_button")
                ) {
                    Text(
                        text = "Salvar Ajustes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

