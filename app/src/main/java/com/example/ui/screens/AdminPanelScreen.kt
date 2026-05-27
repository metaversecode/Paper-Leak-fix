package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Exam
import com.example.ui.theme.GlowGreen
import com.example.ui.theme.GlowRed
import com.example.ui.theme.GlowSaffron
import com.example.ui.theme.MetalGrey
import com.example.ui.viewmodel.ExamViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    viewModel: ExamViewModel,
    modifier: Modifier = Modifier
) {
    val exams by viewModel.exams.collectAsState()
    val activeExam by viewModel.activeExam.collectAsState()

    // Form inputs
    var examCode by remember { mutableStateOf("UPSC-IAS-${(2026..2029).random()}") }
    var agencySelected by remember { mutableStateOf("UPSC") }
    val agencies = listOf("UPSC", "SSC", "NTA", "State PSC")
    var title by remember { mutableStateOf("General Studies Paper II (CSAT)") }
    var customWatermark by remember { mutableStateOf("TRACER-UPSC-DEL-022") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Module Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Area",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "ADMIN CONTROL PORTAL",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Central Command & Cryptographic Distribution",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // 2. Add New Question Bank Form (AES-256 Encryption generator)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = "Cryptographic setup",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "UPLOAD ENCRYPTED QUESTION BANK",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    OutlinedTextField(
                        value = examCode,
                        onValueChange = { examCode = it },
                        label = { Text("Exam Schedule Code ID") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Agency:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            agencies.forEach { agency ->
                                val selected = agencySelected == agency
                                FilterChip(
                                    selected = selected,
                                    onClick = { agencySelected = agency },
                                    label = { Text(agency, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                        labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    border = null,
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimary) }
                                    } else null
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Exam Paper Title Description") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Assignment, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = customWatermark,
                        onValueChange = { customWatermark = it },
                        label = { Text("Hidden Holographic Watermark Seed") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.FilterFrames, contentDescription = null) },
                        helperText = {
                            Text(
                                "Will weave unique tracking forensic identifiers to isolate distribution roots.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    )

                    Button(
                        onClick = {
                            viewModel.generateAndEncryptPaper(
                                code = examCode,
                                agency = agencySelected,
                                title = title,
                                questionsRaw = "Auto Generated IPS/IAS/UPSC General Studies Paper",
                                watermark = customWatermark
                            )
                            examCode = "UPSC-IAS-${(2026..2029).random()}"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AES-256 LOCK & TRANSMIT PACKET", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Multi-Authority Sign-off approvals & Active Paper selection
        if (activeExam != null) {
            val exam = activeExam!!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Approvals",
                                    tint = GlowSaffron
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MULTI-AUTHORITY SIGN-OFF",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(
                                        when (exam.securityStatus) {
                                            "APPROVED" -> GlowGreen.copy(alpha = 0.15f)
                                            "REGENERATED" -> GlowSaffron.copy(alpha = 0.15f)
                                            "RELEASED" -> GlowGreen.copy(alpha = 0.2f)
                                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        },
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = exam.securityStatus,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = when (exam.securityStatus) {
                                        "APPROVED" -> GlowGreen
                                        "REGENERATED" -> GlowSaffron
                                        "RELEASED" -> GlowGreen
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }

                        Text(
                            text = "Selected Paper: ${exam.title} (${exam.examCode})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )

                        Text(
                            text = "Release requires validation from NIC, Central Ministry, and Exams Board controllers. Private keys are merged in Hardware Secure Modules (HSM) upon full approval.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        // Signature Switch Checklist
                        AuthorityApprovalRow(
                            label = "Central Controller of Examinations (Govt of India)",
                            approved = exam.approvalController,
                            onToggle = { viewModel.toggleApproval("CONTROLLER") }
                        )

                        AuthorityApprovalRow(
                            label = "Director of IT Operations (National Informatics Centre)",
                            approved = exam.approvalItDirector,
                            onToggle = { viewModel.toggleApproval("IT_DIRECTOR") }
                        )

                        AuthorityApprovalRow(
                            label = "Chief Secretary (Ministry appointed Special Nominee)",
                            approved = exam.approvalMinistryNominee,
                            onToggle = { viewModel.toggleApproval("MINISTRY") }
                        )
                    }
                }
            }

            // 4. Emergency Paper Regeneration panel
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlowRed.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Emergency,
                                contentDescription = "Emergency Protocols",
                                tint = GlowRed
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EMERGENCY PAPERS REGENERATION SYSTEM",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlowRed
                            )
                        }

                        Text(
                            text = "In the event of an active field leak or center breach, click below to initiate immediate cryptographic scrambler. All active AES key packs across 14,000 centers will be revoked instantly and a newly randomized test paper generated from the secure bank.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = { viewModel.triggerEmergencyRegenerate() },
                            colors = ButtonDefaults.buttonColors(containerColor = GlowRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.SettingsBackupRestore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "FORCE-REVOKE AND SCRAMBLE NEW PAPER",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        if (exam.isEmergencyRegen) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowSaffron.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Active Regen Alert",
                                    tint = GlowSaffron,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ACTIVE EMERGENCY RANDOMIZER DEPLOYED!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowSaffron
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Active Secured Schedules Pool
        item {
            Text(
                text = "ACTIVE SECURED EXAMS LEDGER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (exams.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No secure exam packets found. Click 'Transmit' above to initialize.", fontSize = 13.sp)
                }
            }
        } else {
            items(exams) { item ->
                ExamListItemRow(
                    exam = item,
                    isSelected = item.id == activeExam?.id,
                    onSelect = { viewModel.setSelectedExam(item.id) },
                    onDelete = { viewModel.deleteExam(item.id) }
                )
            }
        }
    }
}

@Composable
fun AuthorityApprovalRow(
    label: String,
    approved: Boolean,
    onToggle: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (approved) GlowGreen.copy(alpha = 0.08f) else Color.Transparent,
        label = "BgApprovalAnim"
    )
    val checkColor by animateColorAsState(
        targetValue = if (approved) GlowGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
        label = "CheckIndicatorAnim"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(10.dp))
            .border(
                1.dp,
                if (approved) GlowGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (approved) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = checkColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                fontWeight = if (approved) FontWeight.Medium else FontWeight.Normal
            )
        }

        Switch(
            checked = approved,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = GlowGreen,
                checkedTrackColor = GlowGreen.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun ExamListItemRow(
    exam: Exam,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                2.dp,
                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = exam.examCode,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = exam.agency,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (exam.securityStatus) {
                                    "APPROVED", "RELEASED" -> GlowGreen.copy(alpha = 0.15f)
                                    "REGENERATED" -> GlowSaffron.copy(alpha = 0.15f)
                                    "TERMINATED" -> GlowRed.copy(alpha = 0.15f)
                                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = exam.securityStatus,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (exam.securityStatus) {
                                "APPROVED", "RELEASED" -> GlowGreen
                                "REGENERATED" -> GlowSaffron
                                "TERMINATED" -> GlowRed
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Schedule",
                            tint = GlowRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = exam.title,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = GlowGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "AES HASH BOUND",
                        fontSize = 10.sp,
                        color = GlowGreen,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Pattern,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "WATERMARK ID: ${exam.watermarkSeed.take(12)}...",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    helperText: @Composable (() -> Unit)? = null
) {
    Column {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            modifier = modifier,
            leadingIcon = leadingIcon,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            )
        )
        if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            helperText()
        }
    }
}
