package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.Exam
import com.example.data.model.Question
import com.example.data.model.AuditLog
import com.example.data.model.LeakAlert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY creationTime DESC")
    fun getAllExams(): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    suspend fun getExamById(id: Int): Exam?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam): Long

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteExamById(id: Int)

    // Questions Queries
    @Query("SELECT * FROM questions WHERE examId = :examId ORDER BY questionNumber ASC")
    fun getQuestionsByExamId(examId: Int): Flow<List<Question>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("DELETE FROM questions WHERE examId = :examId")
    suspend fun deleteQuestionsByExamId(examId: Int)

    // Audit Log Queries
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)

    // Leak Alert Queries
    @Query("SELECT * FROM leak_alerts ORDER BY timestamp DESC")
    fun getAllLeakAlerts(): Flow<List<LeakAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeakAlert(alert: LeakAlert)

    @Update
    suspend fun updateLeakAlert(alert: LeakAlert)
}

@Database(
    entities = [Exam::class, Question::class, AuditLog::class, LeakAlert::class],
    version = 1,
    exportSchema = false
)
abstract class ExamDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao
}
