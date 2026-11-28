package com.example.edutrack.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Int,
    val weeklyGoalHours: Float,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("epochDay")]
)
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val durationMinutes: Int,
    val epochDay: Long,
    val notes: String = "",
    val focusRating: Int = 3,
    val fromTimer: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)


data class SessionWithSubject(
    @Embedded val session: StudySession,
    @Relation(parentColumn = "subjectId", entityColumn = "id")
    val subject: Subject
)

data class SubjectMinutes(val subjectId: Long, val minutes: Int)
data class DayMinutes(val epochDay: Long, val minutes: Int)
