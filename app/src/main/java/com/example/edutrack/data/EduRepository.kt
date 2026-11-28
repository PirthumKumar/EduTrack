package com.example.edutrack.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import kotlin.random.Random


class EduRepository(private val db: EduDatabase) {
    private val subjectDao = db.subjectDao()
    private val sessionDao = db.sessionDao()

    val subjects: Flow<List<Subject>> = subjectDao.observeAll()
    val sessions: Flow<List<SessionWithSubject>> = sessionDao.observeAll()

    fun session(id: Long): Flow<SessionWithSubject?> = sessionDao.observeById(id)
    suspend fun getSession(id: Long): StudySession? = sessionDao.getById(id)

    fun dailyMinutes(from: Long, to: Long) = sessionDao.observeDailyMinutes(from, to)
    fun minutesPerSubject(from: Long, to: Long) = sessionDao.observeMinutesPerSubject(from, to)

    // ---- Subjects CRUD ----
    suspend fun isSubjectNameTaken(name: String, excludeId: Long) =
        subjectDao.countByName(name.trim(), excludeId) > 0

    suspend fun saveSubject(subject: Subject) {
        if (subject.id == 0L) subjectDao.insert(subject) else subjectDao.update(subject)
    }

    suspend fun deleteSubject(subject: Subject) = subjectDao.delete(subject)

    // ---- Sessions CRUD ----
    suspend fun saveSession(session: StudySession) {
        if (session.id == 0L) sessionDao.insert(session) else sessionDao.update(session)
    }

    suspend fun deleteSession(session: StudySession) = sessionDao.delete(session)

    /** Demo data so the dashboard, charts and streaks can be shown instantly. */
    suspend fun seedDemoData() = db.withTransaction {
        if (subjectDao.count() > 0) return@withTransaction
        val palette = listOf(
            "Mathematics" to (0xFF9D8CFF.toInt() to 6f),
            "Programming" to (0xFF2EE6C5.toInt() to 8f),
            "Physics" to (0xFFFF80C8.toInt() to 4f),
            "English" to (0xFFFFB86B.toInt() to 3f)
        )
        val ids = palette.map { (name, v) ->
            subjectDao.insert(Subject(name = name, colorArgb = v.first, weeklyGoalHours = v.second))
        }
        val today = LocalDate.now().toEpochDay()
        val rnd = Random(42)
        val notes = listOf("Chapter review", "Practice problems", "Built a mini project", "Revision for quiz", "Read lecture slides", "")
        val list = mutableListOf<StudySession>()
        for (back in 0..27) {
            if (back % 6 == 5) continue // a few rest days
            repeat(1 + rnd.nextInt(2)) {
                list += StudySession(
                    subjectId = ids[rnd.nextInt(ids.size)],
                    durationMinutes = listOf(25, 30, 45, 50, 60, 90)[rnd.nextInt(6)],
                    epochDay = today - back,
                    notes = notes[rnd.nextInt(notes.size)],
                    focusRating = 3 + rnd.nextInt(3),
                    fromTimer = rnd.nextInt(3) == 0
                )
            }
        }
        sessionDao.insertAll(list)
    }
}
