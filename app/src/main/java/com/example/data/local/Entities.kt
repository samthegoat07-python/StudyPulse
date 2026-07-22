package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "main_user",
    val name: String = "Alex Rivera",
    val email: String = "alex.student@gmail.com",
    val isGCalSynced: Boolean = true,
    val xp: Int = 1250,
    val level: Int = 14,
    val streakDays: Int = 5,
    val scrollRewardMinutesAvailable: Int = 15,
    val completedTasksCount: Int = 18,
    val goalDescription: String = "Master Physics & Computer Science for Finals",
    val dailyHoursTarget: Float = 2.5f
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String, // Biology, Chemistry, Physics, History, Geography, Computer
    val description: String,
    val timeSlot: String, // e.g. "09:00 - 10:00"
    val durationMinutes: Int = 45,
    val isCompleted: Boolean = false,
    val calendarEventId: Long? = null,
    val dateString: String = "Today",
    val xpValue: Int = 50
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,
    val explanation: String,
    val isSurpriseTestQuestion: Boolean = false
)

@Entity(tableName = "fun_facts")
data class FunFactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // Fact or Joke
    val subject: String,
    val contentText: String
)
