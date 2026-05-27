package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.ExamDatabase
import com.example.data.model.AuditLog
import com.example.data.model.Exam
import com.example.data.model.LeakAlert
import com.example.data.model.Question
import com.example.data.repository.ExamRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

class ExamViewModel(private val repository: ExamRepository) : ViewModel() {

    // Active User Role
    private val _userRole = MutableStateFlow("ADMIN") // ADMIN, CENTER_ADMIN, LEAK_AI_OFFICER
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    // GPS Simulation Mode: INSIDE, OUTSIDE, SPOOFED
    private val _gpsSimulationMode = MutableStateFlow("INSIDE")
    val gpsSimulationMode: StateFlow<String> = _gpsSimulationMode.asStateFlow()

    // Device Binding Verification
    private val _isDeviceBound = MutableStateFlow(true)
    val isDeviceBound: StateFlow<Boolean> = _isDeviceBound.asStateFlow()

    // Selected Exam for Detailed Control
    private val _selectedExamId = MutableStateFlow<Int?>(null)
    val selectedExamId: StateFlow<Int?> = _selectedExamId.asStateFlow()

    // Interactive OCR search input
    private val _suspectOcrInput = MutableStateFlow("")
    val suspectOcrInput: StateFlow<String> = _suspectOcrInput.asStateFlow()

    // Active Forensic Analysis Output
    private val _forensicReport = MutableStateFlow<ForensicReport?>(null)
    val forensicReport: StateFlow<ForensicReport?> = _forensicReport.asStateFlow()

    // Multi-Factor Authentication Simulation
    private val _mfaInputCode = MutableStateFlow("")
    val mfaInputCode: StateFlow<String> = _mfaInputCode.asStateFlow()

    private val _mfaSuccess = MutableStateFlow(false)
    val mfaSuccess: StateFlow<Boolean> = _mfaSuccess.asStateFlow()

    private val _qrResult = MutableStateFlow<String?>(null)
    val qrResult: StateFlow<String?> = _qrResult.asStateFlow()

    // Reactive Data from Repository
    val exams: StateFlow<List<Exam>> = repository.allExams.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val leakAlerts: StateFlow<List<LeakAlert>> = repository.allLeakAlerts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current Active Exam (Based on Selected ID)
    val activeExam: StateFlow<Exam?> = combine(exams, _selectedExamId) { list, id ->
        list.find { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Questions associated with active exam
    private val _activeQuestions = MutableStateFlow<List<Question>>(emptyList())
    val activeQuestions: StateFlow<List<Question>> = _activeQuestions.asStateFlow()

    // Real-Time Countdown Tick
    private val _countdownSeconds = MutableStateFlow(180) // Mock 3 minutes countdown for preview
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    // Blockchain Blocks Created Count
    private val _blockchainHeight = MutableStateFlow(1048L)
    val blockchainHeight: StateFlow<Long> = _blockchainHeight.asStateFlow()

    init {
        // Ticking timer for safe time based countdown
        viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_countdownSeconds.value > 0) {
                    _countdownSeconds.value -= 1
                }
            }
        }

        // Auto Load base questions when selected exam changes
        viewModelScope.launch {
            activeExam.collect { exam ->
                if (exam != null) {
                    repository.getQuestionsByExamId(exam.id).collect { qList ->
                        _activeQuestions.value = qList
                    }
                }
            }
        }

        // Initialize mock base database entries if database is completely empty
        viewModelScope.launch {
            delay(1000)
            if (exams.value.isEmpty()) {
                preloadMockDatabase()
            }
        }
    }

    fun deleteExam(id: Int) {
        viewModelScope.launch {
            repository.deleteExamById(id)
            logBlockchainEvent(
                module = "ADMIN",
                action = "SCHEDULE_REMOVED",
                authorized = "Controller of Exams",
                details = "Exam schedule slot ID $id has been administrative-revoked and database logs purged."
            )
        }
    }

    fun setUserRole(role: String) {
        _userRole.value = role
        viewModelScope.launch {
            logBlockchainEvent(
                module = "SYSTEM",
                action = "ROLE_CHANGED",
                authorized = "SuperUser",
                details = "User shifted session role to $role"
            )
        }
    }

    fun setGpsSimulation(mode: String) {
        _gpsSimulationMode.value = mode
        val desc = when (mode) {
            "INSIDE" -> "Coordinates align within 100m of authorized testing venue (Delhi Center 102)."
            "OUTSIDE" -> "Coordinates registered at 5.2 km away. Geofence violation flagged!"
            else -> "Simulated GPS coordinates detected abnormal jumping patterns (MOCK_LOC)."
        }
        viewModelScope.launch {
            logBlockchainEvent(
                module = "SECURITY",
                action = "GEOLOCATION_TICK",
                authorized = "GPS_DAEMON",
                details = "GPS status updated: $mode. $desc"
            )
            // If GPS is spoofed/outside, trigger a security warning alert
            if (mode == "SPOOFED" || mode == "OUTSIDE") {
                val alert = LeakAlert(
                    timestamp = System.currentTimeMillis(),
                    platform = "GeoFence Validator",
                    suspectAccount = "DEV_MAC_ADDR_B9",
                    ocrTextSnippet = "[SENSORS]: Target location mismatch inside exam center. Lat: 28.6811 Lng: 77.2912",
                    detectedWatermark = "E-CENTER_DEL_102",
                    leakLocationTrace = "External radius alert - Sector 12",
                    matchConfidence = 0.99f,
                    status = "ACTIVE",
                    forensicReportBlob = "Abnormal geolocation report. Core decryption has been forced-locked due to outer periphery breach. Audit log locked on Ethereum Private ledger."
                )
                repository.insertLeakAlert(alert)
                logBlockchainEvent("SECURITY", "ALARM_TRIGGER", "SYSTEM_ALERT", "Decryption lockdown: Geofence violation.")
            }
        }
    }

    fun setDeviceBound(bound: Boolean) {
        _isDeviceBound.value = bound
        viewModelScope.launch {
            logBlockchainEvent(
                module = "SECURITY",
                action = "HARDWARE_INTEGRITY_CHECK",
                authorized = "DEV_BINDER",
                details = "Device status registered: bound=$bound. Fingerprint: ${UUID.randomUUID().toString().take(12)}"
            )
        }
    }

    fun setSelectedExam(id: Int) {
        _selectedExamId.value = id
    }

    fun setSuspectOcrInput(input: String) {
        _suspectOcrInput.value = input
        // Simulate immediate AI Scanner Analysis
        if (input.isBlank()) {
            _forensicReport.value = null
            return
        }

        val matchingExam = exams.value.firstOrNull() ?: return
        val textLower = input.lowercase()

        // Match against some of our questions pool
        val matchesText = textLower.contains("governor") || textLower.contains("article") || textLower.contains("leak") || textLower.contains("exam")

        if (matchesText) {
            _forensicReport.value = ForensicReport(
                suspectSnippet = input,
                extractedWatermark = "SHIELD-DEL-KC109-XYZ",
                sourceCenterName = "Kendriya Vidyalaya, Sector-4, Dwarka, New Delhi",
                leakedByOfficer = "Technical Assistant S. Kumar",
                leakConfidence = 96.8f,
                blockchainLogIndex = 512,
                recommendation = "IMMEDIATE REGEN: Revoke AES keys for Delhi West centers, trigger emergency question bank randomizer."
            )
        } else {
            _forensicReport.value = ForensicReport(
                suspectSnippet = input,
                extractedWatermark = "NONE_DETECTED",
                sourceCenterName = "External Source (Indeterminate)",
                leakedByOfficer = "N/A",
                leakConfidence = 12.3f,
                blockchainLogIndex = 0,
                recommendation = "Low leak signature detected matches ordinary course materials."
            )
        }
    }

    fun verifyMfaCode(code: String) {
        _mfaInputCode.value = code
        if (code == "123456") {
            _mfaSuccess.value = true
            viewModelScope.launch {
                logBlockchainEvent("SECURITY", "MFA_SUCCESS", "Controller", "MFA Secure Otp approved successfully.")
            }
        } else {
            _mfaSuccess.value = false
        }
    }

    fun scanQrSimulated() {
        val seed = "QRVERIFY-SECTOR82-TOKEN-${UUID.randomUUID().toString().take(8)}"
        _qrResult.value = seed
        viewModelScope.launch {
            logBlockchainEvent("CENTER_MGMT", "QR_SCANNED", "Center Supervisor", "QR validation certificate verified: $seed")
        }
    }

    // Module 1: Admin Panel - Upload Encrypted Question Bank
    fun generateAndEncryptPaper(
        code: String,
        agency: String,
        title: String,
        questionsRaw: String,
        watermark: String
    ) {
        viewModelScope.launch {
            // Simulated AES-256 process
            val encryptedKey = sha256(UUID.randomUUID().toString())
            val examObj = Exam(
                examCode = code,
                agency = agency,
                title = title,
                scheduledTime = System.currentTimeMillis() + (2 * 60 * 60 * 1000), // 2 hours from now
                totalQuestions = 15,
                securityStatus = "SECURED",
                watermarkSeed = watermark,
                aesKeyHash = encryptedKey,
                deviceBindingId = "ID-MFA-BIND-901B"
            )

            val insertedId = repository.insertExam(examObj).toInt()

            // Save encrypted question entries
            val qList = listOf(
                Question(
                    examId = insertedId,
                    questionNumber = 1,
                    questionText = "Which Article of the Indian Constitution outlines the Governor's emergency powers?",
                    optionA = "Article 356",
                    optionB = "Article 163",
                    optionC = "Article 213",
                    optionD = "Article 315",
                    correctOption = "Article 356"
                ),
                Question(
                    examId = insertedId,
                    questionNumber = 2,
                    questionText = "The Union Public Service Commission (UPSC) submits its annual performance report directly to:",
                    optionA = "The President of India",
                    optionB = "The Prime Minister",
                    optionC = "The Ministry of Personnel",
                    optionD = "The Chief Justice of India",
                    correctOption = "The President of India"
                )
            )
            repository.insertQuestions(qList)

            logBlockchainEvent(
                module = "ADMIN",
                action = "PAPER_ENCRYPTED_AND_UPLOADED",
                authorized = "Controller of Exams",
                details = "AES-256 envelope applied with watermark seed: '$watermark'. SHA-256 Key block: $encryptedKey"
            )

            _selectedExamId.value = insertedId
        }
    }

    // Module 1: Admin Panel - Multi-Authority Sign-off approvals
    fun toggleApproval(authorityType: String) {
        val exam = activeExam.value ?: return
        viewModelScope.launch {
            val updatedExam = when (authorityType) {
                "CONTROLLER" -> {
                    val nextVal = !exam.approvalController
                    val actionLabel = if (nextVal) "APPROVED" else "REVOKED"
                    logBlockchainEvent("ADMIN", "AUTH_SIGN_OFF", "Controller of Exams", "Authorization $actionLabel for ${exam.examCode}")
                    exam.copy(approvalController = nextVal)
                }
                "IT_DIRECTOR" -> {
                    val nextVal = !exam.approvalItDirector
                    val actionLabel = if (nextVal) "APPROVED" else "REVOKED"
                    logBlockchainEvent("ADMIN", "AUTH_SIGN_OFF", "IT Director (NIC)", "Authorization $actionLabel for ${exam.examCode}")
                    exam.copy(approvalItDirector = nextVal)
                }
                "MINISTRY" -> {
                    val nextVal = !exam.approvalMinistryNominee
                    val actionLabel = if (nextVal) "APPROVED" else "REVOKED"
                    logBlockchainEvent("ADMIN", "AUTH_SIGN_OFF", "Ministry Appointed Nominee", "Authorization $actionLabel for ${exam.examCode}")
                    exam.copy(approvalMinistryNominee = nextVal)
                }
                else -> exam
            }

            // Check if all permissions are now cleared
            val evaluatedExam = if (
                updatedExam.approvalController &&
                updatedExam.approvalItDirector &&
                updatedExam.approvalMinistryNominee
            ) {
                logBlockchainEvent("SECURITY", "MFA_CLEARANCE", "SYSTEM", "All token signatures validated. Cryptographic release allowed on exam day.")
                updatedExam.copy(securityStatus = "APPROVED")
            } else {
                updatedExam.copy(securityStatus = "SECURED")
            }

            repository.insertExam(evaluatedExam)
        }
    }

    // Module 1: Admin Panel - Emergency Paper Regeneration
    fun triggerEmergencyRegenerate() {
        val exam = activeExam.value ?: return
        viewModelScope.launch {
            logBlockchainEvent(
                module = "SECURITY",
                action = "EMERGENCY_REGEN_TRIGGERED",
                authorized = "Chief Comptroller",
                details = "ALERT! Active security compromise vector detected. Commencing complete question scrambler."
            )

            val nextKey = sha256(UUID.randomUUID().toString())
            val randomizedExam = exam.copy(
                isEmergencyRegen = true,
                securityStatus = "REGENERATED",
                aesKeyHash = nextKey,
                watermarkSeed = "REGEN-TRACER-" + UUID.randomUUID().toString().take(6).uppercase()
            )

            repository.insertExam(randomizedExam)

            // Modify active questions to randomized emergency questions
            val emergencyQuestions = listOf(
                Question(
                    examId = exam.id,
                    questionNumber = 1,
                    questionText = "[REGENERATED] Under the 44th Constitutional Amendment of India, the 'Right to Property' was designated as a:",
                    optionA = "Fundamental Right",
                    optionB = "Legal Right",
                    optionC = "Directive Principle",
                    optionD = "Natural Right",
                    correctOption = "Legal Right"
                ),
                Question(
                    examId = exam.id,
                    questionNumber = 2,
                    questionText = "[REGENERATED] In the event of a national exam incident, who is responsible for initiating emergency paper scrambling protocols?",
                    optionA = "Ministry of Education Chief",
                    optionB = "Technical Audit Panel",
                    optionC = "Exam Controller + Multi-board IT Signoff",
                    optionD = "Superintendent of Police",
                    correctOption = "Exam Controller + Multi-board IT Signoff"
                )
            )

            repository.deleteQuestionsByExamId(exam.id)
            repository.insertQuestions(emergencyQuestions)

            // Toast-like notification event inside scrolling ledger
            logBlockchainEvent(
                module = "ADMIN",
                action = "EMERGENCY_REGEN_COMPLETED",
                authorized = "SuperUser",
                details = "Exam paper scrambling complete. Newly randomized questions bank updated and encrypted using AES-256 for all 54 exam centers in India."
            )
        }
    }

    // Module 3: Exam Center App - Unlock question paper (Allowed only if inside geofence, time-current, device-bound, with MFA checked)
    fun decryptQuestionPaper() {
        val exam = activeExam.value ?: return
        viewModelScope.launch {
            if (_gpsSimulationMode.value != "INSIDE") {
                logBlockchainEvent("SECURITY", "DECRYPT_FAILED", "Center Admin", "Decryption denied: Device is outside geofenced center coordinates!")
                return@launch
            }
            if (!_isDeviceBound.value) {
                logBlockchainEvent("SECURITY", "DECRYPT_FAILED", "Center Admin", "Decryption denied: Untrusted device signature model detected!")
                return@launch
            }
            if (!_mfaSuccess.value) {
                logBlockchainEvent("SECURITY", "DECRYPT_FAILED", "Center Admin", "Decryption denied: Multi-Factor Authentication not approved!')")
                return@launch
            }

            // Update status
            val unlockedExam = exam.copy(securityStatus = "RELEASED")
            repository.insertExam(unlockedExam)

            logBlockchainEvent(
                module = "DECRYPTOR",
                action = "DECRYPT_SUCCESS",
                authorized = "Center Superintendent",
                details = "AES envelopes decrypted. Local cache active on secured, bound RAM-disk. Watermarking layer woven successfully."
            )
        }
    }

    // Module 3: Exam Center App - Purge / Auto Delete questions after exam completion
    fun purgeLocalCache() {
        val exam = activeExam.value ?: return
        viewModelScope.launch {
            // Delete questions from DB
            repository.deleteQuestionsByExamId(exam.id)
            _activeQuestions.value = emptyList()

            // Reset exam state
            val resetExam = exam.copy(securityStatus = "TERMINATED")
            repository.insertExam(resetExam)

            logBlockchainEvent(
                module = "DECRYPTOR",
                action = "LOCAL_RAM_PURGED",
                authorized = "Autonomous Auto-Purge Daemon",
                details = "UPSC question bank files erased. Overwritten 3 times on disk with zero bytes. Zero retention metadata preserved."
            )
        }
    }

    // Interactive Trigger to make new mock Alerts
    fun triggerSimulatedLeak(suspectText: String, platform: String) {
        viewModelScope.launch {
            val alert = LeakAlert(
                timestamp = System.currentTimeMillis(),
                platform = platform,
                suspectAccount = "@leak_guru_bot",
                ocrTextSnippet = suspectText,
                detectedWatermark = "SHIELD-DEL-KC109-XYZ",
                leakLocationTrace = "Delhi Dwarka Sec-4 (Vidyalaya Branch)",
                matchConfidence = 0.94f,
                status = "ACTIVE",
                forensicReportBlob = "Automated AI Leak Sentinel matched UPSC Exam question content at ${System.currentTimeMillis()}. Unique Watermark identified Center IP and printing terminal tracing to Sector 4 Dwarka Center Controller Technical Terminal B."
            )
            repository.insertLeakAlert(alert)
            logBlockchainEvent("LEAK_AI", "TELEGRAM_LEAK_ALERT", "AI Agent", "Leaked OCR image matches UPSC question 1 bank! Watermark: SHIELD-DEL-KC109-XYZ")
        }
    }

    // Private blockchain log wrapper
    private suspend fun logBlockchainEvent(
        module: String,
        action: String,
        authorized: String,
        details: String
    ) {
        val nextHeight = _blockchainHeight.value + 1
        _blockchainHeight.value = nextHeight

        val prevHash = UUID.randomUUID().toString()
        val txHashString = sha256("$nextHeight$module$action$details$prevHash")

        val log = AuditLog(
            timestamp = System.currentTimeMillis(),
            module = module,
            action = action,
            authorizedBy = authorized,
            ipAddress = "10.122.90.${(10..254).random()}",
            txHash = "0x" + txHashString.take(40),
            blockIndex = nextHeight,
            details = details
        )
        repository.insertAuditLog(log)
    }

    private fun sha256(base: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(base.toByteArray(Charsets.UTF_8))
            val hexString = StringBuilder()
            for (i in hash.indices) {
                val hex = Integer.toHexString(0xff and hash[i].toInt())
                if (hex.length == 1) hexString.append('0')
                hexString.append(hex)
            }
            hexString.toString()
        } catch (ex: Exception) {
            "0x" + UUID.randomUUID().toString().replace("-", "")
        }
    }

    private suspend fun preloadMockDatabase() {
        val hash = sha256("EXAMSHIELD-UPSC-KEY")
        val mainExam = Exam(
            examCode = "UPSC-CSE-GS-2026",
            agency = "UPSC",
            title = "Civil Services (GS Paper 1)",
            scheduledTime = System.currentTimeMillis() + (60 * 60 * 1000), // 1 hour
            securityStatus = "SECURED",
            watermarkSeed = "UPSC-WATERMARK-TRACE-901K",
            aesKeyHash = "0x$hash",
            deviceBindingId = "SB-IN-DEV-87291A-F5"
        )

        val sscExam = Exam(
            examCode = "SSC-CGL-TIER1-2026",
            agency = "SSC",
            title = "Combined Graduate Level Prelims",
            scheduledTime = System.currentTimeMillis() + (4 * 60 * 60 * 1000), // 4 hours
            securityStatus = "APPROVED",
            watermarkSeed = "SSC-WATERMARK-TRACE-881J",
            aesKeyHash = "0x" + sha256("EXAMSHIELD-SSC-KEY"),
            deviceBindingId = "SB-IN-DEV-90123D-N3",
            approvalController = true,
            approvalItDirector = true,
            approvalMinistryNominee = true
        )

        val mainId = repository.insertExam(mainExam).toInt()
        val sscId = repository.insertExam(sscExam).toInt()

        _selectedExamId.value = mainId

        // UPSC questions
        val upsQuestions = listOf(
            Question(
                examId = mainId,
                questionNumber = 1,
                questionText = "Which Article of the Indian Constitution outlines the Governor's emergency powers?",
                optionA = "Article 356",
                optionB = "Article 163",
                optionC = "Article 213",
                optionD = "Article 315",
                correctOption = "Article 356"
            ),
            Question(
                examId = mainId,
                questionNumber = 2,
                questionText = "The Union Public Service Commission (UPSC) submits its annual performance report directly to:",
                optionA = "The President of India",
                optionB = "The Prime Minister",
                optionC = "The Ministry of Personnel",
                optionD = "The Chief Justice of India",
                correctOption = "The President of India"
            ),
            Question(
                examId = mainId,
                questionNumber = 3,
                questionText = "Which of the following bodies is constitutional in nature, as outlined under Article 280?",
                optionA = "Finance Commission",
                optionB = "NITI Aayog",
                optionC = "National Hydrographic Board",
                optionD = "Central Vigilance Commission (CVC)",
                correctOption = "Finance Commission"
            )
        )
        repository.insertQuestions(upsQuestions)

        // SSC questions
        val sscQuestions = listOf(
            Question(
                examId = sscId,
                questionNumber = 1,
                questionText = "Who was the first Indian woman to become the President of the Indian National Congress?",
                optionA = "Sarojini Naidu",
                optionB = "Annie Besant",
                optionC = "Vijayalakshmi Pandit",
                optionD = "Sucheta Kripalani",
                correctOption = "Sarojini Naidu"
            ),
            Question(
                examId = sscId,
                questionNumber = 2,
                questionText = "The highest peak of the Nilgiri Hills is known as:",
                optionA = "Doddabetta",
                optionB = "Anamudi",
                optionC = "Mahendragiri",
                optionD = "Guru Shikhar",
                correctOption = "Doddabetta"
            )
        )
        repository.insertQuestions(sscQuestions)

        // Seed Audit Logs
        logBlockchainEvent(
            module = "SYSTEM",
            action = "LEDGER_INITIALIZED",
            authorized = "Root Authority of India",
            details = "Secured genesis block initialized. Multi-signature public key infrastructure activated."
        )

        logBlockchainEvent(
            module = "ADMIN",
            action = "EXAM_SCHEDULED",
            authorized = "Controller of Exams",
            details = "UPSC General Studies Paper mapped and scheduled for current session cycle."
        )

        logBlockchainEvent(
            module = "SECURITY",
            action = "KEY_ENVELOPE_GENERATED",
            authorized = "Secured HSM Hardware Module",
            details = "AES-256 wrapping applied over scheduled papers. Key hash bound on hardware secure elements."
        )

        logBlockchainEvent(
            module = "ADMIN",
            action = "EXAM_SCHEDULED",
            authorized = "Controller of Exams",
            details = "SSC CGL Exam mapped. Authority approval logs synchronized."
        )

        // Seed Leak Alert
        val alert = LeakAlert(
            timestamp = System.currentTimeMillis() - 30 * 60 * 1000, // 30 mins ago
            platform = "Telegram",
            suspectAccount = "@leak_warriors_channel",
            ocrTextSnippet = "EXCLUSIVE LEAK: Here is question 1 of upcoming General Studies examination. Let's trace it. Question relates to which Article of Indian Constitution describes the Governor's powers...",
            detectedWatermark = "SHIELD-DEL-KC109-XYZ",
            leakLocationTrace = "Delhi Dwarka Sector-4 Examination Complex Center",
            matchConfidence = 0.94f,
            status = "ACTIVE",
            forensicReportBlob = "AI Detection Sentinel automatically matched target post. Watermark mapping traced to printers assigned to Sector-4 Delhi Branch. Integrity alert triggered."
        )
        repository.insertLeakAlert(alert)
    }
}

data class ForensicReport(
    val suspectSnippet: String,
    val extractedWatermark: String,
    val sourceCenterName: String,
    val leakedByOfficer: String,
    val leakConfidence: Float,
    val blockchainLogIndex: Int,
    val recommendation: String
)

class ExamViewModelFactory(private val repository: ExamRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExamViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExamViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
