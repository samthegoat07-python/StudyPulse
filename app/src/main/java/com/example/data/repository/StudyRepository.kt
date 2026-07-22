package com.example.data.repository

import android.content.Context
import com.example.data.ai.GeminiStudyPlanner
import com.example.data.local.FunFactEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.StudyDao
import com.example.data.local.StudyDatabase
import com.example.data.local.StudyTaskEntity
import com.example.data.local.UserProfileEntity
import com.example.data.sync.GoogleCalendarSyncManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class StudyRepository(private val context: Context) {

    private val db = StudyDatabase.getInstance(context)
    private val dao: StudyDao = db.studyDao()
    private val calendarSyncManager = GoogleCalendarSyncManager(context)
    private val aiPlanner = GeminiStudyPlanner()

    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val studyTasks: Flow<List<StudyTaskEntity>> = dao.getAllStudyTasks()
    val randomFunFact: Flow<FunFactEntity?> = dao.getRandomFunFact()

    suspend fun initializeDefaultDataIfNeeded() {
        val currentProfile = userProfile.firstOrNull()
        if (currentProfile == null) {
            val initialProfile = UserProfileEntity(
                name = "Alex Rivera",
                email = "alex.student@gmail.com",
                isGCalSynced = true,
                xp = 1250,
                level = 14,
                streakDays = 5,
                scrollRewardMinutesAvailable = 15,
                completedTasksCount = 18,
                goalDescription = "Master Biology, Physics & Computer Science Finals"
            )
            dao.insertOrUpdateProfile(initialProfile)

            // Seed initial study tasks
            val initialTasks = aiPlanner.generateFallbackPlan(
                goal = initialProfile.goalDescription,
                selectedSubjects = listOf("Biology", "Physics", "Computer Science", "Chemistry"),
                availableHoursPerDay = 2.5f
            )
            dao.insertTasks(initialTasks)

            // Seed fun facts
            val facts = listOf(
                FunFactEntity(
                    category = "Fact",
                    subject = "Biology",
                    contentText = "The human heart beats about 100,000 times a day! That's a lot of pumps for your Biology test prep."
                ),
                FunFactEntity(
                    category = "Fact",
                    subject = "Computer",
                    contentText = "The first computer bug was an actual real moth caught inside a Harvard Mark II relay in 1947."
                ),
                FunFactEntity(
                    category = "Joke",
                    subject = "Chemistry",
                    contentText = "Why do chemists like nitrates so much? Because they are cheaper than day rates!"
                )
            )
            dao.insertFunFacts(facts)
        }
    }

    suspend fun generateAndSaveNewPlan(
        goal: String,
        selectedSubjects: List<String>,
        dailyHours: Float,
        preferredTime: String,
        syncWithGCal: Boolean
    ): List<StudyTaskEntity> {
        val newTasks = aiPlanner.generateStudyPlan(
            goal = goal,
            selectedSubjects = selectedSubjects,
            availableHoursPerDay = dailyHours,
            preferredTime = preferredTime
        )

        dao.clearAllTasks()
        dao.insertTasks(newTasks)

        // Update profile goal
        val profile = dao.getUserProfile().firstOrNull() ?: UserProfileEntity()
        dao.insertOrUpdateProfile(
            profile.copy(
                goalDescription = goal,
                dailyHoursTarget = dailyHours,
                isGCalSynced = syncWithGCal
            )
        )

        // If G-Cal sync enabled, push to calendar
        if (syncWithGCal) {
            newTasks.forEach { task ->
                val eventId = calendarSyncManager.syncTaskToCalendar(task)
                if (eventId != null) {
                    dao.updateTask(task.copy(calendarEventId = eventId))
                }
            }
        }

        return newTasks
    }

    suspend fun completeTask(task: StudyTaskEntity) {
        val updatedTask = task.copy(isCompleted = true)
        dao.updateTask(updatedTask)

        // Add XP (+50 XP) and reward minutes (+5 min scroll reward)
        val profile = dao.getUserProfile().firstOrNull() ?: UserProfileEntity()
        val newXp = profile.xp + task.xpValue
        val newLevel = (newXp / 100) + 1
        val newScrollMinutes = profile.scrollRewardMinutesAvailable + 5
        val newCompletedCount = profile.completedTasksCount + 1

        dao.insertOrUpdateProfile(
            profile.copy(
                xp = newXp,
                level = newLevel,
                scrollRewardMinutesAvailable = newScrollMinutes,
                completedTasksCount = newCompletedCount
            )
        )
    }

    suspend fun consumeScrollRewardMinutes(minutesToDeduct: Int) {
        val profile = dao.getUserProfile().firstOrNull() ?: UserProfileEntity()
        val remaining = (profile.scrollRewardMinutesAvailable - minutesToDeduct).coerceAtLeast(0)
        dao.insertOrUpdateProfile(profile.copy(scrollRewardMinutesAvailable = remaining))
    }

    suspend fun updateProfileInfo(name: String, email: String) {
        val profile = dao.getUserProfile().firstOrNull() ?: UserProfileEntity()
        dao.insertOrUpdateProfile(profile.copy(name = name, email = email))
    }

    suspend fun getQuestionsForQuiz(subject: String, count: Int = 4): List<QuizQuestionEntity> {
        var local = dao.getQuestionsBySubject(subject)
        if (local.size < count) {
            val aiQuestions = aiPlanner.generateQuizQuestions(subject = subject, count = count)
            dao.insertQuestions(aiQuestions)
            local = dao.getQuestionsBySubject(subject)
        }
        return local.take(count)
    }

    suspend fun getSurpriseTestQuestions(): List<QuizQuestionEntity> {
        val subjects = listOf("Biology", "Chemistry", "Physics", "History", "Geography", "Computer")
        val randomSubject = subjects.random()
        return aiPlanner.generateQuizQuestions(subject = randomSubject, count = 3, isSurpriseTest = true)
    }

    suspend fun fetchFreshFunFact(subject: String): FunFactEntity {
        val fact = aiPlanner.fetchFactOrJoke(subject)
        dao.insertFunFacts(listOf(fact))
        return fact
    }

    fun getCalendarSyncManager(): GoogleCalendarSyncManager = calendarSyncManager
}
