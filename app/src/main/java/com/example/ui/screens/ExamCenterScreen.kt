package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Question
import com.example.ui.theme.GlowGreen
import com.example.ui.theme.GlowRed
import com.example.ui.theme.GlowSaffron
import com.example.ui.theme.MetalGrey
import com.example.ui.theme.NationalBlue
import androidx.compose.foundation.BorderStroke
import com.example.ui.viewmodel.ExamViewModel

@Composable
fun ExamCenterScreen(
    viewModel: ExamViewModel,
    modifier: Modifier = Modifier
) {
    val activeExam by viewModel.activeExam.collectAsState()
    val isDeviceBound by viewModel.isDeviceBound.collectAsState()
    val gpsMode by viewModel.gpsSimulationMode.collectAsState()
    val mfaSuccess by viewModel.mfaSuccess.collectAsState()
    val mfaInput by viewModel.mfaInputCode.collectAsState()
    val qrResult by viewModel.qrResult.collectAsState()
    val questions by viewModel.activeQuestions.collectAsState()

    var activeMfaField by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header showing Center location name
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            imageVector = Icons.Default.HomeWork,
                            contentDescription = "Center Node",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "CENTER ID: #DEL-102-KENDRIYA",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kendriya Vidyalaya, Sector-4, Dwarka, New Delhi",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // 2. Gateway Clearance Check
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
                            imageVector = Icons.Default.Security,
                            contentDescription = "Auth Gate",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DECRYPTION AUTHORIZATION VERIFIERS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // GPS verification row
                    VerificationStatusIndicatorRow(
                        label = "GPS Geofence Checked (100m Radius)",
                        ok = gpsMode == "INSIDE",
                        errText = " m outside coordinates",
                        currentMode = gpsMode
                    )

                    // Device bind row
                    VerificationStatusIndicatorRow(
                        label = "Hardware Fingerprint Secured (Device Binding)",
                        ok = isDeviceBound,
                        errText = "No bound profile assigned"
                    )

                    // MFA Checked Indicator row
                    VerificationStatusIndicatorRow(
                        label = "Superintendent Multi-Factor Token Authentication",
                        ok = mfaSuccess,
                        errText = "Locked -> Input token badge below"
                    )

                    // QR scanned row
                    VerificationStatusIndicatorRow(
                        label = "Exams Commission QR Scanner Certificate",
                        ok = qrResult != null,
                        errText = "Seal not checked"
                    )
                }
            }
        }

        // 3. Multi-Factor & QR Authentication control cards
        if (!mfaSuccess || qrResult == null) {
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
                        Text(
                            text = "UNLOCK CRITICAL PERMISSIONS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Enter the secure administrative token generated on your physical key (or use mock code '123456' for test clearance):",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        // Input group
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = activeMfaField,
                                onValueChange = { activeMfaField = it },
                                label = { Text("6-Digit HSM Token") },
                                modifier = Modifier.weight(1f),
                                leadingIcon = { Icon(Icons.Default.Password, contentDescription = null) }
                            )

                            Button(
                                onClick = {
                                    viewModel.verifyMfaCode(activeMfaField)
                                    activeMfaField = ""
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(56.dp)
                            ) {
                                Text("APPLY")
                            }
                        }

                        if (mfaSuccess) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("Token Validation Passed!", color = GlowGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (mfaInput.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("Token Invalid! Use: 123456", color = GlowRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        // QR Certificate verification
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Scanner Credentials Verification",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = { viewModel.scanQrSimulated() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SCAN COMMISSIONS SEAL QR")
                            }

                            if (qrResult != null) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.Verified, contentDescription = null, tint = GlowGreen, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = qrResult!!,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = GlowGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Time Release decryptor Trigger
        if (activeExam != null) {
            val exam = activeExam!!
            val decryptPassed = (gpsMode == "INSIDE" && isDeviceBound && mfaSuccess && qrResult != null)

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (exam.securityStatus == "RELEASED") GlowGreen.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    border = if (exam.securityStatus == "RELEASED") BorderStroke(1.dp, GlowGreen.copy(alpha = 0.3f)) else null
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "CRYPTOGRAPHIC ENVELOPE CONTROLLER",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "When all gateway keys are met and time schedule locks are cleared, push below to decrypt UPSC GS Paper with RAM-only isolated storage.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        if (!decryptPassed) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowSaffron.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = GlowSaffron, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WARNING: Clear all verifiers to allow decrypt activation.",
                                    fontSize = 11.sp,
                                    color = GlowSaffron,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Decrypt trigger Button
                        Button(
                            onClick = { viewModel.decryptQuestionPaper() },
                            enabled = decryptPassed && exam.securityStatus != "RELEASED",
                            colors = ButtonDefaults.buttonColors(containerColor = NationalBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.VpnKey, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("DECRYPT PAPER (AES-256)", fontWeight = FontWeight.Bold)
                        }

                        // Purge Cache Button
                        Button(
                            onClick = { viewModel.purgeLocalCache() },
                            enabled = exam.securityStatus == "RELEASED",
                            colors = ButtonDefaults.buttonColors(containerColor = GlowRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PURGE LOCAL CACHE (ZERO RETENTION)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 5. Decrypted Paper Content showing localized dynamic watermarks
            if (exam.securityStatus == "RELEASED") {
                item {
                    Text(
                        text = "DECRYPTED QUESTION BANK (RAM-Disk Secure Preview)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlowGreen,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                if (questions.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Exam cache purged out. Security state is completed.", fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    items(questions) { question ->
                        QuestionSecureCard(
                            question = question,
                            centerTracerSeed = exam.watermarkSeed
                        )
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Select or create an active exam schedule in the Admin Panel to display parameters.", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun VerificationStatusIndicatorRow(
    label: String,
    ok: Boolean,
    errText: String,
    currentMode: String? = null
) {
    val blockText = when {
        ok -> "CLEARED"
        currentMode == "OUTSIDE" -> "OUTSIDE"
        currentMode == "SPOOFED" -> "SPOOFED"
        else -> "LOCKED"
    }

    val bubbleColor = when {
        ok -> GlowGreen
        currentMode == "OUTSIDE" -> GlowRed
        currentMode == "SPOOFED" -> GlowSaffron
        else -> GlowRed
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!ok) {
                Text(
                    text = errText,
                    fontSize = 10.sp,
                    color = bubbleColor
                )
            }
        }

        Box(
            modifier = Modifier
                .background(bubbleColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = blockText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = bubbleColor
            )
        }
    }
}

@Composable
fun QuestionSecureCard(
    question: Question,
    centerTracerSeed: String
) {
    // Hidden watermark density layers layered dynamically
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, GlowGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
    ) {
        // Watermark Overlay Background Text Pattern (Diagonal faint text representing high-security paper)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUESTION ${question.questionNumber}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Render dynamic printer identifier forensics directly below text
                Text(
                    text = "SEC-STAMP: SHIELD // $centerTracerSeed // DEL-102-KENDRIYA",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
            }

            Text(
                text = question.questionText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Multiple choice grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OptionBlock(label = "A", text = question.optionA)
                OptionBlock(label = "B", text = question.optionB)
                OptionBlock(label = "C", text = question.optionC)
                OptionBlock(label = "D", text = question.optionD)
            }

            // Key metadata
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CORRECT VALUE: option ${question.correctOption.take(1).uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "BOUND_RAM_CACHE_ONLY",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = GlowGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OptionBlock(label: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f), RoundedCornerShape(6.dp))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        )
    }
}
