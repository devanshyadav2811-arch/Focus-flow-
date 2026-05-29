package com.example.data.repository

import com.example.data.dao.FocusFlowDao
import com.example.data.entity.AiChatMessage
import com.example.data.entity.StudySession
import com.example.data.entity.Subject
import com.example.data.entity.Task
import kotlinx.coroutines.flow.Flow

class FocusFlowRepository(private val dao: FocusFlowDao) {

    val allSubjects: Flow<List<Subject>> = dao.getAllSubjects()
    val allSessions: Flow<List<StudySession>> = dao.getAllSessions()
    val allTasks: Flow<List<Task>> = dao.getAllTasks()
    val allChatMessages: Flow<List<AiChatMessage>> = dao.getAllChatMessages()

    suspend fun insertSubject(subject: Subject): Long = dao.insertSubject(subject)
    suspend fun deleteSubject(id: Int) = dao.deleteSubjectById(id)

    suspend fun insertSession(session: StudySession): Long = dao.insertSession(session)
    suspend fun deleteSession(id: Int) = dao.deleteSessionById(id)

    suspend fun insertTask(task: Task): Long = dao.insertTask(task)
    suspend fun deleteTask(id: Int) = dao.deleteTaskById(id)

    suspend fun insertChatMessage(message: AiChatMessage): Long = dao.insertChatMessage(message)
    suspend fun clearChatMessages() = dao.clearChatMessages()
}
