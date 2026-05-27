package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LeakAlert
import com.example.ui.theme.GlowGreen
import com.example.ui.theme.GlowRed
import com.example.ui.theme.GlowSaffron
import com.example.ui.viewmodel.ExamViewModel
import com.example.ui.viewmodel.ForensicReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LeakDetectionScreen(
    viewModel: ExamViewModel,
    modifier: Modifier = Modifier
) {
    val leakAlerts by viewModel.leakAlerts.collectAsState()
    val forensicReport by viewModel.forensicReport.collectAsState()
    val searchOcrInput by viewModel.suspectOcrInput.collectAsState()

    var activeTextSnippetInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Module Header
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
                            .background(GlowRed.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Troubleshoot,
                            contentDescription = "Leaks Radar",
                            tint = GlowRed,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "AI LEAK MONITORING HUB",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "OCR Image Scanning & Active Social Listening",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // 2. OCR Snapshot Scanner (Interactive Text Input Emulator)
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DocumentScanner,
                                contentDescription = "OCR Scanner",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OCR SCREENSHOT CONTROLLER",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(GlowGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                            Text("AI ONLINE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GlowGreen)
                        }
                    }

                    Text(
                        text = "Simulate feeding a leaked snapshot or social post snippet into the AI OCR engine. The system will scan contents, run comparison indexes, and extract hidden halftone watermarks.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // Simulated Quick preset keys
                    Text(
                        text = "Quick Presets:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { activeTextSnippetInput = "UPSC Paper GS Leak Article 356 Emergency question" },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Leak Snapshot", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }

                        Button(
                            onClick = { activeTextSnippetInput = "General knowledge test prep guide. Study hard." },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Benign Post", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    // Input Text
                    OutlinedTextField(
                        value = activeTextSnippetInput,
                        onValueChange = { activeTextSnippetInput = it },
                        label = { Text("Suspect Image OCR Copied Text") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.TextFormat, contentDescription = null) }
                    )

                    Button(
                        onClick = {
                            viewModel.setSuspectOcrInput(activeTextSnippetInput)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Analytics, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RUN FORENSIC LEAK CLASSIFIER")
                    }

                    if (searchOcrInput.isNotBlank()) {
                        Button(
                            onClick = {
                                viewModel.setSuspectOcrInput("")
                                activeTextSnippetInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            Text("Clear Analysis Results", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // 3. Extracted Forensic Report
        if (forensicReport != null) {
            val rep = forensicReport!!
            val matchesPattern = rep.extractedWatermark != "NONE_DETECTED"

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (matchesPattern) GlowRed.copy(alpha = 0.04f) else GlowGreen.copy(alpha = 0.04f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.dp, if (matchesPattern) GlowRed.copy(alpha = 0.3f) else GlowGreen.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (matchesPattern) Icons.Default.Gavel else Icons.Default.FactCheck,
                                contentDescription = "Report",
                                tint = if (matchesPattern) GlowRed else GlowGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AUTOMATED FORENSIC INCIDENT REPORT",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (matchesPattern) GlowRed else GlowGreen
                            )
                        }

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        if (matchesPattern) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "EXAM QUESTION MATCH DETECTED!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowRed
                                )

                                Text(
                                    text = "${rep.leakConfidence}% Match",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowRed
                                )
                            }

                            ForensicReportField(label = "Extracted Laser Watermark", value = rep.extractedWatermark, isHigh = true)
                            ForensicReportField(label = "Identified Source Center", value = rep.sourceCenterName)
                            ForensicReportField(label = "Originating Officer Account", value = rep.leakedByOfficer)
                            ForensicReportField(label = "NIC Audit Ledger Event Index", value = "Eth Block #${rep.blockchainLogIndex}")

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "Mitigation Recommendation:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = rep.recommendation,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                )
                            }

                            // Interactive Mitigation button inside reports
                            Button(
                                onClick = {
                                    viewModel.triggerSimulatedLeak(
                                        suspectText = "Telegram leakage report filed: " + rep.sourceCenterName,
                                        platform = "Social Monitoring SDK"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GlowRed),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CellTower, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LOG INCIDENT TO IMMUTABLE LEDGER")
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlowGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("NO SUSPECT LEAK MATCH DETECTED", color = GlowGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Social Listening Alerts Board
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE LEAK MONITORS RADAR",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Text(
                    text = "5 channels scanned/sec",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }

        item {
            AICyberRadarScanner(
                activeAlertsCount = leakAlerts.size,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (leakAlerts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No leak alarms currently flagged in Telegram/Social feeds.", fontSize = 13.sp)
                }
            }
        } else {
            items(leakAlerts) { alert ->
                LeakIndicatorLabelBlock(alert = alert)
            }
        }
    }
}

@Composable
fun LeakIndicatorLabelBlock(alert: LeakAlert) {
    val dateString = SimpleDateFormat("HH:mm a", Locale.getDefault()).format(Date(alert.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlowRed.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = Icons.Default.CircleNotifications,
                        contentDescription = "Leak Channel Warning",
                        tint = GlowRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${alert.platform} -> ${alert.suspectAccount}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = dateString,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Text(
                text = alert.ocrTextSnippet,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = GlowRed, modifier = Modifier.size(13.dp))
                    Text(
                        text = alert.leakLocationTrace,
                        fontSize = 10.sp,
                        color = GlowRed,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(GlowRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = alert.detectedWatermark,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GlowRed
                    )
                }
            }
        }
    }
}

@Composable
fun ForensicReportField(label: String, value: String, isHigh: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHigh) GlowRed else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AICyberRadarScanner(modifier: Modifier = Modifier, activeAlertsCount: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color(0xFF0F172A), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Subtle cyber scanning grid backdrop
        androidx.compose.foundation.Canvas(
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            val center = size.center
            val radius = size.minDimension / 2f

            // Draw concentric rings with faint grid lines
            drawCircle(color = Color(0xFF1E293B), radius = radius, style = Stroke(width = 1f))
            drawCircle(color = Color(0xFF1E293B), radius = radius * 0.66f, style = Stroke(width = 1f))
            drawCircle(color = Color(0xFF1E293B), radius = radius * 0.33f, style = Stroke(width = 1f))

            // Crosshairs
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 1f
            )
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 1f
            )

            // Dynamic rotating sweep beam
            val sweepGradient = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    GlowRed.copy(alpha = 0.0f),
                    GlowRed.copy(alpha = 0.08f),
                    GlowRed.copy(alpha = 0.3f)
                ),
                center = center
            )

            rotate(rotationAngle, center) {
                drawCircle(
                    brush = sweepGradient,
                    radius = radius,
                    style = Fill
                )
            }

            // Draw radar grid markings (dots, blips)
            // Simulated danger blips from alerts are drawn as glowing circles
            if (activeAlertsCount > 0) {
                // Blip A
                drawCircle(
                    color = GlowRed.copy(alpha = pulseAlpha),
                    radius = 5.dp.toPx(),
                    center = Offset(center.x - radius * 0.4f, center.y + radius * 0.2f)
                )
                drawCircle(
                    color = GlowRed.copy(alpha = 0.2f),
                    radius = 10.dp.toPx(),
                    center = Offset(center.x - radius * 0.4f, center.y + radius * 0.2f),
                    style = Stroke(width = 1.5f)
                )

                // Blip B
                drawCircle(
                    color = GlowRed.copy(alpha = pulseAlpha),
                    radius = 3.dp.toPx(),
                    center = Offset(center.x + radius * 0.5f, center.y - radius * 0.4f)
                )
            } else {
                // Heartbeat OK green blip
                drawCircle(
                    color = GlowGreen.copy(alpha = pulseAlpha),
                    radius = 4.dp.toPx(),
                    center = Offset(center.x + radius * 0.2f, center.y + radius * 0.3f)
                )
            }
        }

        // Overlay status text in center/corners of screen
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (activeAlertsCount > 0) "LIVE THREATS LOGGED: $activeAlertsCount" else "AIRSPACE SECURITY CLEARED",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (activeAlertsCount > 0) GlowRed else GlowGreen
            )
            Text(
                text = "Scanning Telegram, WhatsApp Web, Signal Channels...",
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        }

        Text(
            text = "SCANNER: ACTIVE",
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            color = GlowGreen,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        )
    }
}
