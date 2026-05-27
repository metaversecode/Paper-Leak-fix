package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.local.ExamDatabase
import com.example.data.repository.ExamRepository
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ExamCenterScreen
import com.example.ui.screens.LeakDetectionScreen
import com.example.ui.screens.SecuritySystemScreen
import com.example.ui.theme.GlowGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ExamViewModel
import com.example.ui.viewmodel.ExamViewModelFactory

class MainActivity : ComponentActivity() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            ExamDatabase::class.java,
            "exam_shield_secure_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val repository by lazy { ExamRepository(database.examDao()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = ViewModelProvider(
            this,
            ExamViewModelFactory(repository)
        )[ExamViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MainAppLayout(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: ExamViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val userRole by viewModel.userRole.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                // Tri-color pride ribbon at the absolute top of the system
                Row(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFF9933))) // Saffron
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFFFFFF))) // White
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF138808))) // Green
                }

                // National Ministry Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .windowInsetsPadding(WindowInsets.statusBars),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(GlowGreen, RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MINISTRY OF EDUCATION • GOVERNMENT OF INDIA",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 1.2.sp
                    )
                }

                // Official AppBar
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    "ExamShield India",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                "QUANTUM SECURE & AI FORENSICS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                letterSpacing = 2.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .background(GlowGreen.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                .border(1.dp, GlowGreen.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ONLINE GATEWAY",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = GlowGreen,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                )

                // Segmented quick role selector (Officer Tactical Switcher)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ROLE CONSOLE:",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val roles = listOf("ADMIN", "CENTER_ADMIN", "LEAK_AI_OFFICER")
                        val roleLabels = mapOf(
                            "ADMIN" to "Comms Board",
                            "CENTER_ADMIN" to "Center Node",
                            "LEAK_AI_OFFICER" to "AI Sentinel"
                        )

                        roles.forEach { role ->
                            val isSelected = userRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .background(Color.Transparent) // fallback haptic bounds
                                    .clickable { viewModel.setUserRole(role) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = roleLabels[role] ?: role,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            }
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Admin Panel
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Admin") },
                    label = { Text("Admin Panel", fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                )

                // Tab 1: Security parameters & logs
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Fingerprint, contentDescription = "Security Core") },
                    label = { Text("Security", fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                )

                // Tab 2: Exam Center
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.School, contentDescription = "Exam Center") },
                    label = { Text("Center App", fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                )

                // Tab 3: Leak AI
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.RssFeed, contentDescription = "Leak AI") },
                    label = { Text("Leak AI", fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AdminPanelScreen(viewModel = viewModel)
                1 -> SecuritySystemScreen(viewModel = viewModel)
                2 -> ExamCenterScreen(viewModel = viewModel)
                3 -> LeakDetectionScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
