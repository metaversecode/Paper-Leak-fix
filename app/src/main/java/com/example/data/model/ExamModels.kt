package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val examCode: String, // e.g. "UPSC-CSE-2026"
    val agency: String, // e.g. "UPSC", "SSC", "NTA"
    val title: String, // e.g. "Civil Services General Studies"
    val scheduledTime: Long, // timestamp
    val totalQuestions: Int = 50,
    val securityStatus: String, // "DRAFT", "SECURED", "APPROVED", "RELEASED", "TERMINATED"
    val isEmergencyRegen: Boolean = false,
    val approvalController: Boolean = false,
    val approvalItDirector: Boolean = false,
    val approvalMinistryNominee: Boolean = false,
    val centerGpsLat: Double = 28.6139, // Default New Delhi
    val centerGpsLng: Double = 77.2090,
    val centerGpsRadius: Int = 100, // in meters
    val watermarkSeed: String, // tracing seed
    val aesKeyHash: String, // sha-256 of AES key to display security parameters
    val deviceBindingId: String, // locked hardware ID
    val creationTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val examId: Int,
    val questionNumber: Int,
    val questionText: String, // Encrypted base64
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val module: String, // "ADMIN", "DECRYPTOR", "LEAK_AI", "SECURITY"
    val action: String, // e.g. "QUESTION_BANK_ENCRYPTED", "AUTHORITY_APPROVED"
    val authorizedBy: String, // "Controller of Exams"
    val ipAddress: String,
    val txHash: String, // Mock Blockchain Tx Hash
    val blockIndex: Long,
    val details: String
)

@Entity(tableName = "leak_alerts")
data class LeakAlert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val platform: String, // "Telegram", "Twitter", "DarkWeb Forum"
    val suspectAccount: String,
    val ocrTextSnippet: String,
    val detectedWatermark: String, // e.g. "E-CENTER_DEL_901"
    val leakLocationTrace: String, // e.g. "Kendriya Vidyalaya, Sector 8, Delhi"
    val matchConfidence: Float, // e.g. 0.94f
    val status: String, // "ACTIVE", "CONTAINED", "INVESTIGATING"
    val forensicReportBlob: String // Description payload
)
