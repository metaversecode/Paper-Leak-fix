package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditLog
import com.example.ui.theme.GlowGreen
import com.example.ui.theme.GlowRed
import com.example.ui.theme.GlowSaffron
import com.example.ui.viewmodel.ExamViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SecuritySystemScreen(
    viewModel: ExamViewModel,
    modifier: Modifier = Modifier
) {
    val gpsMode by viewModel.gpsSimulationMode.collectAsState()
    val isDeviceBound by viewModel.isDeviceBound.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val blockchainHeight by viewModel.blockchainHeight.collectAsState()
    val selectedExam by viewModel.activeExam.collectAsState()
    val countdownSeconds by viewModel.countdownSeconds.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header showing Ledger metrics
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield Guard",
                                tint = GlowGreen,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SECURITY VAULT ENGINE",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AES-256 + Private Blockchain Audit Trail",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Ledger Height Badge
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "BLOCKHEIGHT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "#$blockchainHeight",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 2. Hardware Geofence & Integrity Simulators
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsSystemDaydream,
                            contentDescription = "Simulators",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INTEGRITY & LOCATION SIMULATION",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // GPS Switch Options
                    Text(
                        text = "GPS Geofencing Status (Selected Exam Center)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf("INSIDE", "OUTSIDE", "SPOOFED")
                        modes.forEach { mode ->
                            val isSelected = gpsMode == mode
                            val btnColor = when (mode) {
                                "INSIDE" -> GlowGreen
                                "OUTSIDE" -> GlowRed
                                else -> GlowSaffron
                            }

                            Button(
                                onClick = { viewModel.setGpsSimulation(mode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) btnColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = mode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Explain current state
                    val gpsExplain = when (gpsMode) {
                        "INSIDE" -> "TRUSTED AREA: Core coordinates map strictly inside authorized classroom campus block. Security decrypt enabled."
                        "OUTSIDE" -> "VIOLATION DETECTED: Core coords registered 5.2 km away. Administrative lockdown applied over AES decryptors."
                        else -> "GPS SPOOF WARNING: Simulated overlay hook detected. Core coordinates flagged as untrustworthy pattern."
                    }
                    Text(
                        text = gpsExplain,
                        fontSize = 11.sp,
                        color = when (gpsMode) {
                            "INSIDE" -> GlowGreen
                            "OUTSIDE" -> GlowRed
                            else -> GlowSaffron
                        },
                        fontWeight = FontWeight.Medium
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // Device Binding Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Binding Registration Status",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isDeviceBound) "Secure Device Bound: ID-MFA-901B" else "Device Unbound. Lock active.",
                                fontSize = 11.sp,
                                color = if (isDeviceBound) GlowGreen else GlowRed
                            )
                        }

                        Switch(
                            checked = isDeviceBound,
                            onCheckedChange = { viewModel.setDeviceBound(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GlowGreen,
                                checkedTrackColor = GlowGreen.copy(alpha = 0.5f),
                                uncheckedThumbColor = GlowRed,
                                uncheckedTrackColor = GlowRed.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }

        // 3. Central Cryptographics & Time Locks Overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Crypto Time Locks",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TIME-RELEASE CRYPTOGRAPHIC PARAMETERS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    if (selectedExam != null) {
                        Text(
                            text = "Active Paper: ${selectedExam!!.title}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Time-lock Release Status:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )

                            val formattedTime = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                countdownSeconds / 60,
                                countdownSeconds % 60
                            )

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (countdownSeconds == 0) GlowGreen.copy(alpha = 0.15f) else GlowSaffron.copy(alpha = 0.15f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (countdownSeconds == 0) "UNLOCKED" else "LOCKED: $formattedTime Sec",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (countdownSeconds == 0) GlowGreen else GlowSaffron
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Enveloped Sym-Key SHA256:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedExam!!.aesKeyHash,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        Text(
                            text = "No active scheduled exam selected. Create an exam in Admin control panel.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // 4. Immutable Audit Logs Terminal (Blockchain Log)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IMMUTABLE AUDIT LEDGER LOGS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Text(
                    text = "Hyper Ledger Secured",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlowGreen
                )
            }
        }

        if (auditLogs.isEmpty()) {
            item {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("No ledger logs found.", fontSize = 13.sp)
                }
            }
        } else {
            items(auditLogs) { log ->
                AuditLogItemBlock(log = log)
            }
        }
    }
}

@Composable
fun AuditLogItemBlock(log: AuditLog) {
    val dateString = SimpleDateFormat("dd-MM-yy HH:mm:ss.SSS", Locale.getDefault()).format(Date(log.timestamp))

    val bulletColor = when (log.module) {
        "ADMIN" -> MaterialTheme.colorScheme.primary
        "SECURITY" -> GlowSaffron
        "LEAK_AI" -> GlowRed
        else -> GlowGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
            // Vertical tactical indicator strip representing system modules
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(bulletColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // First Row: Module, Action and Block height index
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[${log.module}] - ${log.action}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Blk: #${log.blockIndex}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Tech stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Authorized: ${log.authorizedBy}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "IP Source: ${log.ipAddress}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Description Payload
                Text(
                    text = log.details,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                )

                // Ledger Tx Hash
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TX HASH:",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = log.txHash,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Captured exact datetime
                Text(
                    text = dateString,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
