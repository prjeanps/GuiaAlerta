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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.EmergencyContact
import com.example.data.UserProfile
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionRed
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileModalDialog(
    userProfile: UserProfile?,
    contacts: List<EmergencyContact>,
    onSaveProfile: (
        name: String,
        medicalNotes: String,
        bloodType: String,
        allergies: String,
        guardianName: String,
        guardianPhone: String
    ) -> Unit,
    onAddContact: (name: String, phone: String) -> Unit,
    onRemoveContact: (EmergencyContact) -> Unit,
    onDismiss: () -> Unit
) {
    val initialProfile = userProfile ?: UserProfile()

    var name by remember { mutableStateOf(initialProfile.name) }
    var medicalNotes by remember { mutableStateOf(initialProfile.medicalNotes) }
    var bloodType by remember { mutableStateOf(if (initialProfile.bloodType.isNotBlank()) initialProfile.bloodType else "O+") }
    var allergies by remember { mutableStateOf(initialProfile.allergies) }
    var guardianName by remember { mutableStateOf(initialProfile.guardianName) }
    var guardianPhone by remember { mutableStateOf(initialProfile.guardianPhone) }

    var newContactName by remember { mutableStateOf("") }
    var newContactPhone by remember { mutableStateOf("") }

    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Não informado")
    var bloodTypeExpanded by remember { mutableStateOf(false) }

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
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = ActionRed
                            )
                        }
                        Column {
                            Text(
                                text = "Ficha Médica & Perfil",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "Dados de Socorro Imediato",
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

                // User Name
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "NOME DO USUÁRIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_profile_name"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                // Blood Type Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TIPO SANGUÍNEO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )
                    ExposedDropdownMenuBox(
                        expanded = bloodTypeExpanded,
                        onExpandedChange = { bloodTypeExpanded = !bloodTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = bloodType,
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Bloodtype,
                                    contentDescription = null,
                                    tint = ActionRed
                                )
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
                }

                // Allergies
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ALERGIAS / MEDICAMENTOS CONTÍNUOS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )
                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it },
                        placeholder = { Text("Ex: Dipirona, Penicilina, Insulina diária...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                // Medical Notes
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "OBSERVAÇÕES MÉDICAS DE SOCORRO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoDark
                    )
                    OutlinedTextField(
                        value = medicalNotes,
                        onValueChange = { medicalNotes = it },
                        placeholder = { Text("Ex: Diabético tipo 1, hipertenso, possui marca-passo...") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_profile_notes"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                HorizontalDivider()

                // Primary Guardian
                Text(
                    text = "RESPONSÁVEL PRINCIPAL (TUTOR / FAMILIAR)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoDark
                )

                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it },
                    placeholder = { Text("Nome do responsável") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    placeholder = { Text("Telefone / WhatsApp (ex: +5511999998888)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_guardian_phone"),
                    shape = RoundedCornerShape(14.dp)
                )

                // Save Profile Button
                Button(
                    onClick = {
                        onSaveProfile(name, medicalNotes, bloodType, allergies, guardianName, guardianPhone)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IndigoPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button")
                ) {
                    Text("Salvar Ficha Médica", fontWeight = FontWeight.Bold, color = Color.White)
                }

                HorizontalDivider()

                // Other Emergency Contacts
                Text(
                    text = "OUTROS CONTATOS DE EMERGÊNCIA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newContactName,
                        onValueChange = { newContactName = it },
                        placeholder = { Text("Nome") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newContactPhone,
                        onValueChange = { newContactPhone = it },
                        placeholder = { Text("Telefone") },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Button(
                    onClick = {
                        onAddContact(newContactName, newContactPhone)
                        newContactName = ""
                        newContactPhone = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActionEmerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Adicionar Contato", fontWeight = FontWeight.Bold, color = Color.White)
                }

                contacts.forEach { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateBackground)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = contact.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                            Text(text = contact.phone, fontSize = 12.sp, color = Color.Black)
                        }
                        IconButton(onClick = { onRemoveContact(contact) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Remover", tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
