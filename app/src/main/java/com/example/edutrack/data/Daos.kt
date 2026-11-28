package com.example.edutrack.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Subject>>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM subjects WHERE LOWER(name) = LOWER(:name) AND id != :excludeId")
    suspend fun countByName(name: String, excludeId: Long): Int

    @Insert suspend fun insert(subject: Subject): Long
    @Update suspend fun update(subject: Subject)
    @Delete suspend fun delete(subject: Subject)
}

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM study_sessions ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<SessionWithSubject>>

    @Transaction
    @Query("SELECT * FROM study_sessions WHERE id = :id")
    fun observeById(id: Long): Flow<SessionWithSubject?>

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getById(id: Long): StudySession?

    @Insert suspend fun insert(session: StudySession): Long
    @Insert suspend fun insertAll(sessions: List<StudySession>)
    @Update suspend fun update(session: StudySession)
    @Delete suspend fun delete(session: StudySession)

    @Query(
        "SELECT epochDay, SUM(durationMinutes) AS minutes FROM study_sessions " +
            "WHERE epochDay BETWEEN :from AND :to GROUP BY epochDay ORDER BY epochDay"
    )
    fun observeDailyMinutes(from: Long, to: Long): Flow<List<DayMinutes>>

    /** Minutes studied per subject inside a range. */
    @Query(
        "SELECT subjectId, SUM(durationMinutes) AS minutes FROM study_sessions " +
            "WHERE epochDay BETWEEN :from AND :to GROUP BY subjectId"
    )
    fun observeMinutesPerSubject(from: Long, to: Long): Flow<List<SubjectMinutes>>
}
