package com.example.data.repository

import com.example.data.local.ExamDao
import com.example.data.model.Exam
import com.example.data.model.Question
import com.example.data.model.AuditLog
import com.example.data.model.LeakAlert
import kotlinx.coroutines.flow.Flow

class ExamRepository(private val examDao: ExamDao) {
    val allExams: Flow<List<Exam>> = examDao.getAllExams()
    val allAuditLogs: Flow<List<AuditLog>> = examDao.getAllAuditLogs()
    val allLeakAlerts: Flow<List<LeakAlert>> = examDao.getAllLeakAlerts()

    suspend fun getExamById(id: Int): Exam? = examDao.getExamById(id)

    suspend fun insertExam(exam: Exam): Long = examDao.insertExam(exam)

    suspend fun deleteExamById(id: Int) = examDao.deleteExamById(id)

    fun getQuestionsByExamId(examId: Int): Flow<List<Question>> = examDao.getQuestionsByExamId(examId)

    suspend fun insertQuestions(questions: List<Question>) = examDao.insertQuestions(questions)

    suspend fun deleteQuestionsByExamId(examId: Int) = examDao.deleteQuestionsByExamId(examId)

    suspend fun insertAuditLog(log: AuditLog) = examDao.insertAuditLog(log)

    suspend fun insertLeakAlert(alert: LeakAlert) = examDao.insertLeakAlert(alert)

    suspend fun updateLeakAlert(alert: LeakAlert) = examDao.updateLeakAlert(alert)
}
