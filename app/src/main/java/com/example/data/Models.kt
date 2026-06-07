package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- Academic Streams ---
data class AcademicStream(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String
)

// --- Study Units ---
data class MathUnit(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String,
    val streams: List<String> // ids of streams that study this unit
)

// --- Lesson Structure ---
data class Lesson(
    val id: String,
    val unitId: String,
    val title: String,
    val content: String,
    val examples: List<String> = emptyList()
)

// --- Formula Reference ---
data class Formula(
    val id: String,
    val unitId: String,
    val title: String,
    val expression: String,
    val description: String
)

// --- Quiz Questions ---
data class QuizQuestion(
    val id: String,
    val unitId: String,
    val streamIds: List<String>, // Streams this question belongs to
    val text: String,
    val options: List<String>, // Exactly 4 options
    val correctOptionIndex: Int, // 0 to 3
    val explanation: String
)

// --- Room Entities for Persistence ---

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val title: String,
    val expression: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val isCompleted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_score")
data class QuizScoreEntity(
    @PrimaryKey val unitId: String,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val percentage: Float,
    val timestamp: Long = System.currentTimeMillis()
)
