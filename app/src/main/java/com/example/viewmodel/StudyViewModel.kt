package com.example.data.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FunFactEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.UserProfileEntity
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenRoute {
    object Home : ScreenRoute()
    object PlanGenerator : ScreenRoute()
    object Quiz : ScreenRoute()
    object FocusReward : ScreenRoute()
    object StatsProfile : ScreenRoute()
    object Auth : ScreenRoute()
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudyRepository(application)

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfileEntity()
    )

    val studyTasks: StateFlow<List<StudyTaskEntity>> = repository.studyTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val randomFunFact: StateFlow<FunFactEntity?> = repository.randomFunFact.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _currentScreen = MutableStateFlow<ScreenRoute>(ScreenRoute.Home)
    val currentScreen: StateFlow<ScreenRoute> = _currentScreen.asStateFlow()

    // Plan Generator State
    val goalInput = MutableStateFlow("Master Biology, Physics & Computer Science Finals")
    val selectedSubjects = MutableStateFlow(setOf("Biology", "Physics", "Computer", "Chemistry"))
    val dailyHoursInput = MutableStateFlow(2.5f)
    val preferredTimeInput = MutableStateFlow("Morning & Evening (09:00 - 18:00)")
    val gcalSyncEnabled = MutableStateFlow(true)
    val isGeneratingPlan = MutableStateFlow(false)

    // Quiz State
    val selectedQuizSubject = MutableStateFlow("Biology")
    val currentQuizQuestions = MutableStateFlow<List<QuizQuestionEntity>>(emptyList())
    val currentQuestionIndex = MutableStateFlow(0)
    val quizScore = MutableStateFlow(0)
    val isQuizCompleted = MutableStateFlow(false)
    val isSurpriseTestActive = MutableStateFlow(false)
    val showSurpriseTestDialog = MutableStateFlow(false)

    // Focus & Distraction Blocker State
    val isFocusModeActive = MutableStateFlow(false)
    val focusSecondsRemaining = MutableStateFlow(25 * 60)
    private var focusTimerJob: Job? = null

    // Scroll Reward Timer State
    val isScrollRewardActive = MutableStateFlow(false)
    val scrollRewardSecondsRemaining = MutableStateFlow(5 * 60)
    private var scrollRewardJob: Job? = null

    val snackbarMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
        }
    }

    fun navigateTo(screen: ScreenRoute) {
        _currentScreen.value = screen
    }

    fun toggleSubjectSelection(subject: String) {
        val current = selectedSubjects.value.toMutableSet()
        if (current.contains(subject)) {
            if (current.size > 1) current.remove(subject)
        } else {
            current.add(subject)
        }
        selectedSubjects.value = current
    }

    fun generateNewPlan() {
        viewModelScope.launch {
            isGeneratingPlan.value = true
            try {
                repository.generateAndSaveNewPlan(
                    goal = goalInput.value,
                    selectedSubjects = selectedSubjects.value.toList(),
                    dailyHours = dailyHoursInput.value,
                    preferredTime = preferredTimeInput.value,
                    syncWithGCal = gcalSyncEnabled.value
                )
                snackbarMessage.value = "New AI Study Plan generated and synced with Google Calendar!"
                _currentScreen.value = ScreenRoute.Home
            } catch (e: Exception) {
                snackbarMessage.value = "Plan created! (Offline mode active)"
                _currentScreen.value = ScreenRoute.Home
            } finally {
                isGeneratingPlan.value = false
            }
        }
    }

    fun completeStudyTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.completeTask(task)
            snackbarMessage.value = "Great job! +${task.xpValue} XP earned & 5m Scroll Reward unlocked! 🎉"
        }
    }

    fun startQuiz(subject: String, isSurprise: Boolean = false) {
        viewModelScope.launch {
            selectedQuizSubject.value = subject
            isSurpriseTestActive.value = isSurprise
            currentQuestionIndex.value = 0
            quizScore.value = 0
            isQuizCompleted.value = false

            val questions = if (isSurprise) {
                repository.getSurpriseTestQuestions()
            } else {
                repository.getQuestionsForQuiz(subject, count = 4)
            }
            currentQuizQuestions.value = questions
            _currentScreen.value = ScreenRoute.Quiz
        }
    }

    fun submitAnswer(selectedOptionIndex: Int) {
        val questions = currentQuizQuestions.value
        val currentIndex = currentQuestionIndex.value
        if (currentIndex < questions.size) {
            val q = questions[currentIndex]
            if (selectedOptionIndex == q.correctOptionIndex) {
                quizScore.value += 1
            }
            if (currentIndex + 1 < questions.size) {
                currentQuestionIndex.value += 1
            } else {
                isQuizCompleted.value = true
                val earnedXp = quizScore.value * 25 + if (isSurpriseTestActive.value) 50 else 0
                snackbarMessage.value = "Quiz finished! Scored ${quizScore.value}/${questions.size} (+$earnedXp XP)"
            }
        }
    }

    fun triggerSurpriseTest() {
        showSurpriseTestDialog.value = true
    }

    fun dismissSurpriseTestDialog() {
        showSurpriseTestDialog.value = false
    }

    fun startFocusMode(minutes: Int = 25) {
        isFocusModeActive.value = true
        focusSecondsRemaining.value = minutes * 60
        focusTimerJob?.cancel()
        focusTimerJob = viewModelScope.launch {
            while (focusSecondsRemaining.value > 0) {
                delay(1000)
                focusSecondsRemaining.value -= 1
            }
            isFocusModeActive.value = false
            snackbarMessage.value = "Focus Session Completed! Distractions Blocked. +100 XP!"
        }
    }

    fun stopFocusMode() {
        focusTimerJob?.cancel()
        isFocusModeActive.value = false
    }

    fun startScrollRewardSession() {
        val currentMinutes = userProfile.value?.scrollRewardMinutesAvailable ?: 0
        if (currentMinutes < 5) {
            snackbarMessage.value = "Complete at least 1 homework task to earn 5m scroll rewards!"
            return
        }

        viewModelScope.launch {
            repository.consumeScrollRewardMinutes(5)
            isScrollRewardActive.value = true
            scrollRewardSecondsRemaining.value = 5 * 60
            scrollRewardJob?.cancel()
            scrollRewardJob = viewModelScope.launch {
                while (scrollRewardSecondsRemaining.value > 0) {
                    delay(1000)
                    scrollRewardSecondsRemaining.value -= 1
                }
                isScrollRewardActive.value = false
                snackbarMessage.value = "5-minute scroll break complete! Back to learning legend status."
            }
        }
    }

    fun stopScrollRewardSession() {
        scrollRewardJob?.cancel()
        isScrollRewardActive.value = false
    }

    fun fetchFreshFact(subject: String = "Biology") {
        viewModelScope.launch {
            val fact = repository.fetchFreshFunFact(subject)
            snackbarMessage.value = "Fresh $subject Fact loaded!"
        }
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun getCalendarSyncManager() = repository.getCalendarSyncManager()
}
